package com.shy.db.vo;

import java.util.Date;

/**
 * @author lxl
 * @Description
 * @createTime 2023年12月13日 10:33:00
 */
public class BizCardExchangeInfo {
    private String applyUsername;
    private String targetUsername;
    private Long applyUserId;
    private Long targetUserId;
    private Integer auditStatus;
    private Date applyTime;

    public BizCardExchangeInfo() {
    }

    public String getApplyUsername() {
        return this.applyUsername;
    }

    public String getTargetUsername() {
        return this.targetUsername;
    }

    public Long getApplyUserId() {
        return this.applyUserId;
    }

    public Long getTargetUserId() {
        return this.targetUserId;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public Date getApplyTime() {
        return this.applyTime;
    }

    public void setApplyUsername(final String applyUsername) {
        this.applyUsername = applyUsername;
    }

    public void setTargetUsername(final String targetUsername) {
        this.targetUsername = targetUsername;
    }

    public void setApplyUserId(final Long applyUserId) {
        this.applyUserId = applyUserId;
    }

    public void setTargetUserId(final Long targetUserId) {
        this.targetUserId = targetUserId;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setApplyTime(final Date applyTime) {
        this.applyTime = applyTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BizCardExchangeInfo)) return false;
        final BizCardExchangeInfo other = (BizCardExchangeInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$applyUserId = this.getApplyUserId();
        final Object other$applyUserId = other.getApplyUserId();
        if (this$applyUserId == null ? other$applyUserId != null : !this$applyUserId.equals(other$applyUserId)) return false;
        final Object this$targetUserId = this.getTargetUserId();
        final Object other$targetUserId = other.getTargetUserId();
        if (this$targetUserId == null ? other$targetUserId != null : !this$targetUserId.equals(other$targetUserId)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$applyUsername = this.getApplyUsername();
        final Object other$applyUsername = other.getApplyUsername();
        if (this$applyUsername == null ? other$applyUsername != null : !this$applyUsername.equals(other$applyUsername)) return false;
        final Object this$targetUsername = this.getTargetUsername();
        final Object other$targetUsername = other.getTargetUsername();
        if (this$targetUsername == null ? other$targetUsername != null : !this$targetUsername.equals(other$targetUsername)) return false;
        final Object this$applyTime = this.getApplyTime();
        final Object other$applyTime = other.getApplyTime();
        if (this$applyTime == null ? other$applyTime != null : !this$applyTime.equals(other$applyTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BizCardExchangeInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $applyUserId = this.getApplyUserId();
        result = result * PRIME + ($applyUserId == null ? 43 : $applyUserId.hashCode());
        final Object $targetUserId = this.getTargetUserId();
        result = result * PRIME + ($targetUserId == null ? 43 : $targetUserId.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $applyUsername = this.getApplyUsername();
        result = result * PRIME + ($applyUsername == null ? 43 : $applyUsername.hashCode());
        final Object $targetUsername = this.getTargetUsername();
        result = result * PRIME + ($targetUsername == null ? 43 : $targetUsername.hashCode());
        final Object $applyTime = this.getApplyTime();
        result = result * PRIME + ($applyTime == null ? 43 : $applyTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BizCardExchangeInfo(applyUsername=" + this.getApplyUsername() + ", targetUsername=" + this.getTargetUsername() + ", applyUserId=" + this.getApplyUserId() + ", targetUserId=" + this.getTargetUserId() + ", auditStatus=" + this.getAuditStatus() + ", applyTime=" + this.getApplyTime() + ")";
    }
}
