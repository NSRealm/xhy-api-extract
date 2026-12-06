package com.shy.db.dto;

import java.math.BigDecimal;
import java.util.Date;

public class MemberFeePaymentPlan {
    private String optionKey;
    private String termType;
    private Integer payYear;
    private BigDecimal amount;
    private Boolean defaultOption;
    private Date startTime;
    private Date endTime;

    public MemberFeePaymentPlan() {
    }

    public String getOptionKey() {
        return this.optionKey;
    }

    public String getTermType() {
        return this.termType;
    }

    public Integer getPayYear() {
        return this.payYear;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public Boolean getDefaultOption() {
        return this.defaultOption;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public void setOptionKey(final String optionKey) {
        this.optionKey = optionKey;
    }

    public void setTermType(final String termType) {
        this.termType = termType;
    }

    public void setPayYear(final Integer payYear) {
        this.payYear = payYear;
    }

    public void setAmount(final BigDecimal amount) {
        this.amount = amount;
    }

    public void setDefaultOption(final Boolean defaultOption) {
        this.defaultOption = defaultOption;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberFeePaymentPlan)) return false;
        final MemberFeePaymentPlan other = (MemberFeePaymentPlan) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$payYear = this.getPayYear();
        final Object other$payYear = other.getPayYear();
        if (this$payYear == null ? other$payYear != null : !this$payYear.equals(other$payYear)) return false;
        final Object this$defaultOption = this.getDefaultOption();
        final Object other$defaultOption = other.getDefaultOption();
        if (this$defaultOption == null ? other$defaultOption != null : !this$defaultOption.equals(other$defaultOption)) return false;
        final Object this$optionKey = this.getOptionKey();
        final Object other$optionKey = other.getOptionKey();
        if (this$optionKey == null ? other$optionKey != null : !this$optionKey.equals(other$optionKey)) return false;
        final Object this$termType = this.getTermType();
        final Object other$termType = other.getTermType();
        if (this$termType == null ? other$termType != null : !this$termType.equals(other$termType)) return false;
        final Object this$amount = this.getAmount();
        final Object other$amount = other.getAmount();
        if (this$amount == null ? other$amount != null : !this$amount.equals(other$amount)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberFeePaymentPlan;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $payYear = this.getPayYear();
        result = result * PRIME + ($payYear == null ? 43 : $payYear.hashCode());
        final Object $defaultOption = this.getDefaultOption();
        result = result * PRIME + ($defaultOption == null ? 43 : $defaultOption.hashCode());
        final Object $optionKey = this.getOptionKey();
        result = result * PRIME + ($optionKey == null ? 43 : $optionKey.hashCode());
        final Object $termType = this.getTermType();
        result = result * PRIME + ($termType == null ? 43 : $termType.hashCode());
        final Object $amount = this.getAmount();
        result = result * PRIME + ($amount == null ? 43 : $amount.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberFeePaymentPlan(optionKey=" + this.getOptionKey() + ", termType=" + this.getTermType() + ", payYear=" + this.getPayYear() + ", amount=" + this.getAmount() + ", defaultOption=" + this.getDefaultOption() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ")";
    }
}
