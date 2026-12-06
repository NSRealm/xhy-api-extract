package com.shy.db.spi.activity;

import java.util.Date;

/**
 * 活动支付回调所需的轻量投影：signup 域支付回调（SignUpPayHandler）核销时需要
 * 活动的分会归属与结束时间，经 SPI 从 activity 域读取，避免 signup 反向依赖 activity 域。
 *
 * @author lxl
 */
public class ActivityPayInfo {
    /**
     * 活动所属分会 id
     */
    private Integer branchId;
    /**
     * 活动结束时间（活动结束后待支付订单不可继续支付）
     */
    private Date activityEndTime;

    public ActivityPayInfo() {
    }

    /**
     * 活动所属分会 id
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 活动结束时间（活动结束后待支付订单不可继续支付）
     */
    public Date getActivityEndTime() {
        return this.activityEndTime;
    }

    /**
     * 活动所属分会 id
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 活动结束时间（活动结束后待支付订单不可继续支付）
     */
    public void setActivityEndTime(final Date activityEndTime) {
        this.activityEndTime = activityEndTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityPayInfo)) return false;
        final ActivityPayInfo other = (ActivityPayInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$activityEndTime = this.getActivityEndTime();
        final Object other$activityEndTime = other.getActivityEndTime();
        if (this$activityEndTime == null ? other$activityEndTime != null : !this$activityEndTime.equals(other$activityEndTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityPayInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $activityEndTime = this.getActivityEndTime();
        result = result * PRIME + ($activityEndTime == null ? 43 : $activityEndTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityPayInfo(branchId=" + this.getBranchId() + ", activityEndTime=" + this.getActivityEndTime() + ")";
    }
}
