package com.shy.db.dto;

import java.util.Date;

/**
 * 活动发起表决任务入参。
 * <p>只收发起页能改的字段；执行对象固定为"当前活动已报名的参会代表"，由服务端按报名名单解析，前端不可传。</p>
 */
public class ActivityVoteLaunchDto {
    /**
     * 活动 id
     */
    private Integer activityId;
    /**
     * 表决分组 id（必须未按组织架构限定）
     */
    private Long groupId;
    /**
     * 任务名称（为空时取分组名）
     */
    private String title;
    /**
     * 表决开始时间（可空）
     */
    private Date startTime;
    /**
     * 表决结束时间（必填）
     */
    private Date endTime;
    /**
     * 表决时手写签字
     */
    private Boolean handSigned;
    /**
     * 禁止弃权
     */
    private Boolean noAbstain;
    /**
     * 填写反对意见
     */
    private Boolean needVoteNote;
    /**
     * 发起后是否通知参会代表（null 视为通知，兼容老前端）
     */
    private Boolean notifyAttendees;

    public ActivityVoteLaunchDto() {
    }

    /**
     * 活动 id
     */
    public Integer getActivityId() {
        return this.activityId;
    }

    /**
     * 表决分组 id（必须未按组织架构限定）
     */
    public Long getGroupId() {
        return this.groupId;
    }

    /**
     * 任务名称（为空时取分组名）
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 表决开始时间（可空）
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 表决结束时间（必填）
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 表决时手写签字
     */
    public Boolean getHandSigned() {
        return this.handSigned;
    }

    /**
     * 禁止弃权
     */
    public Boolean getNoAbstain() {
        return this.noAbstain;
    }

    /**
     * 填写反对意见
     */
    public Boolean getNeedVoteNote() {
        return this.needVoteNote;
    }

    /**
     * 发起后是否通知参会代表（null 视为通知，兼容老前端）
     */
    public Boolean getNotifyAttendees() {
        return this.notifyAttendees;
    }

    /**
     * 活动 id
     */
    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 表决分组 id（必须未按组织架构限定）
     */
    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    /**
     * 任务名称（为空时取分组名）
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 表决开始时间（可空）
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 表决结束时间（必填）
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 表决时手写签字
     */
    public void setHandSigned(final Boolean handSigned) {
        this.handSigned = handSigned;
    }

    /**
     * 禁止弃权
     */
    public void setNoAbstain(final Boolean noAbstain) {
        this.noAbstain = noAbstain;
    }

    /**
     * 填写反对意见
     */
    public void setNeedVoteNote(final Boolean needVoteNote) {
        this.needVoteNote = needVoteNote;
    }

    /**
     * 发起后是否通知参会代表（null 视为通知，兼容老前端）
     */
    public void setNotifyAttendees(final Boolean notifyAttendees) {
        this.notifyAttendees = notifyAttendees;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityVoteLaunchDto)) return false;
        final ActivityVoteLaunchDto other = (ActivityVoteLaunchDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$handSigned = this.getHandSigned();
        final Object other$handSigned = other.getHandSigned();
        if (this$handSigned == null ? other$handSigned != null : !this$handSigned.equals(other$handSigned)) return false;
        final Object this$noAbstain = this.getNoAbstain();
        final Object other$noAbstain = other.getNoAbstain();
        if (this$noAbstain == null ? other$noAbstain != null : !this$noAbstain.equals(other$noAbstain)) return false;
        final Object this$needVoteNote = this.getNeedVoteNote();
        final Object other$needVoteNote = other.getNeedVoteNote();
        if (this$needVoteNote == null ? other$needVoteNote != null : !this$needVoteNote.equals(other$needVoteNote)) return false;
        final Object this$notifyAttendees = this.getNotifyAttendees();
        final Object other$notifyAttendees = other.getNotifyAttendees();
        if (this$notifyAttendees == null ? other$notifyAttendees != null : !this$notifyAttendees.equals(other$notifyAttendees)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityVoteLaunchDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $handSigned = this.getHandSigned();
        result = result * PRIME + ($handSigned == null ? 43 : $handSigned.hashCode());
        final Object $noAbstain = this.getNoAbstain();
        result = result * PRIME + ($noAbstain == null ? 43 : $noAbstain.hashCode());
        final Object $needVoteNote = this.getNeedVoteNote();
        result = result * PRIME + ($needVoteNote == null ? 43 : $needVoteNote.hashCode());
        final Object $notifyAttendees = this.getNotifyAttendees();
        result = result * PRIME + ($notifyAttendees == null ? 43 : $notifyAttendees.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityVoteLaunchDto(activityId=" + this.getActivityId() + ", groupId=" + this.getGroupId() + ", title=" + this.getTitle() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", handSigned=" + this.getHandSigned() + ", noAbstain=" + this.getNoAbstain() + ", needVoteNote=" + this.getNeedVoteNote() + ", notifyAttendees=" + this.getNotifyAttendees() + ")";
    }
}
