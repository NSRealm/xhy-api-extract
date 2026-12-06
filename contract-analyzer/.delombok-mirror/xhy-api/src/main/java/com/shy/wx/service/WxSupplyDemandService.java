package com.shy.wx.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpSupplyDemandMapper;
import com.shy.db.entity.*;
import com.shy.common.enums.EmployeeResourceEnum;
import com.shy.common.enums.ResourceEnum;
import com.shy.common.enums.ResourceOperationEnum;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.common.annotation.RoleLimit;
import com.shy.wx.dto.ZpSupplyDemandDTO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;
import com.shy.db.service.MemberUserService;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/7/13
 */
@Service
public class WxSupplyDemandService {

    @Autowired
    private ZpSupplyDemandMapper supplyDemandMapper;
    @Autowired
    private MemberUserService MemberUserService;

    @Autowired
    private UserService userService;
    @Autowired
    private SupplyDemandTagService supplyDemandTagService;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private RoleResourceService roleResourceService;
    @Autowired
    private LoginService loginService;
    @Autowired
    private UserPermissionService userPermissionService;
    @Autowired
    private SupplyDemandService supplyDemandService;


    public void insert(ZpSupplyDemand zpSupplyDemand) {
        Date now = new Date();
        zpSupplyDemand.setId(SequenceUtils.getLongSequence());
        zpSupplyDemand.setAudit((byte) 0);
        zpSupplyDemand.setCreateTime(now);
        zpSupplyDemand.setUpdateTime(now);
        zpSupplyDemand.setDeleted(false);
        zpSupplyDemand.setOnline(false);

        XhyUser user = MemberUserService.getByIdWithMemberInfo(zpSupplyDemand.getUserId());
        zpSupplyDemand.setUsername(user.getUsername());
        zpSupplyDemand.setJobName(user.getJobName());

        supplyDemandMapper.insertSelective(zpSupplyDemand);
    }

    @DataSource(DataSourceType.WRITE)
    public ZpSupplyDemand findById(Long id, boolean needCustomerSetting) {
        ZpSupplyDemand supplyDemand = supplyDemandMapper.selectByPrimaryKey(id);
        if (supplyDemand == null || supplyDemand.getDeleted() || !supplyDemand.getOnline()) {
            throw new ValidateException("供求已下线!");
        }

        supplyDemand.setViewCount(supplyDemand.getViewCount() + 1);
        if (supplyDemand.getViewDisplay() == null || supplyDemand.getViewDisplay() < 0) {
            supplyDemand.setViewDisplay(supplyDemand.getViewCount());
        }
        // 检测是否存在分享二维码，不存在则生成
        generateQrCode(supplyDemand);

        supplyDemand.setViewDisplay(supplyDemand.getViewDisplay() + 1);
        updateById(supplyDemand);

        if (needCustomerSetting) {
            String btnText = null;
            String unfoldText = null;
            try {
                List<XhyClassification> text = getText(supplyDemand.getShId(), id);
                if (text != null && text.size() != 0) {
                    List<String> btnTexts = text.stream().map(XhyClassification::getBtnText).filter(CommonUtil::isNotBlank).collect(Collectors.toList());
                    List<String> unfoldTexts = text.stream().map(XhyClassification::getUnfoldText).filter(CommonUtil::isNotBlank).collect(Collectors.toList());
                    if (btnTexts.size() > 0) {
                        btnText = btnTexts.get(0);
                    }
                    if (unfoldTexts.size() > 0) {
                        unfoldText = unfoldTexts.get(0);
                    }
                }
                supplyDemand.setBtnText(btnText);
                supplyDemand.setUnfoldText(unfoldText);
            } catch (Exception ignored) {
            }
        }
        //给发布人设置会员类型
        setMemberType(supplyDemand);

        return supplyDemand;
    }

    /**
     * 给发布人设置会员类型
     *
     * @param supplyDemand 供求
     */
    public void setMemberType(ZpSupplyDemand supplyDemand) {
        Long userId = supplyDemand.getUserId();
        if (userId == null) {
            return;
        }

        XhyUser memberUser = MemberUserService.getByIdWithMemberInfo(userId);
        if (memberUser != null && memberUser.getMemberId() != null && memberUser.getMemberId() > 0) {
            XhyMember member = memberUser.getMemberInfos().get(0);
            supplyDemand.setMemberType(member.getMemberType());
        }
    }

