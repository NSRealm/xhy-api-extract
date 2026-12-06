package com.shy.db.dto;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 批量修改候选职务
 */
public class OfferCandidateBatchJobDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "branchId不能为空")
    private Integer branchId;
    @NotEmpty(message = "请选择候选记录")
    private List<Long> ids;
    @NotNull(message = "jobId不能为空")
    private Integer jobId;

    public OfferCandidateBatchJobDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public List<Long> getIds() {
        return this.ids;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setIds(final List<Long> ids) {
        this.ids = ids;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OfferCandidateBatchJobDto)) return false;
        final OfferCandidateBatchJobDto other = (OfferCandidateBatchJobDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$ids = this.getIds();
        final Object other$ids = other.getIds();
        if (this$ids == null ? other$ids != null : !this$ids.equals(other$ids)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OfferCandidateBatchJobDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $ids = this.getIds();
        result = result * PRIME + ($ids == null ? 43 : $ids.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OfferCandidateBatchJobDto(shId=" + this.getShId() + ", branchId=" + this.getBranchId() + ", ids=" + this.getIds() + ", jobId=" + this.getJobId() + ")";
    }
}
