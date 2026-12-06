package com.shy.db.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 缴费记录数据行（open/ai/stat/feeData 的查询出参）：一行 = 一笔**已生效**缴费记录。
 * <p>
 * 数据源 `xhy_membership_payment`（`effective=1 AND deleted=0`），只给原始数据，
 * 不计算"应缴/未缴"这类口径（由 agent 自行判断，设计说明书 §6 v2）。
 */
public class FeeRecordRowDto implements Serializable {
    private Integer id;
    private Long memberId;
    private Integer jobId;
    private BigDecimal payment;
    private Date startTime;
    private Date endTime;
    private Date effectiveTime;
    private Integer payYears;
    private String memberFeeTermType;
    private Integer supplementFee;
    private Date createTime;
    private static final long serialVersionUID = 1L;

    public FeeRecordRowDto() {
    }

    public Integer getId() {
        return this.id;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public BigDecimal getPayment() {
        return this.payment;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public Date getEffectiveTime() {
        return this.effectiveTime;
    }

    public Integer getPayYears() {
        return this.payYears;
    }

    public String getMemberFeeTermType() {
        return this.memberFeeTermType;
    }

    public Integer getSupplementFee() {
        return this.supplementFee;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setPayment(final BigDecimal payment) {
        this.payment = payment;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setEffectiveTime(final Date effectiveTime) {
        this.effectiveTime = effectiveTime;
    }

    public void setPayYears(final Integer payYears) {
        this.payYears = payYears;
    }

    public void setMemberFeeTermType(final String memberFeeTermType) {
        this.memberFeeTermType = memberFeeTermType;
    }

    public void setSupplementFee(final Integer supplementFee) {
        this.supplementFee = supplementFee;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FeeRecordRowDto)) return false;
        final FeeRecordRowDto other = (FeeRecordRowDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$payYears = this.getPayYears();
        final Object other$payYears = other.getPayYears();
        if (this$payYears == null ? other$payYears != null : !this$payYears.equals(other$payYears)) return false;
        final Object this$supplementFee = this.getSupplementFee();
        final Object other$supplementFee = other.getSupplementFee();
        if (this$supplementFee == null ? other$supplementFee != null : !this$supplementFee.equals(other$supplementFee)) return false;
        final Object this$payment = this.getPayment();
        final Object other$payment = other.getPayment();
        if (this$payment == null ? other$payment != null : !this$payment.equals(other$payment)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$effectiveTime = this.getEffectiveTime();
        final Object other$effectiveTime = other.getEffectiveTime();
        if (this$effectiveTime == null ? other$effectiveTime != null : !this$effectiveTime.equals(other$effectiveTime)) return false;
        final Object this$memberFeeTermType = this.getMemberFeeTermType();
        final Object other$memberFeeTermType = other.getMemberFeeTermType();
        if (this$memberFeeTermType == null ? other$memberFeeTermType != null : !this$memberFeeTermType.equals(other$memberFeeTermType)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FeeRecordRowDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $payYears = this.getPayYears();
        result = result * PRIME + ($payYears == null ? 43 : $payYears.hashCode());
        final Object $supplementFee = this.getSupplementFee();
        result = result * PRIME + ($supplementFee == null ? 43 : $supplementFee.hashCode());
        final Object $payment = this.getPayment();
        result = result * PRIME + ($payment == null ? 43 : $payment.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $effectiveTime = this.getEffectiveTime();
        result = result * PRIME + ($effectiveTime == null ? 43 : $effectiveTime.hashCode());
        final Object $memberFeeTermType = this.getMemberFeeTermType();
        result = result * PRIME + ($memberFeeTermType == null ? 43 : $memberFeeTermType.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FeeRecordRowDto(id=" + this.getId() + ", memberId=" + this.getMemberId() + ", jobId=" + this.getJobId() + ", payment=" + this.getPayment() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", effectiveTime=" + this.getEffectiveTime() + ", payYears=" + this.getPayYears() + ", memberFeeTermType=" + this.getMemberFeeTermType() + ", supplementFee=" + this.getSupplementFee() + ", createTime=" + this.getCreateTime() + ")";
    }
}
