package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.common.util.WxQrCodeUtil;
import com.shy.db.dto.MaterialReceiveDto;
import com.shy.db.vo.ActivityUserVo;
import com.shy.db.dao.XhySignUpMaterialMapper;
import com.shy.db.dao.XhySignUpMaterialReceiveMapper;
import com.shy.db.dto.SignUserFeeDto;
import com.shy.db.entity.*;
import com.shy.db.service.ChamberService;
import com.shy.db.service.SignUpInfoService;
import com.shy.db.service.SignUpMaterialService;
import com.shy.db.service.SignUpUserService;
import com.shy.db.spi.activity.ActivityAgendaBo;
import com.shy.db.spi.activity.ActivityAgendaReadSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.PageRespVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 报名物料领取api
 * @createTime 2024年10月23日 11:18:00
 */
@Service
public class SignUpMaterialServiceImpl implements SignUpMaterialService {

    /** 验票码 */
    private static final int TYPE_CHECK_FEE = 2;
    /** 环节码 */
    private static final int TYPE_AGENDA = 3;

    @Autowired
    private XhySignUpMaterialMapper materialMapper;
    @Autowired
    private XhySignUpMaterialReceiveMapper receiveMapper;
    @Autowired
    private WxQrCodeUtil qrCodeUtil;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private ActivityAgendaReadSpi activityAgendaReadSpi;

    @Override
    public List<XhySignUpMaterial> getMaterials(Integer shId, Long suId) {
        ZPExample example = new ZPExample(XhySignUpMaterial.class);
        example.or().andEqualTo("shId", shId).andEqualTo("suId", suId)
                .andEqualTo("deleted", 0);
        example.setOrderByClause("create_time desc");
        List<XhySignUpMaterial> materials = materialMapper.selectByExample(example);
        if (!materials.isEmpty()) {
            List<Long> subjectIds = materials.stream().map(XhySignUpMaterial::getId).collect(Collectors.toList());
            List<XhySignUpMaterial> materialList = receiveMapper.getNumByMaterialIds(subjectIds, 1);
            Map<Long, Long> receiveMap = materialList.stream().collect(Collectors.toMap(XhySignUpMaterial::getId, XhySignUpMaterial::getReceiveNum));
            materials.forEach(e -> e.setReceiveNum(receiveMap.get(e.getId())));
        }
        return materials;
    }

    @Override
    public void addMaterials(XhySignUpMaterial material) {
        normalizeBindFields(material);
        checkName(material);
        material.setId(SequenceUtils.getLongSequence());
        material.setCreateTime(new Date());
        material.setUpdateTime(new Date());
        TkChamber chamber = chamberService.findById(material.getShId());
        String qrCode = qrCodeUtil.getWxaCodeUnLimit(chamber.getAppid(), chamber.getSecret(), "package-activity/pages/material/material", material.getShId(),
                material.getId().toString(), false);
        material.setQrCode(qrCode);
        materialMapper.insertSelective(material);
    }

