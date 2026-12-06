package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.LoginBo;
import com.shy.common.bo.UserBo;
import com.shy.common.enums.UserAttendSubjectTypeEnum;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyUserAttendMapper;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.XhyUserAttend;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.SignUpInfoService;
import com.shy.db.service.SignUpUserBasicService;
import com.shy.db.service.UserAttendWriteService;
import com.shy.db.spi.activity.ActivitySignUpBo;
import com.shy.db.spi.activity.ActivitySignUpReadSpi;
import com.shy.db.spi.attend.UserAttendWriteSpi;
import com.shy.db.spi.login.LoginReadSpi;
import com.shy.db.spi.member.MemberReadSpi;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.spi.training.TrainingSignUpBo;
import com.shy.db.spi.training.TrainingSignUpReadSpi;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 「我的参与」写入服务实现（signup 域）——「我的参与」投影的唯一写入入口。
 * 原装配层 UserAttendServiceImpl 的集中事件监听（上帝事件+SpEL 分诊）已按域拆分：
 * 报名类型解析归属各域（活动/培训经只读 SPI 取主体信息），本服务只负责统一构造、去重、落库。
 * 报名子服务（SignUpUserBasicService/SignUpInfoService）均直调真实服务、无 @Lazy：本服务被各业务域 Service 注入，
 * 而 signup/activity 与 积分→流程→检索 链路存在装配环，@Lazy 在注入点打断（运行期首用时才解析真实 bean，
 * 彼时容器已就绪）；LoginReadSpi / MemberUserSpi 两处 @Lazy 已随 #4049 批4 拆环删除。
 */
