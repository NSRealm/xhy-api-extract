package com.shy.db.vo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 任职缴费明细（task4160，需求附图 2）：一笔会籍缴费。
 *
 * <p>列对应：缴费日期（{@code createTime}）、实缴会费（{@code payment}）、缴费起始（{@code startTime}）、
 * 缴费至（{@code endTime}）。年度归属按 {@code startTime} 所在年，展示的缴费日期仍是实际缴费/录入日期。</p>
 *
 * @author chengzhihui
 * @date 2026/11/26
 */
public class OfferPayStatPaymentVo implements Serializable {
    /**
     * 缴费记录 id
     */
    private Integer id;
    /**
     * 缴费日期（xhy_membership_payment.create_time）
     */
    private Date createTime;
    /**
     * 实缴会费（元）
     */
    private BigDecimal payment;
    /**
     * 缴费起始
     */
    private Date startTime;
    /**
     * 缴费至
     */
    private Date endTime;
    private static final long serialVersionUID = 1L;

    public OfferPayStatPaymentVo() {
    }

    /**
     * 缴费记录 id
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 缴费日期（xhy_membership_payment.create_time）
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 实缴会费（元）
     */
    public BigDecimal getPayment() {
        return this.payment;
    }

    /**
     * 缴费起始
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 缴费至
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 缴费记录 id
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 缴费日期（xhy_membership_payment.create_time）
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 实缴会费（元）
     */
    public void setPayment(final BigDecimal payment) {
        this.payment = payment;
    }

    /**
     * 缴费起始
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 缴费至
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OfferPayStatPaymentVo)) return false;
        final OfferPayStatPaymentVo other = (OfferPayStatPaymentVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$payment = this.getPayment();
        final Object other$payment = other.getPayment();
        if (this$payment == null ? other$payment != null : !this$payment.equals(other$payment)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OfferPayStatPaymentVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $payment = this.getPayment();
        result = result * PRIME + ($payment == null ? 43 : $payment.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OfferPayStatPaymentVo(id=" + this.getId() + ", createTime=" + this.getCreateTime() + ", payment=" + this.getPayment() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ")";
    }
}
