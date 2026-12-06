package com.shy.db.vo;

import java.math.BigDecimal;
import java.util.List;

public class JobMemberList {
    private Integer id;
    private Integer shId;
    private Integer feeType;
    private Integer payYear;
    private String jobName;
    private Integer sortOrder;
    private BigDecimal membershipFees;
    private BigDecimal customFee;
    private List<MemberSubjectInfo> subjectInfos;

    public JobMemberList() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getFeeType() {
        return this.feeType;
    }

    public Integer getPayYear() {
        return this.payYear;
    }

    public String getJobName() {
        return this.jobName;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public BigDecimal getMembershipFees() {
        return this.membershipFees;
    }

    public BigDecimal getCustomFee() {
        return this.customFee;
    }

    public List<MemberSubjectInfo> getSubjectInfos() {
        return this.subjectInfos;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setFeeType(final Integer feeType) {
        this.feeType = feeType;
    }

    public void setPayYear(final Integer payYear) {
        this.payYear = payYear;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setMembershipFees(final BigDecimal membershipFees) {
        this.membershipFees = membershipFees;
    }

    public void setCustomFee(final BigDecimal customFee) {
        this.customFee = customFee;
    }

    public void setSubjectInfos(final List<MemberSubjectInfo> subjectInfos) {
        this.subjectInfos = subjectInfos;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof JobMemberList)) return false;
        final JobMemberList other = (JobMemberList) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$feeType = this.getFeeType();
        final Object other$feeType = other.getFeeType();
        if (this$feeType == null ? other$feeType != null : !this$feeType.equals(other$feeType)) return false;
        final Object this$payYear = this.getPayYear();
        final Object other$payYear = other.getPayYear();
        if (this$payYear == null ? other$payYear != null : !this$payYear.equals(other$payYear)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$membershipFees = this.getMembershipFees();
        final Object other$membershipFees = other.getMembershipFees();
        if (this$membershipFees == null ? other$membershipFees != null : !this$membershipFees.equals(other$membershipFees)) return false;
        final Object this$customFee = this.getCustomFee();
        final Object other$customFee = other.getCustomFee();
        if (this$customFee == null ? other$customFee != null : !this$customFee.equals(other$customFee)) return false;
        final Object this$subjectInfos = this.getSubjectInfos();
        final Object other$subjectInfos = other.getSubjectInfos();
        if (this$subjectInfos == null ? other$subjectInfos != null : !this$subjectInfos.equals(other$subjectInfos)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof JobMemberList;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $feeType = this.getFeeType();
        result = result * PRIME + ($feeType == null ? 43 : $feeType.hashCode());
        final Object $payYear = this.getPayYear();
        result = result * PRIME + ($payYear == null ? 43 : $payYear.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $membershipFees = this.getMembershipFees();
        result = result * PRIME + ($membershipFees == null ? 43 : $membershipFees.hashCode());
        final Object $customFee = this.getCustomFee();
        result = result * PRIME + ($customFee == null ? 43 : $customFee.hashCode());
        final Object $subjectInfos = this.getSubjectInfos();
        result = result * PRIME + ($subjectInfos == null ? 43 : $subjectInfos.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "JobMemberList(id=" + this.getId() + ", shId=" + this.getShId() + ", feeType=" + this.getFeeType() + ", payYear=" + this.getPayYear() + ", jobName=" + this.getJobName() + ", sortOrder=" + this.getSortOrder() + ", membershipFees=" + this.getMembershipFees() + ", customFee=" + this.getCustomFee() + ", subjectInfos=" + this.getSubjectInfos() + ")";
    }
}
