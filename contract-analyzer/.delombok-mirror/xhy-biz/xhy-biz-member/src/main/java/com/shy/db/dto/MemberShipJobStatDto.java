package com.shy.db.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 会费缴纳会员等级统计dto
 * @author ：ZhaoYuhao
 * @date   ：2025/9/10 16:19
 */
public class MemberShipJobStatDto implements Serializable {
    /**
     * 会员等级id
     */
    private Integer jobId;
    /**
     * 会员等级名称
     */
    private String jobName;
    /**
     * 统计人数
     */
    private Integer totalMemberCount;
    private Integer noPayedMemberCount;
    private Integer hasPayedMemberCount;
    /**
     * 统计金额
     */
    private BigDecimal totalFee;
    private BigDecimal hasPayedFee;
    private BigDecimal noPayedFee;

    public MemberShipJobStatDto() {
    }

    /**
     * 会员等级id
     */
    public Integer getJobId() {
        return this.jobId;
    }

    /**
     * 会员等级名称
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 统计人数
     */
    public Integer getTotalMemberCount() {
        return this.totalMemberCount;
    }

    public Integer getNoPayedMemberCount() {
        return this.noPayedMemberCount;
    }

    public Integer getHasPayedMemberCount() {
        return this.hasPayedMemberCount;
    }

    /**
     * 统计金额
     */
    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public BigDecimal getHasPayedFee() {
        return this.hasPayedFee;
    }

    public BigDecimal getNoPayedFee() {
        return this.noPayedFee;
    }

    /**
     * 会员等级id
     */
    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    /**
     * 会员等级名称
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 统计人数
     */
    public void setTotalMemberCount(final Integer totalMemberCount) {
        this.totalMemberCount = totalMemberCount;
    }

    public void setNoPayedMemberCount(final Integer noPayedMemberCount) {
        this.noPayedMemberCount = noPayedMemberCount;
    }

    public void setHasPayedMemberCount(final Integer hasPayedMemberCount) {
        this.hasPayedMemberCount = hasPayedMemberCount;
    }

    /**
     * 统计金额
     */
    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setHasPayedFee(final BigDecimal hasPayedFee) {
        this.hasPayedFee = hasPayedFee;
    }

    public void setNoPayedFee(final BigDecimal noPayedFee) {
        this.noPayedFee = noPayedFee;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberShipJobStatDto)) return false;
        final MemberShipJobStatDto other = (MemberShipJobStatDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$totalMemberCount = this.getTotalMemberCount();
        final Object other$totalMemberCount = other.getTotalMemberCount();
        if (this$totalMemberCount == null ? other$totalMemberCount != null : !this$totalMemberCount.equals(other$totalMemberCount)) return false;
        final Object this$noPayedMemberCount = this.getNoPayedMemberCount();
        final Object other$noPayedMemberCount = other.getNoPayedMemberCount();
        if (this$noPayedMemberCount == null ? other$noPayedMemberCount != null : !this$noPayedMemberCount.equals(other$noPayedMemberCount)) return false;
        final Object this$hasPayedMemberCount = this.getHasPayedMemberCount();
        final Object other$hasPayedMemberCount = other.getHasPayedMemberCount();
        if (this$hasPayedMemberCount == null ? other$hasPayedMemberCount != null : !this$hasPayedMemberCount.equals(other$hasPayedMemberCount)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$hasPayedFee = this.getHasPayedFee();
        final Object other$hasPayedFee = other.getHasPayedFee();
        if (this$hasPayedFee == null ? other$hasPayedFee != null : !this$hasPayedFee.equals(other$hasPayedFee)) return false;
        final Object this$noPayedFee = this.getNoPayedFee();
        final Object other$noPayedFee = other.getNoPayedFee();
        if (this$noPayedFee == null ? other$noPayedFee != null : !this$noPayedFee.equals(other$noPayedFee)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberShipJobStatDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $totalMemberCount = this.getTotalMemberCount();
        result = result * PRIME + ($totalMemberCount == null ? 43 : $totalMemberCount.hashCode());
        final Object $noPayedMemberCount = this.getNoPayedMemberCount();
        result = result * PRIME + ($noPayedMemberCount == null ? 43 : $noPayedMemberCount.hashCode());
        final Object $hasPayedMemberCount = this.getHasPayedMemberCount();
        result = result * PRIME + ($hasPayedMemberCount == null ? 43 : $hasPayedMemberCount.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $hasPayedFee = this.getHasPayedFee();
        result = result * PRIME + ($hasPayedFee == null ? 43 : $hasPayedFee.hashCode());
        final Object $noPayedFee = this.getNoPayedFee();
        result = result * PRIME + ($noPayedFee == null ? 43 : $noPayedFee.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberShipJobStatDto(jobId=" + this.getJobId() + ", jobName=" + this.getJobName() + ", totalMemberCount=" + this.getTotalMemberCount() + ", noPayedMemberCount=" + this.getNoPayedMemberCount() + ", hasPayedMemberCount=" + this.getHasPayedMemberCount() + ", totalFee=" + this.getTotalFee() + ", hasPayedFee=" + this.getHasPayedFee() + ", noPayedFee=" + this.getNoPayedFee() + ")";
    }
}
