package com.shy.db.pay.util.huaXiaBank;

/**
 * @author lxl
 * @Description
 * @createTime 2023年11月03日 09:25:00
 */
public class HuaXiaRefundRequest extends HuaXiaApiRequest {
    private String merchantNo;
    private String refundOrderNo;
    private String origOrderNo;
    private String amount;
    private String orgPcsDate;

    public HuaXiaRefundRequest() {
    }

    public String getMerchantNo() {
        return this.merchantNo;
    }

    public String getRefundOrderNo() {
        return this.refundOrderNo;
    }

    public String getOrigOrderNo() {
        return this.origOrderNo;
    }

    public String getAmount() {
        return this.amount;
    }

    public String getOrgPcsDate() {
        return this.orgPcsDate;
    }

    public void setMerchantNo(final String merchantNo) {
        this.merchantNo = merchantNo;
    }

    public void setRefundOrderNo(final String refundOrderNo) {
        this.refundOrderNo = refundOrderNo;
    }

    public void setOrigOrderNo(final String origOrderNo) {
        this.origOrderNo = origOrderNo;
    }

    public void setAmount(final String amount) {
        this.amount = amount;
    }

    public void setOrgPcsDate(final String orgPcsDate) {
        this.orgPcsDate = orgPcsDate;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof HuaXiaRefundRequest)) return false;
        final HuaXiaRefundRequest other = (HuaXiaRefundRequest) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$merchantNo = this.getMerchantNo();
        final Object other$merchantNo = other.getMerchantNo();
        if (this$merchantNo == null ? other$merchantNo != null : !this$merchantNo.equals(other$merchantNo)) return false;
        final Object this$refundOrderNo = this.getRefundOrderNo();
        final Object other$refundOrderNo = other.getRefundOrderNo();
        if (this$refundOrderNo == null ? other$refundOrderNo != null : !this$refundOrderNo.equals(other$refundOrderNo)) return false;
        final Object this$origOrderNo = this.getOrigOrderNo();
        final Object other$origOrderNo = other.getOrigOrderNo();
        if (this$origOrderNo == null ? other$origOrderNo != null : !this$origOrderNo.equals(other$origOrderNo)) return false;
        final Object this$amount = this.getAmount();
        final Object other$amount = other.getAmount();
        if (this$amount == null ? other$amount != null : !this$amount.equals(other$amount)) return false;
        final Object this$orgPcsDate = this.getOrgPcsDate();
        final Object other$orgPcsDate = other.getOrgPcsDate();
        if (this$orgPcsDate == null ? other$orgPcsDate != null : !this$orgPcsDate.equals(other$orgPcsDate)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof HuaXiaRefundRequest;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $merchantNo = this.getMerchantNo();
        result = result * PRIME + ($merchantNo == null ? 43 : $merchantNo.hashCode());
        final Object $refundOrderNo = this.getRefundOrderNo();
        result = result * PRIME + ($refundOrderNo == null ? 43 : $refundOrderNo.hashCode());
        final Object $origOrderNo = this.getOrigOrderNo();
        result = result * PRIME + ($origOrderNo == null ? 43 : $origOrderNo.hashCode());
        final Object $amount = this.getAmount();
        result = result * PRIME + ($amount == null ? 43 : $amount.hashCode());
        final Object $orgPcsDate = this.getOrgPcsDate();
        result = result * PRIME + ($orgPcsDate == null ? 43 : $orgPcsDate.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "HuaXiaRefundRequest(merchantNo=" + this.getMerchantNo() + ", refundOrderNo=" + this.getRefundOrderNo() + ", origOrderNo=" + this.getOrigOrderNo() + ", amount=" + this.getAmount() + ", orgPcsDate=" + this.getOrgPcsDate() + ")";
    }
}
