package com.shy.open.thirdPlatform.dto.activity;

import java.util.Date;

/**
 * @Description 活动基本信息
 */
public class ActivityBaseInfo {
    /**
     * 活动id
     */
    private Integer activityId;
    /**
     * 活动标题
     */
    private String title;
    /**
     * 活动开始时间
     */
    private Date activityStartTime;
    /**
     * 活动结束时间
     */
    private Date activityEndTime;
    /**
     * 报名开始时间
     */
    private Date registrationStartTime;
    /**
     * 报名结束时间
     */
    private Date registrationEndTime;

    public ActivityBaseInfo() {
    }

    /**
     * 活动id
     */
    public Integer getActivityId() {
        return this.activityId;
    }

    /**
     * 活动标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 活动开始时间
     */
    public Date getActivityStartTime() {
        return this.activityStartTime;
    }

    /**
     * 活动结束时间
     */
    public Date getActivityEndTime() {
        return this.activityEndTime;
    }

    /**
     * 报名开始时间
     */
    public Date getRegistrationStartTime() {
        return this.registrationStartTime;
    }

    /**
     * 报名结束时间
     */
    public Date getRegistrationEndTime() {
        return this.registrationEndTime;
    }

    /**
     * 活动id
     */
    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 活动标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 活动开始时间
     */
    public void setActivityStartTime(final Date activityStartTime) {
        this.activityStartTime = activityStartTime;
    }

    /**
     * 活动结束时间
     */
    public void setActivityEndTime(final Date activityEndTime) {
        this.activityEndTime = activityEndTime;
    }

    /**
     * 报名开始时间
     */
    public void setRegistrationStartTime(final Date registrationStartTime) {
        this.registrationStartTime = registrationStartTime;
    }

    /**
     * 报名结束时间
     */
    public void setRegistrationEndTime(final Date registrationEndTime) {
        this.registrationEndTime = registrationEndTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityBaseInfo)) return false;
        final ActivityBaseInfo other = (ActivityBaseInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$activityStartTime = this.getActivityStartTime();
        final Object other$activityStartTime = other.getActivityStartTime();
        if (this$activityStartTime == null ? other$activityStartTime != null : !this$activityStartTime.equals(other$activityStartTime)) return false;
        final Object this$activityEndTime = this.getActivityEndTime();
        final Object other$activityEndTime = other.getActivityEndTime();
        if (this$activityEndTime == null ? other$activityEndTime != null : !this$activityEndTime.equals(other$activityEndTime)) return false;
        final Object this$registrationStartTime = this.getRegistrationStartTime();
        final Object other$registrationStartTime = other.getRegistrationStartTime();
        if (this$registrationStartTime == null ? other$registrationStartTime != null : !this$registrationStartTime.equals(other$registrationStartTime)) return false;
        final Object this$registrationEndTime = this.getRegistrationEndTime();
        final Object other$registrationEndTime = other.getRegistrationEndTime();
        if (this$registrationEndTime == null ? other$registrationEndTime != null : !this$registrationEndTime.equals(other$registrationEndTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityBaseInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $activityStartTime = this.getActivityStartTime();
        result = result * PRIME + ($activityStartTime == null ? 43 : $activityStartTime.hashCode());
        final Object $activityEndTime = this.getActivityEndTime();
        result = result * PRIME + ($activityEndTime == null ? 43 : $activityEndTime.hashCode());
        final Object $registrationStartTime = this.getRegistrationStartTime();
        result = result * PRIME + ($registrationStartTime == null ? 43 : $registrationStartTime.hashCode());
        final Object $registrationEndTime = this.getRegistrationEndTime();
        result = result * PRIME + ($registrationEndTime == null ? 43 : $registrationEndTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityBaseInfo(activityId=" + this.getActivityId() + ", title=" + this.getTitle() + ", activityStartTime=" + this.getActivityStartTime() + ", activityEndTime=" + this.getActivityEndTime() + ", registrationStartTime=" + this.getRegistrationStartTime() + ", registrationEndTime=" + this.getRegistrationEndTime() + ")";
    }
}
