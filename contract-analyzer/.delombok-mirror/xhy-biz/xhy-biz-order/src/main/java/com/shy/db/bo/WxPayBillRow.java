package com.shy.db.bo;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

public class WxPayBillRow {
    public static final String FLOW_INCOME = "income";
    public static final String FLOW_REFUND = "refund";
    private String sourceKey;
    private Date tradeTime;
    private String wxTransactionId;
    private String outTradeNo;
    private String wxRefundNo;
    private String outRefundNo;
    private String tradeState;
    private String refundState;
    private BigDecimal amount;
    private String flowType;
    private Map<String, String> raw;

    public WxPayBillRow() {
    }

    public String getSourceKey() {
        return this.sourceKey;
    }

    public Date getTradeTime() {
        return this.tradeTime;
    }

    public String getWxTransactionId() {
        return this.wxTransactionId;
    }

    public String getOutTradeNo() {
        return this.outTradeNo;
    }

    public String getWxRefundNo() {
        return this.wxRefundNo;
    }

    public String getOutRefundNo() {
        return this.outRefundNo;
    }

    public String getTradeState() {
        return this.tradeState;
    }

    public String getRefundState() {
        return this.refundState;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public String getFlowType() {
        return this.flowType;
    }

    public Map<String, String> getRaw() {
        return this.raw;
    }

    public void setSourceKey(final String sourceKey) {
        this.sourceKey = sourceKey;
    }

    public void setTradeTime(final Date tradeTime) {
        this.tradeTime = tradeTime;
    }

    public void setWxTransactionId(final String wxTransactionId) {
        this.wxTransactionId = wxTransactionId;
    }

    public void setOutTradeNo(final String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    public void setWxRefundNo(final String wxRefundNo) {
        this.wxRefundNo = wxRefundNo;
    }

    public void setOutRefundNo(final String outRefundNo) {
        this.outRefundNo = outRefundNo;
    }

    public void setTradeState(final String tradeState) {
        this.tradeState = tradeState;
    }

    public void setRefundState(final String refundState) {
        this.refundState = refundState;
    }

    public void setAmount(final BigDecimal amount) {
        this.amount = amount;
    }

    public void setFlowType(final String flowType) {
        this.flowType = flowType;
    }

    public void setRaw(final Map<String, String> raw) {
        this.raw = raw;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof WxPayBillRow)) return false;
        final WxPayBillRow other = (WxPayBillRow) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$sourceKey = this.getSourceKey();
        final Object other$sourceKey = other.getSourceKey();
        if (this$sourceKey == null ? other$sourceKey != null : !this$sourceKey.equals(other$sourceKey)) return false;
        final Object this$tradeTime = this.getTradeTime();
        final Object other$tradeTime = other.getTradeTime();
        if (this$tradeTime == null ? other$tradeTime != null : !this$tradeTime.equals(other$tradeTime)) return false;
        final Object this$wxTransactionId = this.getWxTransactionId();
        final Object other$wxTransactionId = other.getWxTransactionId();
        if (this$wxTransactionId == null ? other$wxTransactionId != null : !this$wxTransactionId.equals(other$wxTransactionId)) return false;
        final Object this$outTradeNo = this.getOutTradeNo();
        final Object other$outTradeNo = other.getOutTradeNo();
        if (this$outTradeNo == null ? other$outTradeNo != null : !this$outTradeNo.equals(other$outTradeNo)) return false;
        final Object this$wxRefundNo = this.getWxRefundNo();
        final Object other$wxRefundNo = other.getWxRefundNo();
        if (this$wxRefundNo == null ? other$wxRefundNo != null : !this$wxRefundNo.equals(other$wxRefundNo)) return false;
        final Object this$outRefundNo = this.getOutRefundNo();
        final Object other$outRefundNo = other.getOutRefundNo();
        if (this$outRefundNo == null ? other$outRefundNo != null : !this$outRefundNo.equals(other$outRefundNo)) return false;
        final Object this$tradeState = this.getTradeState();
        final Object other$tradeState = other.getTradeState();
        if (this$tradeState == null ? other$tradeState != null : !this$tradeState.equals(other$tradeState)) return false;
        final Object this$refundState = this.getRefundState();
        final Object other$refundState = other.getRefundState();
        if (this$refundState == null ? other$refundState != null : !this$refundState.equals(other$refundState)) return false;
        final Object this$amount = this.getAmount();
        final Object other$amount = other.getAmount();
        if (this$amount == null ? other$amount != null : !this$amount.equals(other$amount)) return false;
        final Object this$flowType = this.getFlowType();
        final Object other$flowType = other.getFlowType();
        if (this$flowType == null ? other$flowType != null : !this$flowType.equals(other$flowType)) return false;
        final Object this$raw = this.getRaw();
        final Object other$raw = other.getRaw();
        if (this$raw == null ? other$raw != null : !this$raw.equals(other$raw)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof WxPayBillRow;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $sourceKey = this.getSourceKey();
        result = result * PRIME + ($sourceKey == null ? 43 : $sourceKey.hashCode());
        final Object $tradeTime = this.getTradeTime();
        result = result * PRIME + ($tradeTime == null ? 43 : $tradeTime.hashCode());
        final Object $wxTransactionId = this.getWxTransactionId();
        result = result * PRIME + ($wxTransactionId == null ? 43 : $wxTransactionId.hashCode());
        final Object $outTradeNo = this.getOutTradeNo();
        result = result * PRIME + ($outTradeNo == null ? 43 : $outTradeNo.hashCode());
        final Object $wxRefundNo = this.getWxRefundNo();
        result = result * PRIME + ($wxRefundNo == null ? 43 : $wxRefundNo.hashCode());
        final Object $outRefundNo = this.getOutRefundNo();
        result = result * PRIME + ($outRefundNo == null ? 43 : $outRefundNo.hashCode());
        final Object $tradeState = this.getTradeState();
        result = result * PRIME + ($tradeState == null ? 43 : $tradeState.hashCode());
        final Object $refundState = this.getRefundState();
        result = result * PRIME + ($refundState == null ? 43 : $refundState.hashCode());
        final Object $amount = this.getAmount();
        result = result * PRIME + ($amount == null ? 43 : $amount.hashCode());
        final Object $flowType = this.getFlowType();
        result = result * PRIME + ($flowType == null ? 43 : $flowType.hashCode());
        final Object $raw = this.getRaw();
        result = result * PRIME + ($raw == null ? 43 : $raw.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "WxPayBillRow(sourceKey=" + this.getSourceKey() + ", tradeTime=" + this.getTradeTime() + ", wxTransactionId=" + this.getWxTransactionId() + ", outTradeNo=" + this.getOutTradeNo() + ", wxRefundNo=" + this.getWxRefundNo() + ", outRefundNo=" + this.getOutRefundNo() + ", tradeState=" + this.getTradeState() + ", refundState=" + this.getRefundState() + ", amount=" + this.getAmount() + ", flowType=" + this.getFlowType() + ", raw=" + this.getRaw() + ")";
    }
}
