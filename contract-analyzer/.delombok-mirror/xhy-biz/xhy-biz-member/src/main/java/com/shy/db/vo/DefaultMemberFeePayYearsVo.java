package com.shy.db.vo;

import java.util.Date;

/**
 * 会费缴纳默认年数及任职机构当前届截止时间。
 */
public class DefaultMemberFeePayYearsVo {
    /**
     * 默认缴费年数（1–50）
     */
    private Integer payYears;
    /**
     * 在任任职所属分支机构当前届截止时间（取最大值）
     */
    private Date sessionEndTime;

    public DefaultMemberFeePayYearsVo() {
    }

    /**
     * 默认缴费年数（1–50）
     */
    public Integer getPayYears() {
        return this.payYears;
    }

    /**
     * 在任任职所属分支机构当前届截止时间（取最大值）
     */
    public Date getSessionEndTime() {
        return this.sessionEndTime;
    }

    /**
     * 默认缴费年数（1–50）
     */
    public void setPayYears(final Integer payYears) {
        this.payYears = payYears;
    }

    /**
     * 在任任职所属分支机构当前届截止时间（取最大值）
     */
    public void setSessionEndTime(final Date sessionEndTime) {
        this.sessionEndTime = sessionEndTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DefaultMemberFeePayYearsVo)) return false;
        final DefaultMemberFeePayYearsVo other = (DefaultMemberFeePayYearsVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$payYears = this.getPayYears();
        final Object other$payYears = other.getPayYears();
        if (this$payYears == null ? other$payYears != null : !this$payYears.equals(other$payYears)) return false;
        final Object this$sessionEndTime = this.getSessionEndTime();
        final Object other$sessionEndTime = other.getSessionEndTime();
        if (this$sessionEndTime == null ? other$sessionEndTime != null : !this$sessionEndTime.equals(other$sessionEndTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DefaultMemberFeePayYearsVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $payYears = this.getPayYears();
        result = result * PRIME + ($payYears == null ? 43 : $payYears.hashCode());
        final Object $sessionEndTime = this.getSessionEndTime();
        result = result * PRIME + ($sessionEndTime == null ? 43 : $sessionEndTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DefaultMemberFeePayYearsVo(payYears=" + this.getPayYears() + ", sessionEndTime=" + this.getSessionEndTime() + ")";
    }
}
