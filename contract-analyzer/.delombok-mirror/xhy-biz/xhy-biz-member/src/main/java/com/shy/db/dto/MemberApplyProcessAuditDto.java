package com.shy.db.dto;

import javax.validation.constraints.NotNull;

/**
 * @author lxl
 * @Description 入会审核dto
 * @createTime 2023年05月11日 10:36:00
 */
public class MemberApplyProcessAuditDto {
    @NotNull
    private Long applyId;
    private Integer jobId;
    private Integer branchId;
    private Integer shId;
    @NotNull
    private Integer auditStatus;
    private String auditRemark;
    private Long userId;

    public Integer getBranchId() {
        return branchId == null ? 0 : branchId;
    }

    public MemberApplyProcessAuditDto() {
    }

    public Long getApplyId() {
        return this.applyId;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public String getAuditRemark() {
        return this.auditRemark;
    }

    public Long getUserId() {
        return this.userId;
    }

    public void setApplyId(final Long applyId) {
        this.applyId = applyId;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setAuditRemark(final String auditRemark) {
        this.auditRemark = auditRemark;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberApplyProcessAuditDto)) return false;
        final MemberApplyProcessAuditDto other = (MemberApplyProcessAuditDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$applyId = this.getApplyId();
        final Object other$applyId = other.getApplyId();
        if (this$applyId == null ? other$applyId != null : !this$applyId.equals(other$applyId)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$auditRemark = this.getAuditRemark();
        final Object other$auditRemark = other.getAuditRemark();
        if (this$auditRemark == null ? other$auditRemark != null : !this$auditRemark.equals(other$auditRemark)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberApplyProcessAuditDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $applyId = this.getApplyId();
        result = result * PRIME + ($applyId == null ? 43 : $applyId.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $auditRemark = this.getAuditRemark();
        result = result * PRIME + ($auditRemark == null ? 43 : $auditRemark.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberApplyProcessAuditDto(applyId=" + this.getApplyId() + ", jobId=" + this.getJobId() + ", branchId=" + this.getBranchId() + ", shId=" + this.getShId() + ", auditStatus=" + this.getAuditStatus() + ", auditRemark=" + this.getAuditRemark() + ", userId=" + this.getUserId() + ")";
    }
}
