package com.shy.db.vo;

import java.math.BigDecimal;
import java.util.Date;

public class WxPlatformPayFlowVo {
    private Long payLogId;
    private Integer shId;
    private Integer notifyId;
    private String outTradeNo;
    private String transactionId;
    private BigDecimal amount;
    /**
     * 1 收款，2 退款。
     */
    private Integer flowType;
    private Date createTime;
    private Integer orderType;
    private Integer payType;

    public WxPlatformPayFlowVo() {
    }

    public Long getPayLogId() {
        return this.payLogId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getNotifyId() {
        return this.notifyId;
    }

    public String getOutTradeNo() {
        return this.outTradeNo;
    }

    public String getTransactionId() {
        return this.transactionId;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    /**
     * 1 收款，2 退款。
     */
    public Integer getFlowType() {
        return this.flowType;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Integer getOrderType() {
        return this.orderType;
    }

    public Integer getPayType() {
        return this.payType;
    }

    public void setPayLogId(final Long payLogId) {
        this.payLogId = payLogId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setNotifyId(final Integer notifyId) {
        this.notifyId = notifyId;
    }

    public void setOutTradeNo(final String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    public void setTransactionId(final String transactionId) {
        this.transactionId = transactionId;
    }

    public void setAmount(final BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * 1 收款，2 退款。
     */
    public void setFlowType(final Integer flowType) {
        this.flowType = flowType;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setOrderType(final Integer orderType) {
        this.orderType = orderType;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof WxPlatformPayFlowVo)) return false;
        final WxPlatformPayFlowVo other = (WxPlatformPayFlowVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$payLogId = this.getPayLogId();
        final Object other$payLogId = other.getPayLogId();
        if (this$payLogId == null ? other$payLogId != null : !this$payLogId.equals(other$payLogId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$notifyId = this.getNotifyId();
        final Object other$notifyId = other.getNotifyId();
        if (this$notifyId == null ? other$notifyId != null : !this$notifyId.equals(other$notifyId)) return false;
        final Object this$flowType = this.getFlowType();
        final Object other$flowType = other.getFlowType();
        if (this$flowType == null ? other$flowType != null : !this$flowType.equals(other$flowType)) return false;
        final Object this$orderType = this.getOrderType();
        final Object other$orderType = other.getOrderType();
        if (this$orderType == null ? other$orderType != null : !this$orderType.equals(other$orderType)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$outTradeNo = this.getOutTradeNo();
        final Object other$outTradeNo = other.getOutTradeNo();
        if (this$outTradeNo == null ? other$outTradeNo != null : !this$outTradeNo.equals(other$outTradeNo)) return false;
        final Object this$transactionId = this.getTransactionId();
        final Object other$transactionId = other.getTransactionId();
        if (this$transactionId == null ? other$transactionId != null : !this$transactionId.equals(other$transactionId)) return false;
        final Object this$amount = this.getAmount();
        final Object other$amount = other.getAmount();
        if (this$amount == null ? other$amount != null : !this$amount.equals(other$amount)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof WxPlatformPayFlowVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $payLogId = this.getPayLogId();
        result = result * PRIME + ($payLogId == null ? 43 : $payLogId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $notifyId = this.getNotifyId();
        result = result * PRIME + ($notifyId == null ? 43 : $notifyId.hashCode());
        final Object $flowType = this.getFlowType();
        result = result * PRIME + ($flowType == null ? 43 : $flowType.hashCode());
        final Object $orderType = this.getOrderType();
        result = result * PRIME + ($orderType == null ? 43 : $orderType.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $outTradeNo = this.getOutTradeNo();
        result = result * PRIME + ($outTradeNo == null ? 43 : $outTradeNo.hashCode());
        final Object $transactionId = this.getTransactionId();
        result = result * PRIME + ($transactionId == null ? 43 : $transactionId.hashCode());
        final Object $amount = this.getAmount();
        result = result * PRIME + ($amount == null ? 43 : $amount.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "WxPlatformPayFlowVo(payLogId=" + this.getPayLogId() + ", shId=" + this.getShId() + ", notifyId=" + this.getNotifyId() + ", outTradeNo=" + this.getOutTradeNo() + ", transactionId=" + this.getTransactionId() + ", amount=" + this.getAmount() + ", flowType=" + this.getFlowType() + ", createTime=" + this.getCreateTime() + ", orderType=" + this.getOrderType() + ", payType=" + this.getPayType() + ")";
    }
}
