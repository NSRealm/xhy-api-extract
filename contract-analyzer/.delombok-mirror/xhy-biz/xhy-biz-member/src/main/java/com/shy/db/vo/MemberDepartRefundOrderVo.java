package com.shy.db.vo;

import java.math.BigDecimal;
import java.util.Date;

public class MemberDepartRefundOrderVo {
    private Integer payId;
    private Date payTime;
    private BigDecimal totalFee;
    private BigDecimal refundFee;
    private String payResult;
    private Integer payStatus;
    private Integer refundStatus;
    private Integer payType;
    private String jobName;
    private Date startTime;
    private Date endTime;
    private Boolean canRefund;
    private String disabledReason;

    public MemberDepartRefundOrderVo() {
    }

    public Integer getPayId() {
        return this.payId;
    }

    public Date getPayTime() {
        return this.payTime;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public BigDecimal getRefundFee() {
        return this.refundFee;
    }

    public String getPayResult() {
        return this.payResult;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public Integer getRefundStatus() {
        return this.refundStatus;
    }

    public Integer getPayType() {
        return this.payType;
    }

    public String getJobName() {
        return this.jobName;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public Boolean getCanRefund() {
        return this.canRefund;
    }

    public String getDisabledReason() {
        return this.disabledReason;
    }

    public void setPayId(final Integer payId) {
        this.payId = payId;
    }

    public void setPayTime(final Date payTime) {
        this.payTime = payTime;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setRefundFee(final BigDecimal refundFee) {
        this.refundFee = refundFee;
    }

    public void setPayResult(final String payResult) {
        this.payResult = payResult;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setRefundStatus(final Integer refundStatus) {
        this.refundStatus = refundStatus;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setCanRefund(final Boolean canRefund) {
        this.canRefund = canRefund;
    }

    public void setDisabledReason(final String disabledReason) {
        this.disabledReason = disabledReason;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberDepartRefundOrderVo)) return false;
        final MemberDepartRefundOrderVo other = (MemberDepartRefundOrderVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$payId = this.getPayId();
        final Object other$payId = other.getPayId();
        if (this$payId == null ? other$payId != null : !this$payId.equals(other$payId)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$refundStatus = this.getRefundStatus();
        final Object other$refundStatus = other.getRefundStatus();
        if (this$refundStatus == null ? other$refundStatus != null : !this$refundStatus.equals(other$refundStatus)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$canRefund = this.getCanRefund();
        final Object other$canRefund = other.getCanRefund();
        if (this$canRefund == null ? other$canRefund != null : !this$canRefund.equals(other$canRefund)) return false;
        final Object this$payTime = this.getPayTime();
        final Object other$payTime = other.getPayTime();
        if (this$payTime == null ? other$payTime != null : !this$payTime.equals(other$payTime)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$refundFee = this.getRefundFee();
        final Object other$refundFee = other.getRefundFee();
        if (this$refundFee == null ? other$refundFee != null : !this$refundFee.equals(other$refundFee)) return false;
        final Object this$payResult = this.getPayResult();
        final Object other$payResult = other.getPayResult();
        if (this$payResult == null ? other$payResult != null : !this$payResult.equals(other$payResult)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$disabledReason = this.getDisabledReason();
        final Object other$disabledReason = other.getDisabledReason();
        if (this$disabledReason == null ? other$disabledReason != null : !this$disabledReason.equals(other$disabledReason)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberDepartRefundOrderVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $payId = this.getPayId();
        result = result * PRIME + ($payId == null ? 43 : $payId.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $refundStatus = this.getRefundStatus();
        result = result * PRIME + ($refundStatus == null ? 43 : $refundStatus.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $canRefund = this.getCanRefund();
        result = result * PRIME + ($canRefund == null ? 43 : $canRefund.hashCode());
        final Object $payTime = this.getPayTime();
        result = result * PRIME + ($payTime == null ? 43 : $payTime.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $refundFee = this.getRefundFee();
        result = result * PRIME + ($refundFee == null ? 43 : $refundFee.hashCode());
        final Object $payResult = this.getPayResult();
        result = result * PRIME + ($payResult == null ? 43 : $payResult.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $disabledReason = this.getDisabledReason();
        result = result * PRIME + ($disabledReason == null ? 43 : $disabledReason.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberDepartRefundOrderVo(payId=" + this.getPayId() + ", payTime=" + this.getPayTime() + ", totalFee=" + this.getTotalFee() + ", refundFee=" + this.getRefundFee() + ", payResult=" + this.getPayResult() + ", payStatus=" + this.getPayStatus() + ", refundStatus=" + this.getRefundStatus() + ", payType=" + this.getPayType() + ", jobName=" + this.getJobName() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", canRefund=" + this.getCanRefund() + ", disabledReason=" + this.getDisabledReason() + ")";
    }
}
