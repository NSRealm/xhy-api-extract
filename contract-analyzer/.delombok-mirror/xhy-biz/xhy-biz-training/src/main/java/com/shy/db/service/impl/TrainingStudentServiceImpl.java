package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.DesensitizedUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.dto.UserIdentityDto;
import com.shy.common.event.TrainingStudentChangedEvent;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.BatchExecutor;
import com.shy.db.dao.TrainingStudentMapper;
import com.shy.db.dao.ZpTrainingCourseMapper;
import com.shy.db.entity.XhyTrainingStudent;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.entity.ZpTrainingCourse;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.ExpertQueryService;
import com.shy.db.service.MemberUserService;
import com.shy.db.service.TrainingStudentService;
import com.shy.db.service.support.TrainingStudentStatsSupport;
import com.shy.db.vo.TrainingStudentCourseVo;
import com.shy.db.vo.TrainingStudentExamVo;
import com.shy.db.vo.TrainingStudentLessonVo;
import com.shy.db.vo.TrainingStudentListVo;
import com.shy.db.vo.TrainingStudentProfileVo;
import com.shy.db.vo.UserManageVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 学员管理服务实现。
 */
@Service
public class TrainingStudentServiceImpl implements TrainingStudentService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(TrainingStudentServiceImpl.class);
    @Resource
    private TrainingStudentMapper trainingStudentMapper;
    /**
     * 学员冗余数据重算只依赖 Mapper，抽成独立组件供回填服务共用（超管只放行 Mapper 级的类）。
     */
    @Resource
    private TrainingStudentStatsSupport trainingStudentStatsSupport;
    @Resource
    private ZpTrainingCourseMapper trainingCourseMapper;
    @Resource
    private MemberUserService memberUserService;
    @Resource
    private ChamberConfigService chamberConfigService;
    @Resource
    private ExpertQueryService expertQueryService;

    @Override
    public Map<String, Object> getStudentList(Integer shId, Integer page, Integer limit, String keyword) {
        PageHelper.startPage(page, limit);
        List<TrainingStudentListVo> list = trainingStudentMapper.listStudents(shId, StringUtils.trimToNull(keyword));
        long total = PageInfo.of(list).getTotal();
        fillStudentUserInfo(shId, list);
        Map<String, Object> result = new HashMap<>(2);
        result.put("list", list);
        result.put("count", (int) total);
        return result;
    }

    @Override
    public TrainingStudentProfileVo getStudentProfile(Integer shId, Long userId) {
        AssertUtils.error(shId == null || userId == null || userId <= 0, "缺少学员信息");
        // 先确认是本协会未删除学员，再补用户资料，避免详情接口扫到任意用户。
        XhyTrainingStudent query = new XhyTrainingStudent();
        query.setShId(shId);
        query.setUserId(userId);
        query.setDeleted(false);
        XhyTrainingStudent student = trainingStudentMapper.selectLimitOne(query, null, null);
        AssertUtils.error(student == null, "学员不存在");
        XhyUser user = memberUserService.getByIdWithMemberInfo(userId);
        AssertUtils.error(user == null || Boolean.TRUE.equals(user.getDeleted()) || !Objects.equals(shId, user.getShId()), "用户不存在");
        TrainingStudentProfileVo profile = new TrainingStudentProfileVo();
        profile.setUserId(userId);
        profile.setUsername(user.getUsername());
        // 头像与学员列表同一字段，避免再查一遍用户。
        profile.setOwnAvatar(user.getOwnAvatar());
        // 单位和职务与学员列表同一来源，都取用户表，保证两处看到的是同一行字。
        profile.setCompanyName(user.getCompanyName());
        profile.setCompanyJob(user.getCompanyJob());
        profile.setClassHours(student.getClassHours() == null ? BigDecimal.ZERO : student.getClassHours());
        profile.setMobile(maskMobileIfConfigured(shId, user.getMobile()));
        return profile;
    }

    @Override
    public List<TrainingStudentCourseVo> getTrainingRecords(Integer shId, Long userId) {
        checkUser(shId, userId);
        List<TrainingStudentCourseVo> records = trainingStudentMapper.listTrainingRecords(shId, userId);
        if (CollUtil.isNotEmpty(records)) {
            for (TrainingStudentCourseVo record : records) {
                record.setFeeName(feeNameWithCost(record.getFeeName(), record.getCost()));
            }
        }
        return records;
    }

    @Override
    public Map<String, Object> getCourseProgress(Integer shId, Long userId, Long courseId) {
        checkUser(shId, userId);
        ZpTrainingCourse course = trainingCourseMapper.selectByPrimaryKey(courseId);
        AssertUtils.error(course == null || Boolean.TRUE.equals(course.getDeleted()) || !Objects.equals(shId, course.getShId()), "课程不存在");
        TrainingStudentCourseVo header = trainingStudentMapper.getCourseProgressHeader(shId, userId, courseId);
        List<TrainingStudentLessonVo> lessons = trainingStudentMapper.listCourseLessons(shId, userId, courseId);
        Map<String, Object> result = new HashMap<>(8);
        result.put("courseId", courseId);
        result.put("courseTitle", course.getTitle());
        result.put("registrationTime", header == null ? null : header.getRegistrationTime());
        result.put("progress", header == null ? 0 : header.getProgress());
        result.put("requestId", header == null ? null : header.getRequestId());
        result.put("feeName", header == null ? null : feeNameWithCost(header.getFeeName(), header.getCost()));
        result.put("lessons", lessons);
        return result;
    }

    @Override
    public List<TrainingStudentExamVo> getExamRecords(Integer shId, Long userId) {
        checkUser(shId, userId);
        List<TrainingStudentExamVo> records = trainingStudentMapper.listExamRecords(shId, userId);
        if (CollUtil.isNotEmpty(records)) {
            for (TrainingStudentExamVo record : records) {
                record.setFeeName(feeNameWithCost(record.getFeeName(), record.getCost()));
            }
        }
        return records;
    }

    /**
     * 票种后面括号带实际支付金额，口径和报名列表一致。没有票种时不拼金额。
     */
    private String feeNameWithCost(String feeName, BigDecimal cost) {
        if (StringUtils.isBlank(feeName)) {
            return feeName;
        }
        String costStr;
        if (cost != null && cost.stripTrailingZeros().scale() <= 0) {
            costStr = cost.toBigInteger().toString();
        } else {
            costStr = cost != null ? cost.toString() : "0";
        }
        return feeName + "(" + costStr + "元)";
    }

    @Override
    public void updateStudentByEvent(TrainingStudentChangedEvent event) {
        if (event == null || event.getShId() == null || CollUtil.isEmpty(event.getUserIds())) {
            return;
        }
        if (event.getChangeType() == TrainingStudentChangedEvent.ChangeType.REGISTRATION_SUCCEEDED && event.getSignType() != null && !Objects.equals(event.getSignType(), SignUpTypeEnum.TRAINING.getType()) && !Objects.equals(event.getSignType(), SignUpTypeEnum.EXAM.getType())) {
            return;
        }
        // 事件可能来自批量导入，统一去重并分批，避免超长 VALUES/IN 影响数据库优化器。
        List<Long> userIds = event.getUserIds().stream().filter(id -> id != null && id > 0).collect(Collectors.collectingAndThen(Collectors.toCollection(LinkedHashSet::new), ArrayList::new));
        if (userIds.isEmpty()) {
            return;
        }
        if (event.getChangeType() == TrainingStudentChangedEvent.ChangeType.STUDY_TIME) {
            // 学习事件只对应一个用户：已建档只推进学习时间，未建档才按流水合计建档。
            trainingStudentStatsSupport.updateLastStudyTime(event.getShId(), userIds.get(0), event.getStudyTime());
            return;
        }
        BatchExecutor.batch(userIds, batch -> {
            if (event.getChangeType() == TrainingStudentChangedEvent.ChangeType.REGISTRATION_SUCCEEDED || event.getChangeType() == TrainingStudentChangedEvent.ChangeType.CLASS_HOUR) {
                // 报名成功即确保学员行存在并校准累计值；后续取消、退款只影响报名记录，不能移出名单。
                // 学时增删在来源事务内按最终流水校准，写入失败由异常触发整个来源事务回滚。
                trainingStudentStatsSupport.updateClassHours(event.getShId(), batch);
            } else {
                // 培训换人会同时迁移观看和学时流水，必须允许旧用户时间下降或清空，故按最终数据全量重算。
                trainingStudentStatsSupport.updateStudentStats(event.getShId(), batch);
            }
            return Collections.emptyList();
        });
    }

    /**
     * 学时流水与学员累计必须在同一本地事务内更新，任一写入失败都由异常触发整体回滚。
     */
    @EventListener
    public void onClassHourChanged(TrainingStudentChangedEvent event) {
        if (event == null || event.getChangeType() != TrainingStudentChangedEvent.ChangeType.CLASS_HOUR) {
            return;
        }
        // CLASS_HOUR 禁止脱离来源事务消费，否则流水与累计可能再次出现不一致。
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            throw new IllegalStateException("学时变更事件必须在活动事务内同步消费");
        }
        updateStudentByEvent(event);
    }

    /**
     * 报名、学习时间和换人重算在来源事务提交后异步维护，避免回滚时提前写入学员数据。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onTrainingStudentChanged(TrainingStudentChangedEvent event) {
        if (event != null && event.getChangeType() == TrainingStudentChangedEvent.ChangeType.CLASS_HOUR) {
            // 学时已在来源事务内同步完成，提交后监听必须跳过，避免重复重算。
            return;
        }
        try {
            updateStudentByEvent(event);
        } catch (Exception exception) {
            // 提交后事件不能反向回滚来源事务，保留租户和用户信息便于补偿。
            log.error("维护学员冗余数据失败，shId={}，userIds={}，changeType={}", event.getShId(), event.getUserIds(), event.getChangeType(), exception);
        }
    }

    private void checkUser(Integer shId, Long userId) {
        XhyUser user = memberUserService.getByIdWithMemberInfo(userId);
        AssertUtils.error(user == null || Boolean.TRUE.equals(user.getDeleted()) || !Objects.equals(shId, user.getShId()), "用户不存在");
    }

    private void fillStudentUserInfo(Integer shId, List<TrainingStudentListVo> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        List<Long> userIds = list.stream().map(TrainingStudentListVo::getUserId).collect(Collectors.toList());
        Map<Long, XhyUser> userMap = memberUserService.getByIdsWithMemberInfo(userIds);
        Map<Long, ZpExpertInfo> expertMap = expertQueryService.getExpertMapByUserIds(userIds);
        List<UserManageVo> identityRows = userMap.values().stream().map(user -> {
            UserManageVo row = new UserManageVo();
            row.setShId(user.getShId());
            row.setUserId(user.getId());
            row.setCompanyId(user.getCompanyId());
            row.setCompanyName(user.getCompanyName());
            row.setMemberId(user.getMemberId());
            ZpExpertInfo expert = expertMap.get(user.getId());
            row.setExpertId(expert == null ? null : expert.getId());
            return row;
        }).collect(Collectors.toList());
        // 复用个人列表的身份装配，批量补齐会员、任职、专家和员工身份，避免在学员模块另造口径。
        memberUserService.buildPersonalIdentity(identityRows, shId, true);
        Map<Long, List<UserIdentityDto>> identityMap = identityRows.stream().collect(Collectors.toMap(UserManageVo::getUserId, UserManageVo::getIdentityList, (a, b) -> a));
        for (TrainingStudentListVo student : list) {
            XhyUser user = userMap.get(student.getUserId());
            if (user == null || !Objects.equals(shId, user.getShId())) {
                continue;
            }
            student.setUsername(user.getUsername());
            student.setOwnAvatar(user.getOwnAvatar());
            student.setMobile(user.getMobile());
            student.setIdCard(user.getIdCard());
            student.setCompanyName(user.getCompanyName());
            student.setCompanyJob(user.getCompanyJob());
            List<UserIdentityDto> identities = identityMap.get(student.getUserId());
            student.setIdentityList(CollUtil.isEmpty(identities) ? defaultUserIdentity() : identities);
        }
        coverSensitiveFields(shId, list);
    }

    private List<UserIdentityDto> defaultUserIdentity() {
        UserIdentityDto identity = new UserIdentityDto();
        identity.setIdentity("用户");
        return Collections.singletonList(identity);
    }

    private void coverSensitiveFields(Integer shId, List<TrainingStudentListVo> list) {
        if (!chamberConfigService.checkListCoverMobile(shId, true)) {
            return;
        }
        // 与会员列表保持同一口径：手机号用标准掩码，身份证保留前 3 后 4。
        for (TrainingStudentListVo student : list) {
            student.setMobile(maskMobile(student.getMobile()));
            if (StringUtils.isNotBlank(student.getIdCard())) {
                student.setIdCard(DesensitizedUtil.idCardNum(student.getIdCard(), 3, 4));
            }
        }
    }

    /**
     * 列表和详情共用协会「列表手机号掩码」。未开启时原样返回，避免两处各写一套。
     */
    private String maskMobileIfConfigured(Integer shId, String mobile) {
        if (!chamberConfigService.checkListCoverMobile(shId, true)) {
            return mobile;
        }
        return maskMobile(mobile);
    }

    private String maskMobile(String mobile) {
        if (StringUtils.isBlank(mobile)) {
            return mobile;
        }
        return DesensitizedUtil.mobilePhone(mobile);
    }
}