@Service
public class UserAttendWriteServiceImpl implements UserAttendWriteService, UserAttendWriteSpi {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserAttendWriteServiceImpl.class);
    @Resource
    private XhyUserAttendMapper userAttendMapper;
    // 报名单位归属写入与主体类型/参与记录查询原语下沉到支撑类：#4049 断环（SignUpFormServiceImpl 直调该支撑），
    // 本服务剩余方法也复用它，保证只有一份实现
    @Resource
    private UserAttendRegistrationWriteSupport userAttendRegistrationWriteSupport;
    // 原注入聚合门面 SignUpUserService（其 getByIds 即 SignUpUserBasicService 的一行转发）：
    // 直调真实服务 ⇒ 断掉「下层反向依赖门面」这条边，其上的 @Lazy 随之删除（#4049 环治理）
    @Resource
    private SignUpUserBasicService signUpUserBasicService;
    @Resource
    private SignUpInfoService signUpInfoService;
    @Resource
    private ActivitySignUpReadSpi activitySignUpReadSpi;
    @Resource
    private TrainingSignUpReadSpi trainingSignUpReadSpi;
    @Resource
    private LoginReadSpi loginReadSpi;
    @Resource
    private MemberReadSpi memberReadSpi;
    @Resource
    private MemberUserSpi memberUserSpi;

    @Override
    public void syncRegistrationAttends(List<XhySignUpUser> signUpUsers) {
        try {
            doSyncRegistrationAttends(signUpUsers);
        } catch (Exception e) {
            log.error("syncRegistrationAttends:", e);
        }
    }

    @Override
    public void syncRegistrationAttendsByIds(List<Long> signUpUserIds) {
        try {
            if (CollUtil.isEmpty(signUpUserIds)) {
                return;
            }
            // 仅持有报名记录 id 的入口：批量加载后走统一同步逻辑
            syncRegistrationAttends(signUpUserBasicService.getByIds(signUpUserIds));
        } catch (Exception e) {
            log.error("syncRegistrationAttendsByIds:", e);
        }
    }

    @Override
    public void updateRegistrationCompany(List<XhySignUpUser> signUpUsers) {
        // 写实现下沉到 UserAttendRegistrationWriteSupport（#4049 断环：SignUpFormServiceImpl 直调该支撑）
        userAttendRegistrationWriteSupport.updateRegistrationCompany(signUpUsers);
    }

    @Override
    public void syncRegistrationCancel(Integer shId, Integer signType, Long subjectId, List<Long> userIds) {
        try {
            doSyncRegistrationCancel(shId, signType, subjectId, userIds);
        } catch (Exception e) {
            log.error("syncRegistrationCancel:", e);
        }
    }

    @Override
    public void addPublishedAttend(Integer shId, Long subjectId, Integer subjectType, Long userId, Date attendTime) {
        try {
            doAddPublishedAttend(shId, subjectId, subjectType, userId, attendTime);
        } catch (Exception e) {
            log.error("addPublishedAttend:", e);
        }
    }

    @Override
    public void updateTime(Integer shId, Integer subjectType, Long subjectId, Date startTime, Date endTime) {
        try {
            userAttendMapper.updateTime(shId, subjectType, subjectId, startTime, endTime);
        } catch (Exception e) {
            log.error("updateTime:", e);
        }
    }

    @Override
    public void updateAttendTime(Integer shId, Long subjectId, Integer subjectType, List<Long> userIds, Date attendTime) {
        try {
            List<XhyUserAttend> attends = findBySubjectIdAndSubjectType(shId, subjectId, subjectType, userIds);
            if (CollUtil.isEmpty(attends)) {
                return;
            }
            // 过滤无效用户后批量更新签到时间
            attends = attends.stream().filter(e -> e.getUserId() != null && e.getUserId() != 0).collect(Collectors.toList());
            attends.forEach(e -> e.setAttendTime(attendTime));
            userAttendMapper.batchUpdateSelective(attends);
        } catch (Exception e) {
            log.error("updateAttendTime:", e);
        }
    }

    @Override
    public void upsertParticipationAttend(Integer shId, Long userId, Integer subjectType, Long subjectId, Date startTime, Date endTime, boolean mergeIfExisting) {
        // 与迁移前装配层直调语义一致：此路径不吞异常，写失败随问卷提交事务回滚（区别于事件类路径的吞异常语义）
        doUpsertParticipationAttend(shId, userId, subjectType, subjectId, startTime, endTime, mergeIfExisting);
    }

    /**
     * 问卷/投票/信息收集/数据上报提交后的「我的参与」同步（原装配层 addOrUpdateParticipationAfterQuestionnaireCommit 上提）：
     * mergeIfExisting 为 true 时已有同一条参与记录则更新，否则新增。
     */
    private void doUpsertParticipationAttend(Integer shId, Long userId, Integer subjectType, Long subjectId, Date startTime, Date endTime, boolean mergeIfExisting) {
        if (userId == null || userId == 0) {
            return;
        }
        Date now = new Date();
        if (mergeIfExisting) {
            XhyUserAttend existing = findBySubjectIdAndSubjectType(shId, subjectId, subjectType, userId);
            if (existing != null) {
                existing.setAttendTime(now);
                existing.setUpdateTime(now);
                existing.setStartTime(startTime);
                existing.setEndTime(endTime);
                userAttendMapper.updateByPrimaryKeySelective(existing);
                return;
            }
        }
        XhyUserAttend attend = new XhyUserAttend();
        attend.setAttendTime(now);
        attend.setId(SequenceUtils.getLongSequence());
        attend.setUserId(userId);
        attend.setCompanyId(resolveCompanyId(shId, userId));
        attend.setShId(shId);
        attend.setType(1);
        attend.setStartTime(startTime);
        attend.setEndTime(endTime);
        attend.setSubjectId(subjectId);
        attend.setSubjectType(subjectType);
        userAttendMapper.insertSelective(attend);
    }

    /**
     * 报名参与同步主流程：报名类型→参与主体信息解析（各域 SPI）→构造记录→按用户去重→批量插入。
     */
    private void doSyncRegistrationAttends(List<XhySignUpUser> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(list.get(0).getSuId());
        if (signUpInfo == null) {
            return;
        }
        Integer shId = signUpInfo.getShId();
        Long subjectId = signUpInfo.getSubjectId();
        Integer subjectType;
        Date startTime;
        Date endTime;
        if (Objects.equals(signUpInfo.getType(), SignUpTypeEnum.ACTIVITY.getType())) {
            // 活动：主体类型映射与起止时间经活动域 SPI 解析（报名域不感知 ActivityTypeEnum）
            ActivitySignUpBo bo = activitySignUpReadSpi.getSignUpInfo(shId, subjectId);
            if (bo == null || bo.getAttendSubjectType() == null) {
                return;
            }
            subjectType = bo.getAttendSubjectType();
            startTime = bo.getActivityStartTime();
            endTime = bo.getActivityEndTime();
        } else if (Objects.equals(signUpInfo.getType(), SignUpTypeEnum.TRAINING.getType())) {
            // 培训：固定映射 + 课程时间经培训域 SPI 解析
            TrainingSignUpBo bo = trainingSignUpReadSpi.getSubjectTimeRange(signUpInfo.getType(), subjectId);
            if (bo == null) {
                return;
            }
            subjectType = UserAttendSubjectTypeEnum.TRAINING.getType();
            startTime = bo.getStartTime();
            endTime = bo.getEndTime();
        } else if (Objects.equals(signUpInfo.getType(), SignUpTypeEnum.EXAM.getType())) {
            // 考试：固定映射 + 考试时间经培训域 SPI 解析
            TrainingSignUpBo bo = trainingSignUpReadSpi.getSubjectTimeRange(signUpInfo.getType(), subjectId);
            if (bo == null) {
                return;
            }
            subjectType = UserAttendSubjectTypeEnum.EXAM.getType();
            startTime = bo.getStartTime();
            endTime = bo.getEndTime();
        } else if (Objects.equals(signUpInfo.getType(), SignUpTypeEnum.CONTINUE_EDUCATION.getType())) {
            // 继续教育：时间取报名单自身，但须主体仍存在（与原集中监听行为一致），经培训域 SPI 校验存在性
            TrainingSignUpBo bo = trainingSignUpReadSpi.getSubjectTimeRange(signUpInfo.getType(), subjectId);
            if (bo == null) {
                return;
            }
            subjectType = UserAttendSubjectTypeEnum.CONTINUE_EDUCATION.getType();
            startTime = signUpInfo.getStartTime();
            endTime = signUpInfo.getEndTime();
        } else {
            // 展会/职业技能认定等类型不产生「我的参与」
            return;
        }
        List<XhyUserAttend> attends = buildRegistrationAttends(list, signUpInfo.getType(), shId, subjectId, subjectType, startTime, endTime);
        attends = filterExistingAttends(attends, shId, subjectId, subjectType);
        batchInsert(attends);
    }

    /**
     * 取消报名删除参与记录：signType=1 活动需经 SPI 解析参与主体类型（与报名写入同源映射，
     * 修复原实现直接拿 activityType 当主体类型导致线下培训等类型删不掉的错配），2/3/5 固定映射。
     */
    private void doSyncRegistrationCancel(Integer shId, Integer signType, Long subjectId, List<Long> userIds) {
        if (signType == null || shId == null || subjectId == null || CollUtil.isEmpty(userIds)) {
            return;
        }
        Integer subjectType = resolveRegistrationAttendSubjectType(shId, signType, subjectId);
        if (subjectType != null) {
            deleteByUserIds(shId, subjectId, subjectType, userIds);
        }
    }

    private Integer resolveRegistrationAttendSubjectType(Integer shId, Integer signType, Long subjectId) {
        // 实现已搬到 UserAttendRegistrationWriteSupport（与 updateRegistrationCompany 同源），此处委托
        return userAttendRegistrationWriteSupport.resolveRegistrationAttendSubjectType(shId, signType, subjectId);
    }

    /**
     * 发布型参与记录（我发布的，type=2）：与活动报名无关，直接按发布者写入。
     */
    private void doAddPublishedAttend(Integer shId, Long subjectId, Integer subjectType, Long userId, Date attendTime) {
        if (userId == null || userId == 0) {
            return;
        }
        XhyUserAttend attend = new XhyUserAttend();
        attend.setAttendTime(attendTime);
        attend.setId(SequenceUtils.getLongSequence());
        attend.setUserId(userId);
        attend.setCompanyId(resolveCompanyId(shId, userId));
        attend.setShId(shId);
        attend.setType(2);
        attend.setSubjectId(subjectId);
        attend.setSubjectType(subjectType);
        userAttendMapper.insertSelective(attend);
    }

    /**
     * 问卷/投票/投稿/供求等非报名写入时补 companyId，单位会员动态按 company_id 查询才能命中。
     * 优先当前登录会员所属单位，其次用户作为单位会员/员工关联的单位。
     */
    private Long resolveCompanyId(Integer shId, Long userId) {
        try {
            LoginBo login = loginReadSpi.getByUserId(userId);
            Long memberId = login != null ? login.getMemberId() : null;
            Long companyId = memberReadSpi.getCompanyId(memberId);
            if (companyId != null && companyId > 0) {
                return companyId;
            }
            List<Long> companyIds = memberUserSpi.getCompanyIdsByUserMemberInfo(userId, MemberTypeEnum.COMPANY.getMemberType());
            Long firstCompanyId = firstValidId(companyIds);
            if (firstCompanyId != null) {
                return firstCompanyId;
            }
            UserBo user = memberUserSpi.getByIdWithMemberInfo(userId);
            if (user != null && user.getCompanyId() != null && user.getCompanyId() > 0) {
                return user.getCompanyId();
            }
            return firstValidId(memberUserSpi.findCompanyIdByUser(shId, userId, null));
        } catch (Exception e) {
            log.warn("resolveCompanyId failed, shId={}, userId={}", shId, userId, e);
            return null;
        }
    }

    private Long firstValidId(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return null;
        }
        return ids.stream().filter(id -> id != null && id > 0).findFirst().orElse(null);
    }

    /**
     * 由报名记录构造参与记录：过滤无效用户，按报名类型解析参与时间。
     */
    private List<XhyUserAttend> buildRegistrationAttends(List<XhySignUpUser> list, Integer signUpType, Integer shId, Long subjectId, Integer subjectType, Date startTime, Date endTime) {
        return list.stream().filter(e -> e.getUserId() != null && e.getUserId() != 0).map(e -> {
            XhyUserAttend attend = new XhyUserAttend();
            attend.setId(SequenceUtils.getLongSequence());
            attend.setUserId(e.getUserId());
            attend.setCompanyId(e.getCompanyId());
            attend.setAttendTime(resolveRegistrationAttendTime(signUpType, e));
            attend.setType(1);
            attend.setShId(shId);
            attend.setStartTime(startTime);
            attend.setEndTime(endTime);
            attend.setSubjectId(subjectId);
            attend.setSubjectType(subjectType);
            return attend;
        }).collect(Collectors.toList());
    }

    /**
     * 报名参与时间解析：继续教育取报名创建时间、培训取当前时间、其余取签到时间。
     */
    private Date resolveRegistrationAttendTime(Integer signUpType, XhySignUpUser signUpUser) {
        if (Objects.equals(signUpType, SignUpTypeEnum.CONTINUE_EDUCATION.getType())) {
            return signUpUser.getCreateTime() != null ? signUpUser.getCreateTime() : new Date();
        }
        if (Objects.equals(signUpType, SignUpTypeEnum.TRAINING.getType())) {
            return new Date();
        }
        return signUpUser.getCheckTime();
    }

    /**
     * 按用户过滤已存在的参与记录（同主体+类型+用户不重复）。
     */
    private List<XhyUserAttend> filterExistingAttends(List<XhyUserAttend> attends, Integer shId, Long subjectId, Integer subjectType) {
        if (CollUtil.isEmpty(attends)) {
            return attends;
        }
        List<Long> userIds = attends.stream().map(XhyUserAttend::getUserId).collect(Collectors.toList());
        List<XhyUserAttend> existing = findBySubjectIdAndSubjectType(shId, subjectId, subjectType, userIds);
        if (CollUtil.isEmpty(existing)) {
            return attends;
        }
        Set<Long> existingUserIds = existing.stream().map(XhyUserAttend::getUserId).collect(Collectors.toSet());
        return attends.stream().filter(attend -> !existingUserIds.contains(attend.getUserId())).collect(Collectors.toList());
    }

    private void batchInsert(List<XhyUserAttend> attends) {
        if (CollUtil.isEmpty(attends)) {
            return;
        }
        userAttendMapper.batchInsertSelectiveWithoutGeneratedKeys(attends);
    }

    private List<XhyUserAttend> findBySubjectIdAndSubjectType(Integer shId, Long subjectId, Integer subjectType, List<Long> userIds) {
        // 实现已搬到 UserAttendRegistrationWriteSupport（与 updateRegistrationCompany 同源），此处委托
        return userAttendRegistrationWriteSupport.findBySubjectIdAndSubjectType(shId, subjectId, subjectType, userIds);
    }

    private XhyUserAttend findBySubjectIdAndSubjectType(Integer shId, Long subjectId, Integer subjectType, Long userId) {
        // 实现已搬到 UserAttendRegistrationWriteSupport（与 updateRegistrationCompany 同源），此处委托
        return userAttendRegistrationWriteSupport.findBySubjectIdAndSubjectType(shId, subjectId, subjectType, userId);
    }

    private void deleteByUserIds(Integer shId, Long subjectId, Integer subjectType, List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return;
        }
        ZPExample example = new ZPExample(XhyUserAttend.class);
        example.and().andEqualTo("shId", shId).andEqualTo("subjectId", subjectId).andEqualTo("subjectType", subjectType).andIn("userId", userIds).andEqualTo("deleted", false);
        XhyUserAttend attend = new XhyUserAttend();
        attend.setDeleted(true);
        attend.setUpdateTime(new Date());
        userAttendMapper.updateByExampleSelective(attend, example);
    }
}
