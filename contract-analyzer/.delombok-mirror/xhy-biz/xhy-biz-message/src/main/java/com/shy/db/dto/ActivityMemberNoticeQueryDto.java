package com.shy.db.dto;

import javax.validation.constraints.NotNull;

/**
 * 活动通知-会员维度对象列表查询参数
 */
public class ActivityMemberNoticeQueryDto extends ReceiptUserListQueryDto {
    @NotNull
    private Integer activityId;
    private Boolean registered;

    public ActivityMemberNoticeQueryDto() {
    }

    public Integer getActivityId() {
        return this.activityId;
    }

    public Boolean getRegistered() {
        return this.registered;
    }

    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    public void setRegistered(final Boolean registered) {
        this.registered = registered;
    }

    @Override
    public String toString() {
        return "ActivityMemberNoticeQueryDto(activityId=" + this.getActivityId() + ", registered=" + this.getRegistered() + ")";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityMemberNoticeQueryDto)) return false;
        final ActivityMemberNoticeQueryDto other = (ActivityMemberNoticeQueryDto) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$registered = this.getRegistered();
        final Object other$registered = other.getRegistered();
        if (this$registered == null ? other$registered != null : !this$registered.equals(other$registered)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityMemberNoticeQueryDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $registered = this.getRegistered();
        result = result * PRIME + ($registered == null ? 43 : $registered.hashCode());
        return result;
    }
}
