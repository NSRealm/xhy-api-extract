package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.enums.UserAttendSubjectTypeEnum;
import com.shy.db.dao.XhyUserAttendMapper;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.XhyUserAttend;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.support.SignUpInfoQuerySupport;
import com.shy.db.spi.activity.ActivitySignUpBo;
import com.shy.db.spi.activity.ActivitySignUpReadSpi;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 报名「我的参与」单位归属写入支撑（signup 域）：只依赖 {@link XhyUserAttendMapper}、
 * mapper-only 的 {@link SignUpInfoQuerySupport} 与活动域只读 SPI，不注入任何业务 Service。
 * <p>
 * 方法体整段搬自 {@code UserAttendWriteServiceImpl}（条件与语句逐字照搬，含该服务内的三个共用助手
 * {@code resolveRegistrationAttendSubjectType} / {@code findBySubjectIdAndSubjectType} 两个重载 ——
 * 它们同时被 {@code UserAttendWriteServiceImpl} 的其它方法使用，故一并搬入并已公开，
 * 原服务改为委托调用，避免两份实现）。
 * <p>
 * 目的（xhy Bean 循环依赖治理 #4049）：{@code SignUpFormServiceImpl} 原先为这一处写注入
 * {@code UserAttendWriteService}，构成同层横向依赖并参与 signup 核心区的大环；改走本支撑后该边消失。
 * <p>
 * ⚠️ 本类**不得反向依赖** {@code UserAttendWriteServiceImpl}（否则会把断开的环重新接上）。
 * <p>
 * 路由口径：本类位于 {@code com.shy.db.service.impl} 包内（在 DataSourceAspect 切点内），
 * 按方法名前缀路由到写库；上游事务照旧参与。
 */
@Component
public class UserAttendRegistrationWriteSupport {

    @Autowired
    private XhyUserAttendMapper userAttendMapper;
    @Autowired
    private SignUpInfoQuerySupport signUpInfoQuerySupport;
    @Autowired
    private ActivitySignUpReadSpi activitySignUpReadSpi;

    /**
     * 报名单位修改后仅更新同一报名配置下已存在的参与记录，草稿和待审核报名不创建动态
     * （搬自 UserAttendWriteServiceImpl#updateRegistrationCompany，逐字照搬）
     */
    public void updateRegistrationCompany(List<XhySignUpUser> signUpUsers) {
        if (CollUtil.isEmpty(signUpUsers)) {
            return;
        }
        XhySignUpInfo signUpInfo = signUpInfoQuerySupport.getSignUpInfoById(signUpUsers.get(0).getSuId());
        if (signUpInfo == null) {
            return;
        }
        Integer subjectType = resolveRegistrationAttendSubjectType(signUpInfo.getShId(), signUpInfo.getType(),
                signUpInfo.getSubjectId());
        if (subjectType == null) {
            return;
        }
        Map<Long, Long> companyIds = signUpUsers.stream()
                .filter(user -> Objects.equals(user.getShId(), signUpInfo.getShId())
                        && Objects.equals(user.getSuId(), signUpInfo.getId())
                        && user.getUserId() != null && user.getUserId() > 0 && user.getCompanyId() != null)
                .collect(Collectors.toMap(XhySignUpUser::getUserId, XhySignUpUser::getCompanyId, (first, last) -> last));
        if (companyIds.isEmpty()) {
            return;
        }
        List<XhyUserAttend> existing = findBySubjectIdAndSubjectType(signUpInfo.getShId(), signUpInfo.getSubjectId(),
                subjectType, new ArrayList<>(companyIds.keySet()));
        List<XhyUserAttend> updates = new ArrayList<>();
        for (XhyUserAttend attend : existing) {
            Long companyId = companyIds.get(attend.getUserId());
            // 同一用户可能同时发布、参与，只移动参与投影，保留签到时间及发布归属。
            if (!Objects.equals(attend.getType(), 1) || Objects.equals(attend.getCompanyId(), companyId)) {
                continue;
            }
            XhyUserAttend update = new XhyUserAttend();
            update.setId(attend.getId());
            update.setCompanyId(companyId);
            update.setUpdateTime(new Date());
            updates.add(update);
        }
        if (!updates.isEmpty()) {
            userAttendMapper.batchUpdateSelective(updates);
        }
    }

    /**
     * 报名类型 → 参与主体类型解析（活动经活动域 SPI 取主体信息，其余固定映射，展会和技能认定返回 null）
     * （搬自 UserAttendWriteServiceImpl#resolveRegistrationAttendSubjectType，逐字照搬）
     */
    public Integer resolveRegistrationAttendSubjectType(Integer shId, Integer signType, Long subjectId) {
        if (Objects.equals(signType, SignUpTypeEnum.ACTIVITY.getType())) {
            ActivitySignUpBo bo = activitySignUpReadSpi.getSignUpInfo(shId, subjectId);
            return bo == null ? null : bo.getAttendSubjectType();
        } else if (Objects.equals(signType, SignUpTypeEnum.TRAINING.getType())) {
            return UserAttendSubjectTypeEnum.TRAINING.getType();
        } else if (Objects.equals(signType, SignUpTypeEnum.EXAM.getType())) {
            return UserAttendSubjectTypeEnum.EXAM.getType();
        } else if (Objects.equals(signType, SignUpTypeEnum.CONTINUE_EDUCATION.getType())) {
            return UserAttendSubjectTypeEnum.CONTINUE_EDUCATION.getType();
        }
        // 展会和技能认定尚无参与投影类型，不创建或修改其他业务动态。
        return null;
    }

    /**
     * 按主体+类型+用户集合查参与记录
     * （搬自 UserAttendWriteServiceImpl#findBySubjectIdAndSubjectType(List)，逐字照搬）
     */
    public List<XhyUserAttend> findBySubjectIdAndSubjectType(Integer shId, Long subjectId, Integer subjectType, List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return null;
        }
        ZPExample example = new ZPExample(XhyUserAttend.class);
        example.and().andEqualTo("shId", shId).andEqualTo("subjectId", subjectId)
                .andEqualTo("subjectType", subjectType).andIn("userId", userIds).andEqualTo("deleted", false);
        return userAttendMapper.selectByExample(example);
    }

    /**
     * 按主体+类型+单用户查一条参与记录
     * （搬自 UserAttendWriteServiceImpl#findBySubjectIdAndSubjectType(Long)，逐字照搬）
     */
    public XhyUserAttend findBySubjectIdAndSubjectType(Integer shId, Long subjectId, Integer subjectType, Long userId) {
        ZPExample example = new ZPExample(XhyUserAttend.class);
        example.and().andEqualTo("shId", shId).andEqualTo("subjectId", subjectId)
                .andEqualTo("subjectType", subjectType).andEqualTo("userId", userId).andEqualTo("deleted", false);
        return userAttendMapper.selectByExampleLimitOne(example);
    }
}
