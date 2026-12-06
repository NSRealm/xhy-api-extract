package com.shy.db.dto;

import com.shy.common.dto.TenantShIdBody;
import javax.validation.constraints.NotNull;

/**
 * 手工新增任职候选
 */
public class OfferCandidateAddDto implements TenantShIdBody {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "branchId不能为空")
    private Integer branchId;
    @NotNull(message = "userId不能为空")
    private Long userId;
    @NotNull(message = "jobId不能为空")
    private Integer jobId;
    private Long memberId;

    public OfferCandidateAddDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OfferCandidateAddDto)) return false;
        final OfferCandidateAddDto other = (OfferCandidateAddDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OfferCandidateAddDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OfferCandidateAddDto(shId=" + this.getShId() + ", branchId=" + this.getBranchId() + ", userId=" + this.getUserId() + ", jobId=" + this.getJobId() + ", memberId=" + this.getMemberId() + ")";
    }
}
