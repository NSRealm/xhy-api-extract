package com.shy.db.pay.util.huaXiaBank;

/**
 * @author lxl
 * @Description
 * @createTime 2023年11月03日 09:25:00
 */
public class HuaXiaWxPayRequest extends HuaXiaApiRequest {
    private String merchantNo;
    private String orderNo;
    private Double amount;
    private String subject;
    private String notifyUrl;
    private String subOpenId;
    private String subAppid;

    public HuaXiaWxPayRequest() {
    }

    public String getMerchantNo() {
        return this.merchantNo;
    }

    public String getOrderNo() {
        return this.orderNo;
    }

    public Double getAmount() {
        return this.amount;
    }

    public String getSubject() {
        return this.subject;
    }

    public String getNotifyUrl() {
        return this.notifyUrl;
    }

    public String getSubOpenId() {
        return this.subOpenId;
    }

    public String getSubAppid() {
        return this.subAppid;
    }

    public void setMerchantNo(final String merchantNo) {
        this.merchantNo = merchantNo;
    }

    public void setOrderNo(final String orderNo) {
        this.orderNo = orderNo;
    }

    public void setAmount(final Double amount) {
        this.amount = amount;
    }

    public void setSubject(final String subject) {
        this.subject = subject;
    }

    public void setNotifyUrl(final String notifyUrl) {
        this.notifyUrl = notifyUrl;
    }

    public void setSubOpenId(final String subOpenId) {
        this.subOpenId = subOpenId;
    }

    public void setSubAppid(final String subAppid) {
        this.subAppid = subAppid;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof HuaXiaWxPayRequest)) return false;
        final HuaXiaWxPayRequest other = (HuaXiaWxPayRequest) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$amount = this.getAmount();
        final Object other$amount = other.getAmount();
        if (this$amount == null ? other$amount != null : !this$amount.equals(other$amount)) return false;
        final Object this$merchantNo = this.getMerchantNo();
        final Object other$merchantNo = other.getMerchantNo();
        if (this$merchantNo == null ? other$merchantNo != null : !this$merchantNo.equals(other$merchantNo)) return false;
        final Object this$orderNo = this.getOrderNo();
        final Object other$orderNo = other.getOrderNo();
        if (this$orderNo == null ? other$orderNo != null : !this$orderNo.equals(other$orderNo)) return false;
        final Object this$subject = this.getSubject();
        final Object other$subject = other.getSubject();
        if (this$subject == null ? other$subject != null : !this$subject.equals(other$subject)) return false;
        final Object this$notifyUrl = this.getNotifyUrl();
        final Object other$notifyUrl = other.getNotifyUrl();
        if (this$notifyUrl == null ? other$notifyUrl != null : !this$notifyUrl.equals(other$notifyUrl)) return false;
        final Object this$subOpenId = this.getSubOpenId();
        final Object other$subOpenId = other.getSubOpenId();
        if (this$subOpenId == null ? other$subOpenId != null : !this$subOpenId.equals(other$subOpenId)) return false;
        final Object this$subAppid = this.getSubAppid();
        final Object other$subAppid = other.getSubAppid();
        if (this$subAppid == null ? other$subAppid != null : !this$subAppid.equals(other$subAppid)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof HuaXiaWxPayRequest;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $amount = this.getAmount();
        result = result * PRIME + ($amount == null ? 43 : $amount.hashCode());
        final Object $merchantNo = this.getMerchantNo();
        result = result * PRIME + ($merchantNo == null ? 43 : $merchantNo.hashCode());
        final Object $orderNo = this.getOrderNo();
        result = result * PRIME + ($orderNo == null ? 43 : $orderNo.hashCode());
        final Object $subject = this.getSubject();
        result = result * PRIME + ($subject == null ? 43 : $subject.hashCode());
        final Object $notifyUrl = this.getNotifyUrl();
        result = result * PRIME + ($notifyUrl == null ? 43 : $notifyUrl.hashCode());
        final Object $subOpenId = this.getSubOpenId();
        result = result * PRIME + ($subOpenId == null ? 43 : $subOpenId.hashCode());
        final Object $subAppid = this.getSubAppid();
        result = result * PRIME + ($subAppid == null ? 43 : $subAppid.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "HuaXiaWxPayRequest(merchantNo=" + this.getMerchantNo() + ", orderNo=" + this.getOrderNo() + ", amount=" + this.getAmount() + ", subject=" + this.getSubject() + ", notifyUrl=" + this.getNotifyUrl() + ", subOpenId=" + this.getSubOpenId() + ", subAppid=" + this.getSubAppid() + ")";
    }
}
