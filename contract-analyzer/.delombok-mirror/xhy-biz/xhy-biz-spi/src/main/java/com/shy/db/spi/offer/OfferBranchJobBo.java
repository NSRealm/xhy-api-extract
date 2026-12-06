package com.shy.db.spi.offer;

import java.io.Serializable;

/**
 * 一条在任任职的「分会 + 职务」组合。
 * <p>
 * 流程待办查询用：判断某条待办（operate_user = 分会 id、节点 operate_user_id = 职务 id）
 * 是否落在当前用户名下。
 */
public class OfferBranchJobBo implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 分会 id（xhy_member_offer.branch_id）
     */
    private Long branchId;
    /**
     * 职务 id（xhy_member_offer.job_id）
     */
    private Long jobId;

    public OfferBranchJobBo() {
    }

    /**
     * 分会 id（xhy_member_offer.branch_id）
     */
    public Long getBranchId() {
        return this.branchId;
    }

    /**
     * 职务 id（xhy_member_offer.job_id）
     */
    public Long getJobId() {
        return this.jobId;
    }

    /**
     * 分会 id（xhy_member_offer.branch_id）
     */
    public void setBranchId(final Long branchId) {
        this.branchId = branchId;
    }

    /**
     * 职务 id（xhy_member_offer.job_id）
     */
    public void setJobId(final Long jobId) {
        this.jobId = jobId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OfferBranchJobBo)) return false;
        final OfferBranchJobBo other = (OfferBranchJobBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OfferBranchJobBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OfferBranchJobBo(branchId=" + this.getBranchId() + ", jobId=" + this.getJobId() + ")";
    }
}