    private void checkName(XhySignUpMaterial material) {
        ZPExample example = new ZPExample(XhySignUpMaterial.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", material.getShId())
                .andEqualTo("materialName", material.getMaterialName())
                .andEqualTo("deleted", 0)
                .andEqualTo("suId", material.getSuId());
        if (material.getId() != null) {
            criteria.andNotEqualTo("id", material.getId());
        }
        XhySignUpMaterial exist = materialMapper.selectByExampleLimitOne(example);
        AssertUtils.error(exist != null, "已存在同名物料名称！");
    }

    /**
     * 按类型校验并清空另一侧绑定，避免验票码/环节码混绑。
     */
    private void normalizeBindFields(XhySignUpMaterial material) {
        Integer type = material.getType();
        if (Objects.equals(type, TYPE_CHECK_FEE)) {
            AssertUtils.error(CollUtil.isEmpty(material.getFeeIds()), "请选择票种！");
            material.setAgendaIds(Collections.emptyList());
            return;
        }
        if (Objects.equals(type, TYPE_AGENDA)) {
            AssertUtils.error(CollUtil.isEmpty(material.getAgendaIds()), "请选择环节！");
            material.setFeeIds(Collections.emptyList());
            return;
        }
        material.setFeeIds(Collections.emptyList());
        material.setAgendaIds(Collections.emptyList());
    }

    @Override
    public void updateMaterials(XhySignUpMaterial material) {
        normalizeBindFields(material);
        checkName(material);
        // 先按 id + sh_id 确认归属，避免只凭 materialId 改到其他协会物料
        if (getByIdAndShId(material.getId(), material.getShId()) == null) {
            throw new ValidateException("物料不存在！");
        }
        material.setUpdateTime(new Date());
        materialMapper.updateByPrimaryKeySelective(material);
    }

    @Override
    public void deleteMaterials(Long materialId, Integer shId) {
        // 按 id + sh_id 确认归属后再逻辑删除，避免仅凭 materialId 删除其他协会物料
        if (getByIdAndShId(materialId, shId) == null) {
            throw new ValidateException("物料不存在！");
        }
        materialMapper.logicDeleteById(materialId);
    }

    @Override
    public XhySignUpMaterial getByIdAndShId(Long materialId, Integer shId) {
        if (materialId == null || shId == null) {
            return null;
        }
        // 按 id + sh_id 查询，避免只凭 materialId 删除/读取其他协会物料
        return materialMapper.selectByPrimaryKeyWithTenant(materialId, shId);
    }

    @Override
    public void receiveMaterial(Long userId, Long materialId, Integer type) {
        XhySignUpMaterial signUpMaterial = getMaterialById(materialId, null);
        AssertUtils.error(signUpMaterial == null, "未找到物料信息！");
        // 验票码/环节码必须走 checkFee；拦截旧版小程序把核验码当物料码领取
        Integer materialType = signUpMaterial.getType();
        AssertUtils.error(Objects.equals(materialType, TYPE_CHECK_FEE) || Objects.equals(materialType, TYPE_AGENDA),
                "该现场码仅用于核验，无法领取物料");

        XhySignUpUser signUpUser = signUpUserService.getUserLastSignUp(signUpMaterial.getShId(), signUpMaterial.getSuId(), userId);
        AssertUtils.error(signUpUser == null, "未找到报名记录！");
        AssertUtils.error(signUpUser.getCheckStatus() != 1, "请签到后领取！");
        XhySignUpMaterialReceive existReceive = getExistReceive(materialId, signUpUser.getId());
        AssertUtils.error(existReceive != null, "您已领取，请勿重复领取！");
        //验证票种
        if (CollUtil.isNotEmpty(signUpMaterial.getFeeIds())) {
            List<SignUserFeeDto> feeDtoList = signUpUserService.getFeeListBySignUserId(signUpUser.getShId(), signUpUser.getId());
            SignUserFeeDto signUserFeeDto = feeDtoList.stream().filter(e -> signUpMaterial.getFeeIds().contains(e.getFeeId())).findAny().orElse(null);
            if (signUserFeeDto == null) {
                throw new ValidateException("未购买此票种！");
            }
        }
        addReceiveRecord(materialId, type, signUpUser, 1);
    }

    private void addReceiveRecord(Long materialId, Integer type, XhySignUpUser signUpUser, int result) {
        XhySignUpMaterialReceive receive = new XhySignUpMaterialReceive();
        receive.setId(SequenceUtils.getLongSequence());
        receive.setMaterialId(materialId);
        receive.setSignUserId(signUpUser.getId());
        receive.setShId(signUpUser.getShId());
        receive.setType(type);
        receive.setSuId(signUpUser.getSuId());
        receive.setResult(result);
        receive.setCreateTime(new Date());
        receive.setUpdateTime(new Date());
        receiveMapper.insertSelective(receive);
    }

    private XhySignUpMaterialReceive getExistReceive(Long materialId, Long signUserId) {
        ZPExample example = new ZPExample(XhySignUpMaterialReceive.class);
        example.or().andEqualTo("materialId", materialId)
                .andEqualTo("signUserId", signUserId)
                .andEqualTo("deleted", 0);
        example.setOrderByClause("create_time desc");
        return receiveMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Map<String, Object> materialReceives(Long materialId, String username, Boolean result, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        @SuppressWarnings("unchecked")
        List<ActivityUserVo> materialReceives = (List<ActivityUserVo>) receiveMapper.getMaterialReceives(materialId, username, result);
        Map<String, Object> map = new HashMap<>(2);
        map.put("total", ((int) PageInfo.of(materialReceives).getTotal()));
        map.put("list", materialReceives);
        return map;
    }

    @Override
    public XhySignUpMaterial getMaterialById(Long materialId, Long userId) {
        XhySignUpMaterial material = materialMapper.selectByPrimaryKey(materialId);
        AssertUtils.error(material==null, "未找到物料信息！");
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(material.getSuId());
        AssertUtils.error(signUpInfo==null, "未找到报名配置信息！");
        material.setSubjectId(signUpInfo.getSubjectId());
        material.setSubjectType(signUpInfo.getType());

        //获取领取时间
        if(userId != null){
            XhySignUpUser signUpUser = signUpUserService.getUserLastSignUp(material.getShId(), material.getSuId(), userId);
            if(signUpUser != null){
                XhySignUpMaterialReceive existReceive = getExistReceive(materialId, signUpUser.getId());
                material.setReceiveTime(existReceive != null ? existReceive.getCreateTime() : null);
            }
        }
        return material;
    }

    /**
     * 根据报名id和用户id获取物料领取列表
     * @param suId 报名id
     * @param userId 用户id
     * @param page 分页参数
     * @param size 分页参数
     * @return
     */
    @Override
    public PageRespVo<MaterialReceiveDto> materialReceivesById(Long suId, Long userId, Integer page, Integer size){
        PageHelper.startPage(page, size);
        List<MaterialReceiveDto> materialReceives = receiveMapper.getMaterialReceivesById(suId, userId);

        return new PageRespVo<>(materialReceives);
    }

    /**
     * 根据suId获取物料数量
     * @param suId
     * @return
     */
    @Override
    public int countMaterials(Integer shId, Long suId) {
        ZPExample example = new ZPExample(XhySignUpMaterial.class);
        example.or().andEqualTo("shId", shId).andEqualTo("suId", suId)
                .andEqualTo("deleted", 0);
        return materialMapper.selectCountByExample(example);
    }

    @Override
    public SignUserFeeDto checkFee(Long materialId, Long userId) {
        if (userId == null || userId == 0) {
            throw new ValidateException("请先登录小程序！");
        }
        XhySignUpMaterial material = materialMapper.selectByPrimaryKey(materialId);
        AssertUtils.error(material == null, "未找到小程序码信息！");
        XhySignUpUser lastSignUp = signUpUserService.getUserLastSignUp(material.getShId(), material.getSuId(), userId);
        AssertUtils.error(lastSignUp == null, "未找到报名信息！");
        AssertUtils.error(lastSignUp.getRegistrationStatus() != 1, "未找到有效的报名数据！");
        Integer materialType = material.getType() == null ? TYPE_CHECK_FEE : material.getType();
        AssertUtils.error(!Objects.equals(materialType, TYPE_CHECK_FEE) && !Objects.equals(materialType, TYPE_AGENDA),
                "不支持的现场码类型！");
        if (Objects.equals(materialType, TYPE_AGENDA)) {
            checkAgenda(material, lastSignUp);
            return null;
        }
        return checkTicketFee(material, lastSignUp);
    }

    private SignUserFeeDto checkTicketFee(XhySignUpMaterial material, XhySignUpUser lastSignUp) {
        List<SignUserFeeDto> feeDtoList = signUpUserService.getFeeListBySignUserId(lastSignUp.getShId(), lastSignUp.getId());
        SignUserFeeDto signUserFeeDto = feeDtoList.stream()
                .filter(e -> CollUtil.isNotEmpty(material.getFeeIds()) && material.getFeeIds().contains(e.getFeeId()))
                .findAny().orElse(null);
        if (signUserFeeDto == null) {
            addReceiveRecord(material.getId(), TYPE_CHECK_FEE, lastSignUp, 0);
            throw new ValidateException("未购买此票种！");
        }
        addReceiveRecord(material.getId(), TYPE_CHECK_FEE, lastSignUp, 1);
        return signUserFeeDto;
    }

    /**
     * 环节码：报名了绑定环节中任意一个即可入场，每次扫码都记一条记录。
     */
    private void checkAgenda(XhySignUpMaterial material, XhySignUpUser lastSignUp) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(material.getSuId());
        AssertUtils.error(signUpInfo == null || signUpInfo.getSubjectId() == null, "未找到报名配置信息！");
        List<Long> bindAgendaIds = material.getAgendaIds();
        List<Long> userAgendaIds = Collections.emptyList();
        if (CollUtil.isNotEmpty(bindAgendaIds)) {
            Map<Long, List<Long>> agendaMap = activityAgendaReadSpi.getByActUserIdsAndActivityId(
                    lastSignUp.getShId(), signUpInfo.getSubjectId().intValue(),
                    Collections.singletonList(lastSignUp.getId()));
            if (agendaMap != null) {
                userAgendaIds = agendaMap.getOrDefault(lastSignUp.getId(), Collections.emptyList());
            }
        }
        boolean matched = CollUtil.isNotEmpty(bindAgendaIds)
                && userAgendaIds.stream().anyMatch(bindAgendaIds::contains);
        if (!matched) {
            addReceiveRecord(material.getId(), TYPE_AGENDA, lastSignUp, 0);
            throw new ValidateException("报名时未选择该会场，无法入场");
        }
        addReceiveRecord(material.getId(), TYPE_AGENDA, lastSignUp, 1);
    }

    @Override
    public List<XhySignUpFee> getCheckFees(Integer shId, Long suId) {
        List<XhySignUpFee> feeList = signUpInfoService.getFeeList(suId, shId);
        feeList.removeIf(e -> e.getFeeType() != 0);
        return feeList;
    }

    @Override
    public List<ActivityAgendaBo> getCheckAgendas(Integer shId, Long suId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        AssertUtils.error(signUpInfo == null, "报名配置不存在");
        AssertUtils.error(!Objects.equals(signUpInfo.getShId(), shId), "无权限");
        if (signUpInfo.getSubjectId() == null) {
            return Collections.emptyList();
        }
        return activityAgendaReadSpi.getNeedChosenAgendas(signUpInfo.getSubjectId().intValue());
    }

}
