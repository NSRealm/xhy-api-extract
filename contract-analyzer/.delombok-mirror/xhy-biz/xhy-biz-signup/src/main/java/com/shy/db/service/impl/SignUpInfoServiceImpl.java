package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.enums.UserPointEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.spi.activity.ActivitySignUpBo;
import com.shy.db.spi.activity.ActivitySignUpReadSpi;
import com.shy.db.spi.training.TrainingSignUpBo;
import com.shy.db.spi.training.TrainingSignUpReadSpi;
import com.shy.db.dao.XhySignUpInfoMapper;
import com.shy.db.entity.*;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.*;
import com.shy.db.service.support.SignUpFeeQuerySupport;
import com.shy.db.util.RegPayTimeUtils;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 统一报名api
 * @createTime 2023年02月03日 15:33:00
 */
@Service
public class SignUpInfoServiceImpl implements SignUpInfoService {

    @Autowired
    private XhySignUpInfoMapper signUpInfoMapper;
    // 票种读写改走 mapper-only 支撑（#4049 断环：不再注入 SignUpFeeService，消掉 L1 同层横向依赖）
    @Autowired
    private SignUpFeeQuerySupport signUpFeeQuerySupport;
    @Autowired
    private SignUpFeeWriteSupport signUpFeeWriteSupport;
    @Autowired
    private ActivitySignUpReadSpi activitySignUpReadSpi;
    @Autowired
    private TrainingSignUpReadSpi trainingSignUpReadSpi;
    @Autowired
    private MemberService memberService;
    @Autowired
    private FormService formService;
    @Autowired
    private UserPointService userPointService;
    @Autowired
    private CertService certService;


    @Override
    public XhySignUpInfo getSignUpInfoById(Long id) {
        return signUpInfoMapper.selectByPrimaryKey(id);
    }

    @Override
    public XhySignUpInfo getSignUpInfoByIdAndShId(Long id, Integer shId) {
        if (id == null || shId == null) {
            return null;
        }
        // 按 id + sh_id 查询，避免只凭 suId 读到其他协会的报名配置
        return signUpInfoMapper.selectByPrimaryKeyWithTenant(id, shId);
    }

    /**
     * @param type  1 活动 2 培训  3 考试 4 展会
     */
    @Override
    public XhySignUpInfo getSignUpInfoBySubjectIdAndType(Long subjectId, Integer type) {
        ZPExample example = new ZPExample(XhySignUpInfo.class);
        example.or().andEqualTo("subjectId", subjectId)
                .andEqualTo("type", type);
        XhySignUpInfo signUpInfo = signUpInfoMapper.selectByExampleLimitOne(example);
        if (signUpInfo == null) {
            throw new ValidateException("参数错误-223");
        }
        signUpInfo.setAuditStatus(1);
        if (type == SignUpTypeEnum.ACTIVITY.getType()) {
            ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(signUpInfo.getShId(), subjectId);
            signUpInfo.setActivityType(activity.getActivityType());
            signUpInfo.setAuditStatus(activity.getAuditStatus());
        } else if (type == SignUpTypeEnum.TRAINING.getType()){
            XhyPointRelation pointRelation = userPointService.findBySubjectId(signUpInfo.getSubjectId(), UserPointEnum.ONLINE_CLASS_ROOM.getAutoType());
            if (pointRelation != null) {
                signUpInfo.setPointRuleId(pointRelation.getPointRuleId());
            }
        } else if (type == SignUpTypeEnum.EXAM.getType()) {
            XhyPointRelation pointRelation = userPointService.findBySubjectId(signUpInfo.getSubjectId(), UserPointEnum.EXAM.getAutoType());
            if (pointRelation != null) {
                signUpInfo.setPointRuleId(pointRelation.getPointRuleId());
            }
        }
        //获取证书名称
        if(signUpInfo.getCertId() != null){
            ZpCert cert = certService.getCertById(signUpInfo.getCertId());
            signUpInfo.setCertName(cert == null ? null : cert.getCertName());
        }
        if(signUpInfo.getNeedCertId() != null){
            ZpCert cert = certService.getCertById(signUpInfo.getNeedCertId());
            signUpInfo.setNeedCertName(cert == null ? null : cert.getCertName());
        }
        return signUpInfo;
    }