    public List<ZpSupplyDemand> findByTypeAndShIdAndUserId(Integer type, Integer shId, Long userId, String keyword, Boolean online, Integer audit) {
        ZPExample example = new ZPExample(ZpSupplyDemand.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("userId", userId)
                .andEqualTo("deleted", false);
        if (type != null) {
            criteria.andEqualTo("type", type);
        }
        if (StringUtils.isNotBlank(keyword)) {
            Example.Criteria keywordCriteria = example.createCriteria()
                    .orLike("tags", "%" + keyword + "%")
                    .orLike("title", "%" + keyword + "%");
            example.and(keywordCriteria);
        }
        if (online != null) {
            criteria.andEqualTo("online", true).andGreaterThan("expireTime", new Date());
        }
        // 携带了审核参数
        if (audit != null) {
            criteria.andEqualTo("audit", audit);
        }
        example.setOrderByClause("create_time desc");
        return supplyDemandMapper.selectByExample(example);
    }

    public int update(ZpSupplyDemandDTO dto) {
        ZpSupplyDemand zpSupplyDemand = new ZpSupplyDemand();
        BeanUtils.copyProperties(dto, zpSupplyDemand);
        zpSupplyDemand.setPublishTime(null);
        zpSupplyDemand.setAudit((byte) 0);
        zpSupplyDemand.setOnline(false);
        zpSupplyDemand.setUpdateTime(new Date());
        zpSupplyDemand.setUserId(null);
        return supplyDemandMapper.updateByPrimaryKeySelective(zpSupplyDemand);
    }

    public void updateById(ZpSupplyDemand supplyDemand) {
        supplyDemandMapper.updateByPrimaryKeySelective(supplyDemand);
    }

    public void addCountByType(Long id, Integer type) {
        supplyDemandMapper.addCountByType(id, type);
    }

    public int getCountByUserIdToday(Long userId, Integer type) {
        ZPExample example = new ZPExample(ZpSupplyDemand.class);
        Date now = new Date();
        example.or().andEqualTo("userId", userId).andEqualTo("type", type)
                .andBetween("createTime", DateUtil.beginOfDay(now), DateUtil.endOfDay(now));
        return supplyDemandMapper.selectCountByExample(example);
    }

    public ZpSupplyDemand getById(Long id) {
        return supplyDemandMapper.selectByPrimaryKey(id);
    }

    @RoleLimit(resourceType = ResourceEnum.SUPPLY, operation = ResourceOperationEnum.READ)
    public void checkSupplyReadAuthority() {
    }

    @RoleLimit(resourceType = ResourceEnum.DEMAND, operation = ResourceOperationEnum.READ)
    public void checkDemandReadAuthority() {
    }

    @RoleLimit(resourceType = ResourceEnum.SUPPLY, operation = ResourceOperationEnum.WRITE)
    public void checkSupplyWriteAuthority() {
    }

    @RoleLimit(resourceType = ResourceEnum.DEMAND, operation = ResourceOperationEnum.WRITE)
    public void checkDemandWriteAuthority() {
    }

    /**
     * 根据商会id  和供需id 获取标签分类的 btnText和unfoldText等信息
     *
     * @param shId 商会id
     * @param id   供需id
     * @return btnText
     */
    public List<XhyClassification> getText(Integer shId, Long id) {
        // 获取分类记录
        List<ZpSupplyDemandTag> supplyDemandTags = supplyDemandTagService.getBySupplyDemandId(shId, id);
        if (supplyDemandTags.size() == 0) {
            return null;
        }
        List<Integer> tagIds = supplyDemandTags.stream().map(ZpSupplyDemandTag::getSupplyTagId).collect(Collectors.toList());
        // 获取分类记录对应的标签记录（迁移后从 xhy_classification 取）
        return classificationService.getByIds(shId, tagIds);
    }

    /**
     * 生成供求分享二维码
     */
    public void generateQrCode(ZpSupplyDemand supplyDemand) {
        supplyDemandService.generateQrCode(supplyDemand);
    }

    public String mobileDetail(Long id, String openId) {
        ZpSupplyDemand supplyDemand = supplyDemandMapper.selectByPrimaryKey(id);
        if (supplyDemand == null) {
            throw new ValidateException("未找到详情！");
        }
        ZpLogin login = loginService.getByOpenId(supplyDemand.getShId(), openId);
        Integer resourceId = supplyDemand.getType() == 1 ? EmployeeResourceEnum.SUPPLY_ACCESS.getResourceId()
                : EmployeeResourceEnum.DEMAND_ACCESS.getResourceId();
        // 这里还要查询 这个登录人是否是单位员工 根据单位员工的会员权限去判断
        Integer roleCode = userPermissionService.getRoleCodeByResourceId(supplyDemand.getShId(), login.getUserId(),
                resourceId);

        ZpRoleResource resource = roleResourceService.getByRoleCodeAndResourceId(supplyDemand.getShId(),
                roleCode, supplyDemand.getType() == 1 ? 2 : 3);
        if (resource.getCanContact()) {
            return supplyDemand.getPhone();
        }
        throw new ValidateException("暂无权限！");
    }

    /**
     * 获取最新供求列表
     * @param shId 协会id
     * @param limit 限制查询数量(1-10)
     * @return
     */
    public List<ZpSupplyDemand> newList(Integer shId, Integer limit){
        PageHelper.startPage(1, limit);
        Example example = new Example(ZpSupplyDemand.class);
        example.createCriteria().andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andEqualTo("online", 1)
                .andEqualTo("audit", 1);
        example.setOrderByClause("publish_time desc");
        return supplyDemandMapper.selectByExample(example);
    }

}
