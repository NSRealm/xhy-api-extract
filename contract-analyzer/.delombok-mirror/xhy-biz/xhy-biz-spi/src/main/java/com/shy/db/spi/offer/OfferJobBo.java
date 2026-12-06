package com.shy.db.spi.offer;

import java.io.Serializable;

/**
 * 任职职务选项（给流程节点「分支机构-任职」下拉用）。
 * <p>
 * 只暴露流程域需要的三列，避免把 member 域的实体（TKJob）泄漏到通用模块。
 */
public class OfferJobBo implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 职务 id（zp_job.id），流程节点把它存进 operate_user_id
     */
    private Integer jobId;
    /**
     * 职务名称（对外展示名优先，没有则用本名）
     */
    private String jobName;
    /**
     * 所属机构类型：1 分支机构/理事会档、2 专委会、4 服务中心
     */
    private Integer branchType;

    public OfferJobBo() {
    }

    /**
     * 职务 id（zp_job.id），流程节点把它存进 operate_user_id
     */
    public Integer getJobId() {
        return this.jobId;
    }

    /**
     * 职务名称（对外展示名优先，没有则用本名）
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 所属机构类型：1 分支机构/理事会档、2 专委会、4 服务中心
     */
    public Integer getBranchType() {
        return this.branchType;
    }

    /**
     * 职务 id（zp_job.id），流程节点把它存进 operate_user_id
     */
    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    /**
     * 职务名称（对外展示名优先，没有则用本名）
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 所属机构类型：1 分支机构/理事会档、2 专委会、4 服务中心
     */
    public void setBranchType(final Integer branchType) {
        this.branchType = branchType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OfferJobBo)) return false;
        final OfferJobBo other = (OfferJobBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$branchType = this.getBranchType();
        final Object other$branchType = other.getBranchType();
        if (this$branchType == null ? other$branchType != null : !this$branchType.equals(other$branchType)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OfferJobBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $branchType = this.getBranchType();
        result = result * PRIME + ($branchType == null ? 43 : $branchType.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OfferJobBo(jobId=" + this.getJobId() + ", jobName=" + this.getJobName() + ", branchType=" + this.getBranchType() + ")";
    }
}