    @Override
    public void syncActivitySignUpTitle(Integer activityId, Integer shId, String title) {
        if (activityId == null || shId == null || StringUtils.isBlank(title)) {
            return;
        }
        XhySignUpInfo patch = new XhySignUpInfo();
        patch.setTitle(title);
        patch.setUpdateTime(new Date());
        ZPExample example = new ZPExample(XhySignUpInfo.class);
        example.or().andEqualTo("subjectId", activityId.longValue())
                .andEqualTo("type", SignUpTypeEnum.ACTIVITY.getType())
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0);
        signUpInfoMapper.updateByExampleSelective(patch, example);
    }

    @Override
    public Map<Long, XhySignUpInfo> getByIds(List<Long> suIds) {
        if (suIds.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(XhySignUpInfo.class);
        example.or().andIn("id", suIds);
        return signUpInfoMapper.selectByExample(example).stream().collect(Collectors.toMap(XhySignUpInfo::getId, e -> e));
    }

    @Override
    public List<XhySignUpInfo> getListBySubjectIds(List<?> subjectIds, int type) {
        if (subjectIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhySignUpInfo.class);
        example.or().andIn("subjectId", subjectIds).andEqualTo("type", type)
                .andEqualTo("deleted", 0);
        return signUpInfoMapper.selectByExample(example);
    }

    @Override
    public XhySignUpFee getSignUpFeeBySubjectIdAndType(Long subjectId, int type) {
        XhySignUpInfo signUpInfo = getSignUpInfoBySubjectIdAndType(subjectId, type);
        return signUpFeeQuerySupport.getExistBySuId(signUpInfo.getId());
    }

    @Override
    public Boolean getNeedAudit(Long suId, Long userId, Boolean isLive) {
        XhySignUpInfo signUpInfo = getSignUpInfoById(suId);

        boolean needAudit = true;

        //0，3不需要审核 2和4 需要审核 1 非会员需要审核
        if (signUpInfo.getNeedAudit() == 0 || signUpInfo.getNeedAudit() == 3) {
            needAudit = false;
        } else if (signUpInfo.getNeedAudit() == 1) {
            // 也需要校验单位员工是否享有活动会员身份
            boolean isMember = memberService.getIsMember(userId, false);
            needAudit = !isMember;
        }
        if (isLive) {
            needAudit = signUpInfo.getLiveAudit();
        }

        return needAudit;
    }

    @Override
    public Long copySignUpInfo(Long suId, Long subjectId) {
        XhySignUpInfo signUpInfo = signUpInfoMapper.selectByPrimaryKey(suId);
        AssertUtils.error(signUpInfo == null, "报名信息不存在！");
        //复制表单
        if(signUpInfo.getFormId() != null){
            XhyForm form = formService.getForm(signUpInfo.getFormId());
            if(form != null){
                Long newFormId = formService.copyForm(form.getId(), form.getTitle());
                signUpInfo.setFormId(newFormId);
            }
        }
        //复制报名信息
        long newSuId = SequenceUtils.getLongSequence();
        signUpInfo.setId(newSuId);
        Date now = new Date();
        signUpInfo.setCreateTime(now);
        signUpInfo.setUpdateTime(now);
        if(subjectId != null){
            signUpInfo.setSubjectId(subjectId);
        }
        signUpInfoMapper.insertSelective(signUpInfo);
        //复制费用
        List<XhySignUpFee> feeList = signUpFeeQuerySupport.getFeeList(suId, signUpInfo.getShId());
        List<XhySignUpFee> newFeeList = feeList.stream().peek(fee -> {
            fee.setId(SequenceUtils.getLongSequence());
            fee.setSuId(newSuId);
            fee.setCreateTime(now);
            fee.setUpdateTime(now);
        }).collect(Collectors.toList());
        signUpFeeWriteSupport.addFeeList(newFeeList, signUpInfo);
        return newSuId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(XhySignUpInfo signUpInfo) {
        doUpdateById(signUpInfo, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(XhySignUpInfo signUpInfo, Integer shId) {
        doUpdateById(signUpInfo, shId, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateByIdSelective(XhySignUpInfo signUpInfo, Integer shId) {
        doUpdateById(signUpInfo, shId, false);
    }

    private void doUpdateById(XhySignUpInfo signUpInfo, Integer shId) {
        doUpdateById(signUpInfo, shId, true);
    }

    private void doUpdateById(XhySignUpInfo signUpInfo, Integer shId, boolean clearNullFields) {
        AssertUtils.error(signUpInfo == null || signUpInfo.getId() == null, "报名信息不存在");
        ZPExample example = new ZPExample(XhySignUpInfo.class);
        Example.Criteria criteria = example.or().andEqualTo("id", signUpInfo.getId())
                .andEqualTo("deleted", 0);
        if (shId != null) {
            criteria.andEqualTo("shId", shId);
        }
        XhySignUpInfo original = signUpInfoMapper.selectByExampleLimitOne(example);
        AssertUtils.error(original == null, shId == null ? "报名信息不存在" : "报名信息不存在或不属于当前协会");
        if (signUpInfo.getType() != null) {
            AssertUtils.error(!Objects.equals(signUpInfo.getType(), original.getType()), "报名信息不存在");
        }
        if (signUpInfo.getSubjectId() != null) {
            AssertUtils.error(!Objects.equals(signUpInfo.getSubjectId(), original.getSubjectId()),
                    "报名信息不存在");
        }
        // 归属字段只取库中事实，旧客户端或伪造请求不能借更新切换租户和报名事项。
        signUpInfo.setShId(original.getShId());
        signUpInfo.setType(original.getType());
        signUpInfo.setSubjectId(original.getSubjectId());
        signUpInfo.setDeleted(null);

        Integer certAwardCondition = signUpInfo.getCertAwardCondition();
        if (Objects.equals(original.getType(), SignUpTypeEnum.ACTIVITY.getType())) {
            if (certAwardCondition == null && signUpInfo.getNeedSignCredit() != null) {
                certAwardCondition = signUpInfo.getNeedSignCredit() ? 3 : 1;
                signUpInfo.setCertAwardCondition(certAwardCondition);
            }
            if (certAwardCondition != null) {
                AssertUtils.error(certAwardCondition != 0 && certAwardCondition != 1 && certAwardCondition != 3,
                        "活动自动发证条件不正确");
                if (certAwardCondition == 3) {
                    ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(
                            original.getShId(), original.getSubjectId());
                    AssertUtils.error(activity == null || !Integer.valueOf(1).equals(activity.getNeedSign()),
                            "未开启签到时不能选择签到成功后自动发证");
                }
                signUpInfo.setNeedSignCredit(certAwardCondition == 3);
            }
        } else if (Objects.equals(original.getType(), SignUpTypeEnum.TRAINING.getType())) {
            if (certAwardCondition != null) {
                AssertUtils.error(certAwardCondition != 0 && certAwardCondition != 1 && certAwardCondition != 2,
                        "培训自动发证条件不正确");
                if (certAwardCondition == 2) {
                    TrainingSignUpBo course = trainingSignUpReadSpi.getSubjectTimeRange(
                            SignUpTypeEnum.TRAINING.getType(), original.getSubjectId());
                    AssertUtils.error(course == null || course.getExaminationId() == null
                                    || course.getExaminationId() <= 0,
                            "未关联考试时不能选择考试通过后发证");
                }
            }
        } else {
            // 非活动/非培训类型不启用自动发证条件，防止落库后影响批量发证筛选条件。
            signUpInfo.setCertAwardCondition(null);
        }
        // 报名缴费时段：null 表示本次请求没带该字段（部分更新），空串表示清空，有值则校验成对/格式/先后
        RegPayTimeUtils.assertValidConfig(signUpInfo);
        // 至少一侧显式传了空串、且两侧都为空 = 管理员清空了时段：
        // 先置 null 让 selective 不写空串，保存后再显式置 NULL；两侧都是 null 表示本次不动这两列
        boolean clearRegPayTime = (signUpInfo.getRegPayStartTime() != null
                || signUpInfo.getRegPayEndTime() != null)
                && StringUtils.isBlank(signUpInfo.getRegPayStartTime())
                && StringUtils.isBlank(signUpInfo.getRegPayEndTime());
        if (clearRegPayTime) {
            signUpInfo.setRegPayStartTime(null);
            signUpInfo.setRegPayEndTime(null);
        }
        normalizeGroupDiscount(signUpInfo);
        // validDays 变化时同步报名人过期时间：>0 按报名时间重算，-1/0 表示不过期则清空
        if (signUpInfo.getValidDays() != null) {
            if (!Objects.equals(signUpInfo.getValidDays(), original.getValidDays())) {
                signUpInfoMapper.updateSignUserExpireTime(signUpInfo.getId(), signUpInfo.getValidDays());
            }
        }
        signUpInfo.setUpdateTime(new Date());
        signUpInfoMapper.updateByPrimaryKeySelective(signUpInfo);
        // updateByPrimaryKeySelective 跳过 null 字段，对需要支持清空的字段单独置 null
        if (clearNullFields && (signUpInfo.getRegistrationLimit() == null
                || signUpInfo.getMultiRegisterLimit() == null
                || signUpInfo.getStartTime() == null
                || signUpInfo.getEndTime() == null)) {
            signUpInfoMapper.setNullField(signUpInfo);
        }
        // 缴费时段清空：显式置 NULL（不依赖 selective 对空串的处理，避免 Nacos 打开 notEmpty 后清空失效）
        // 带 shId 条件按租户更新；请求没带 shId（管理后台都会带）时跳过，宁可不生效也不按主键裸写
        if (clearRegPayTime && signUpInfo.getId() != null && signUpInfo.getShId() != null) {
            signUpInfoMapper.clearRegPayTime(signUpInfo.getId(), signUpInfo.getShId());
        }
    }

    private void normalizeGroupDiscount(XhySignUpInfo signUpInfo) {
        boolean hasGroupDiscountConfig = signUpInfo.getGroupDiscountEnable() != null
                || signUpInfo.getGroupDiscountNum() != null || signUpInfo.getGroupDiscount() != null
                || signUpInfo.getGroupPreferType() != null;
        if (!hasGroupDiscountConfig) {
            return;
        }
        if (signUpInfo.getGroupDiscountEnable() == null) {
            signUpInfo.setGroupDiscountEnable(false);
        }
        if (signUpInfo.getGroupDiscountNum() == null) {
            signUpInfo.setGroupDiscountNum(3);
        }
        if (signUpInfo.getGroupPreferType() == null) {
            signUpInfo.setGroupPreferType(1);
        }
        AssertUtils.error(signUpInfo.getGroupPreferType() != 1 && signUpInfo.getGroupPreferType() != 2,
                "团购优惠类型不正确");
        AssertUtils.error(signUpInfo.getGroupDiscountNum() < 2, "团购人数不能小于2");

        if (!Boolean.TRUE.equals(signUpInfo.getGroupDiscountEnable())) {
            if (signUpInfo.getGroupDiscount() == null) {
                signUpInfo.setGroupDiscount(BigDecimal.TEN);
            }
            return;
        }

        if (Objects.equals(signUpInfo.getGroupPreferType(), 2)) {
            // 价格模式：校验上线票种均已配置团购价
            if (signUpInfo.getId() != null) {
                List<XhySignUpFee> ticketFees = signUpFeeQuerySupport.getFeeList(signUpInfo.getId(), signUpInfo.getShId())
                        .stream()
                        .filter(fee -> Objects.equals(fee.getFeeType(), 0))
                        .filter(fee -> !Boolean.FALSE.equals(fee.getOnline()))
                        .collect(Collectors.toList());
                for (XhySignUpFee ticketFee : ticketFees) {
                    AssertUtils.error(ticketFee.getGroupFee() == null, "开启团购价格后，票种团购价不能为空");
                    AssertUtils.error(ticketFee.getGroupFee().compareTo(BigDecimal.ZERO) < 0, "票种团购价不能小于0");
                }
            }
            if (signUpInfo.getGroupDiscount() == null) {
                signUpInfo.setGroupDiscount(BigDecimal.TEN);
            }
            return;
        }

        // 折扣模式
        if (signUpInfo.getGroupDiscount() == null) {
            signUpInfo.setGroupDiscount(BigDecimal.TEN);
        }
        AssertUtils.error(signUpInfo.getGroupDiscount().compareTo(BigDecimal.ZERO) < 0
                || signUpInfo.getGroupDiscount().compareTo(BigDecimal.TEN) > 0, "团购折扣必须在0到10之间");
    }

    @Override
    public List<XhySignUpFee> getFeeList(Long suId, Integer shId) {
        return signUpFeeQuerySupport.getFeeList(suId, shId);
    }

    @Override
    public List<XhySignUpFee> getOnlineFeeList(Long suId, Integer shId) {
        return signUpFeeQuerySupport.getOnlineFeeList(suId, shId);
    }

    @Override
    public void createFee(XhySignUpFee fee) {
        signUpFeeWriteSupport.createFee(fee);
    }

    @Override
    public void updateFee(XhySignUpFee fee) {
        signUpFeeWriteSupport.updateFee(fee);
    }

    @Override
    public XhySignUpFee getFeeById(Long feeId) {
        return signUpFeeQuerySupport.getFeeById(feeId);
    }


    @Override
    public Map<Long, XhySignUpFee> getFeeBySubjectIds(List<Long> subjectIds, int type) {
        if (subjectIds.isEmpty()) {
            return new HashMap<>(0);
        }
        List<XhySignUpFee> feeList = signUpInfoMapper.getFeeBySubjectIds(subjectIds, type);
        return feeList.stream().collect(Collectors.toMap(XhySignUpFee::getSubjectId, e -> e, (a, b) -> a));
    }

    @Override
    public List<XhySignUpInfo> lastSignInfos(Integer shId, Integer type, String title) {
        ZPExample example = new ZPExample(XhySignUpInfo.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (type != null) {
            criteria.andEqualTo("type", type);
        }
        if (StringUtils.isNotBlank(title)) {
            criteria.andLike("title", "%" + title + "%");
        }
        example.setOrderByClause("create_time desc");
        PageHelper.startPage(1, 10);
        return signUpInfoMapper.selectByExample(example);
    }

    @Override
    public void updateTime(Long subjectId, Date startTime, Date endTime) {
        XhySignUpInfo info = getSignUpInfoById(subjectId);
        info.setStartTime(startTime);
        info.setEndTime(endTime);
        signUpInfoMapper.updateByPrimaryKey(info);
    }

    @Override
    public void delete(Long id) {
        signUpInfoMapper.logicDeleteById(id);
    }

    @Override
    public XhySignUpFee getResitFee(Long suId) {
        return signUpFeeQuerySupport.getResitFee(suId);
    }

    @Override
    public XhySignUpInfo getSignUpInfoBySubjectIdAndShId(Integer shId, Long subjectId) {
        ZPExample example = new ZPExample(XhySignUpInfo.class);
        example.and().andEqualTo("subjectId", subjectId)
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0);
        XhySignUpInfo signUpInfo = signUpInfoMapper.selectByExampleLimitOne(example);
        AssertUtils.error(signUpInfo == null, "未找到报名配置！");
        return signUpInfo;
    }

    @Override
    public XhySignUpInfo getActivitySignUpInfo(Integer shId, Long activityId) {
        if (shId == null || activityId == null) {
            return null;
        }
        // 只认活动报名配置（type=1）：培训/考试的 subject_id 与活动 id 分属不同空间，不按类型过滤会撞号
        ZPExample example = new ZPExample(XhySignUpInfo.class);
        example.and().andEqualTo("shId", shId).andEqualTo("subjectId", activityId)
                .andEqualTo("type", 1).andEqualTo("deleted", 0);
        return signUpInfoMapper.selectByExampleLimitOne(example);
    }

    @Override
    public XhySignUpInfo getSignUpInfoBySubjectIdAndTypeAndShId(Integer shId, Long subjectId, Integer type) {
        if (shId == null || subjectId == null || type == null) {
            return null;
        }
        ZPExample example = new ZPExample(XhySignUpInfo.class);
        example.and().andEqualTo("shId", shId).andEqualTo("subjectId", subjectId)
                .andEqualTo("type", type).andEqualTo("deleted", 0);
        return signUpInfoMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void deleteBySubjectId(Long subjectId, Integer shId) {
        ZPExample example = new ZPExample(XhySignUpInfo.class);
        example.and().andEqualTo("subjectId", subjectId)
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0);
        XhySignUpInfo record = new XhySignUpInfo();
        record.setDeleted(true);
        signUpInfoMapper.updateByExampleSelective(record, example);
    }

    /**
     * 修改是否必选附加费用配置
     * @param suId 报名id
     * @param isRequired 是否必选
     */
    @Override
    public int updateAddFeeRequiredConfig(Long suId, Boolean isRequired){
        XhySignUpInfo signUpInfo = new XhySignUpInfo();
        signUpInfo.setId(suId);
        signUpInfo.setAddFeeRequired(isRequired);
        return signUpInfoMapper.updateByPrimaryKeySelective(signUpInfo);
    }

    /**
     * 获取是否必选附加费用配置
     * @param suId 报名id
     * @return 是否必选附加费用
     */
    @Override
    public Boolean getAddFeeRequiredConfig(Long suId) {
        XhySignUpInfo signUpInfo = getSignUpInfoById(suId);
        return signUpInfo != null ? signUpInfo.getAddFeeRequired() : null;
    }

}
