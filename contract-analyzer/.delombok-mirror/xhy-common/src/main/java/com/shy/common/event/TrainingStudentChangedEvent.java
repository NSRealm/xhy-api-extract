package com.shy.common.event;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 学员冗余数据变更事件。
 *
 * <p>事件契约放在公共模块，来源域只负责发布，避免反向依赖培训域。CLASS_HOUR 在发布线程的
 * 本地事务内同步维护学员累计，其他类型在事务提交后异步维护。</p>
 */
public class TrainingStudentChangedEvent {

    /**
     * 变更类型。
     */
    public enum ChangeType {
        REGISTRATION_SUCCEEDED, CLASS_HOUR, STUDY_TIME, REDUNDANCY_RECALCULATE;
    }

    private final ChangeType changeType;
    private final Integer shId;
    private final List<Long> userIds;
    private final Date studyTime;
    private final Integer signType;

    private TrainingStudentChangedEvent(ChangeType changeType, Integer shId, List<Long> userIds, Date studyTime, Integer signType) {
        this.changeType = changeType;
        this.shId = shId;
        this.userIds = userIds;
        this.studyTime = studyTime;
        this.signType = signType;
    }

    /**
     * 创建报名成功事件。
     */
    public static TrainingStudentChangedEvent registrationSucceeded(Integer shId, List<Long> userIds, Integer signType) {
        return new TrainingStudentChangedEvent(ChangeType.REGISTRATION_SUCCEEDED, shId, userIds, null, signType);
    }

    /**
     * 创建学时流水变更事件；发布方必须处于本地数据库事务中，以保证流水与累计原子提交。
     */
    public static TrainingStudentChangedEvent classHour(Integer shId, List<Long> userIds) {
        return new TrainingStudentChangedEvent(ChangeType.CLASS_HOUR, shId, userIds, null, null);
    }

    /**
     * 创建学习时间变更事件。
     */
    public static TrainingStudentChangedEvent studyTime(Integer shId, Long userId, Date studyTime) {
        return new TrainingStudentChangedEvent(ChangeType.STUDY_TIME, shId, Collections.singletonList(userId), studyTime, null);
    }

    /**
     * 创建学员冗余重算事件。
     */
    public static TrainingStudentChangedEvent redundancyRecalculate(Integer shId, List<Long> userIds) {
        return new TrainingStudentChangedEvent(ChangeType.REDUNDANCY_RECALCULATE, shId, userIds, null, null);
    }

    public ChangeType getChangeType() {
        return this.changeType;
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<Long> getUserIds() {
        return this.userIds;
    }

    public Date getStudyTime() {
        return this.studyTime;
    }

    public Integer getSignType() {
        return this.signType;
    }
}
