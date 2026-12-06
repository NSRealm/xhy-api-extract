package com.shy.db.dto;

public class AuditDto {
    private Long articleId;
    private Long activityId;
    private Integer auditStatus;
    private String rejectReason;
    private Long auditId;
    private Integer branchId;

    public AuditDto() {
    }

    public Long getArticleId() {
        return this.articleId;
    }

    public Long getActivityId() {
        return this.activityId;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public String getRejectReason() {
        return this.rejectReason;
    }

    public Long getAuditId() {
        return this.auditId;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public void setArticleId(final Long articleId) {
        this.articleId = articleId;
    }

    public void setActivityId(final Long activityId) {
        this.activityId = activityId;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setRejectReason(final String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public void setAuditId(final Long auditId) {
        this.auditId = auditId;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AuditDto)) return false;
        final AuditDto other = (AuditDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$articleId = this.getArticleId();
        final Object other$articleId = other.getArticleId();
        if (this$articleId == null ? other$articleId != null : !this$articleId.equals(other$articleId)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$auditId = this.getAuditId();
        final Object other$auditId = other.getAuditId();
        if (this$auditId == null ? other$auditId != null : !this$auditId.equals(other$auditId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$rejectReason = this.getRejectReason();
        final Object other$rejectReason = other.getRejectReason();
        if (this$rejectReason == null ? other$rejectReason != null : !this$rejectReason.equals(other$rejectReason)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AuditDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $articleId = this.getArticleId();
        result = result * PRIME + ($articleId == null ? 43 : $articleId.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $auditId = this.getAuditId();
        result = result * PRIME + ($auditId == null ? 43 : $auditId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $rejectReason = this.getRejectReason();
        result = result * PRIME + ($rejectReason == null ? 43 : $rejectReason.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AuditDto(articleId=" + this.getArticleId() + ", activityId=" + this.getActivityId() + ", auditStatus=" + this.getAuditStatus() + ", rejectReason=" + this.getRejectReason() + ", auditId=" + this.getAuditId() + ", branchId=" + this.getBranchId() + ")";
    }
}
