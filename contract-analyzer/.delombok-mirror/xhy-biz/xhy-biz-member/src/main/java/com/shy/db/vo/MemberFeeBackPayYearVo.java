package com.shy.db.vo;

import java.math.BigDecimal;

/**
 * 本届历史年份的已缴 / 处理中 / 未缴状态。
 */
public class MemberFeeBackPayYearVo {
    private Integer year;
    /**
     * 已生效缴费覆盖该年 12-31
     */
    private Boolean paid;
    /**
     * 未生效且关联订单仍在处理中（对公待审/未到账）；已缴、微信取消、对公驳回时为 false
     */
    private Boolean pending;
    /**
     * 已缴/处理中：该年缴费记录金额；多年合并覆盖单年时不填；未缴由前端用 annualFee
     */
    private BigDecimal payment;
    /**
     * 该年已缴/处理中时的缴纳职务；未缴为当前职务
     */
    private String jobName;

    public MemberFeeBackPayYearVo() {
    }

    public Integer getYear() {
        return this.year;
    }

    /**
     * 已生效缴费覆盖该年 12-31
     */
    public Boolean getPaid() {
        return this.paid;
    }

    /**
     * 未生效且关联订单仍在处理中（对公待审/未到账）；已缴、微信取消、对公驳回时为 false
     */
    public Boolean getPending() {
        return this.pending;
    }

    /**
     * 已缴/处理中：该年缴费记录金额；多年合并覆盖单年时不填；未缴由前端用 annualFee
     */
    public BigDecimal getPayment() {
        return this.payment;
    }

    /**
     * 该年已缴/处理中时的缴纳职务；未缴为当前职务
     */
    public String getJobName() {
        return this.jobName;
    }

    public void setYear(final Integer year) {
        this.year = year;
    }

    /**
     * 已生效缴费覆盖该年 12-31
     */
    public void setPaid(final Boolean paid) {
        this.paid = paid;
    }

    /**
     * 未生效且关联订单仍在处理中（对公待审/未到账）；已缴、微信取消、对公驳回时为 false
     */
    public void setPending(final Boolean pending) {
        this.pending = pending;
    }

    /**
     * 已缴/处理中：该年缴费记录金额；多年合并覆盖单年时不填；未缴由前端用 annualFee
     */
    public void setPayment(final BigDecimal payment) {
        this.payment = payment;
    }

    /**
     * 该年已缴/处理中时的缴纳职务；未缴为当前职务
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberFeeBackPayYearVo)) return false;
        final MemberFeeBackPayYearVo other = (MemberFeeBackPayYearVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$year = this.getYear();
        final Object other$year = other.getYear();
        if (this$year == null ? other$year != null : !this$year.equals(other$year)) return false;
        final Object this$paid = this.getPaid();
        final Object other$paid = other.getPaid();
        if (this$paid == null ? other$paid != null : !this$paid.equals(other$paid)) return false;
        final Object this$pending = this.getPending();
        final Object other$pending = other.getPending();
        if (this$pending == null ? other$pending != null : !this$pending.equals(other$pending)) return false;
        final Object this$payment = this.getPayment();
        final Object other$payment = other.getPayment();
        if (this$payment == null ? other$payment != null : !this$payment.equals(other$payment)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberFeeBackPayYearVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $year = this.getYear();
        result = result * PRIME + ($year == null ? 43 : $year.hashCode());
        final Object $paid = this.getPaid();
        result = result * PRIME + ($paid == null ? 43 : $paid.hashCode());
        final Object $pending = this.getPending();
        result = result * PRIME + ($pending == null ? 43 : $pending.hashCode());
        final Object $payment = this.getPayment();
        result = result * PRIME + ($payment == null ? 43 : $payment.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberFeeBackPayYearVo(year=" + this.getYear() + ", paid=" + this.getPaid() + ", pending=" + this.getPending() + ", payment=" + this.getPayment() + ", jobName=" + this.getJobName() + ")";
    }
}
