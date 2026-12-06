package com.shy.db.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 缴费记录dto
 * @author ：ZhaoYuhao
 * @date   ：2025/8/25 17:11
 */
public class MemberShipRecordDto implements Serializable {
    @Schema(description = "职务id")
    private Integer jobId;
    @Schema(description = "职务名称")
    private String jobName;
    @Schema(description = "订单id")
    private Integer payId;
    @Schema(description = "付款金额")
    private BigDecimal payment;
    @Schema(description = "是否有效")
    private Boolean effective;

    public MemberShipRecordDto() {
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public String getJobName() {
        return this.jobName;
    }

    public Integer getPayId() {
        return this.payId;
    }

    public BigDecimal getPayment() {
        return this.payment;
    }

    public Boolean getEffective() {
        return this.effective;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setPayId(final Integer payId) {
        this.payId = payId;
    }

    public void setPayment(final BigDecimal payment) {
        this.payment = payment;
    }

    public void setEffective(final Boolean effective) {
        this.effective = effective;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberShipRecordDto)) return false;
        final MemberShipRecordDto other = (MemberShipRecordDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$payId = this.getPayId();
        final Object other$payId = other.getPayId();
        if (this$payId == null ? other$payId != null : !this$payId.equals(other$payId)) return false;
        final Object this$effective = this.getEffective();
        final Object other$effective = other.getEffective();
        if (this$effective == null ? other$effective != null : !this$effective.equals(other$effective)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$payment = this.getPayment();
        final Object other$payment = other.getPayment();
        if (this$payment == null ? other$payment != null : !this$payment.equals(other$payment)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberShipRecordDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $payId = this.getPayId();
        result = result * PRIME + ($payId == null ? 43 : $payId.hashCode());
        final Object $effective = this.getEffective();
        result = result * PRIME + ($effective == null ? 43 : $effective.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $payment = this.getPayment();
        result = result * PRIME + ($payment == null ? 43 : $payment.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberShipRecordDto(jobId=" + this.getJobId() + ", jobName=" + this.getJobName() + ", payId=" + this.getPayId() + ", payment=" + this.getPayment() + ", effective=" + this.getEffective() + ")";
    }
}
