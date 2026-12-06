package com.shy.db.spi.order;

/**
 * 支付主体展示信息：支付单对应的展示主体名称（报名人/会员/单位名）及报名请求 id（报名类订单回显用）。
 */
public class PaySubjectInfo {
    /**
     * 支付单 id（zp_pay_notify.id，仅作 Mapper 回填的 key）
     */
    private Integer payId;
    /**
     * 展示主体名称
     */
    private String paySubject;
    /**
     * 报名请求 id（仅报名类订单有值）
     */
    private Long requestId;

    public PaySubjectInfo() {
    }

    /**
     * 支付单 id（zp_pay_notify.id，仅作 Mapper 回填的 key）
     */
    public Integer getPayId() {
        return this.payId;
    }

    /**
     * 展示主体名称
     */
    public String getPaySubject() {
        return this.paySubject;
    }

    /**
     * 报名请求 id（仅报名类订单有值）
     */
    public Long getRequestId() {
        return this.requestId;
    }

    /**
     * 支付单 id（zp_pay_notify.id，仅作 Mapper 回填的 key）
     */
    public void setPayId(final Integer payId) {
        this.payId = payId;
    }

    /**
     * 展示主体名称
     */
    public void setPaySubject(final String paySubject) {
        this.paySubject = paySubject;
    }

    /**
     * 报名请求 id（仅报名类订单有值）
     */
    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PaySubjectInfo)) return false;
        final PaySubjectInfo other = (PaySubjectInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$payId = this.getPayId();
        final Object other$payId = other.getPayId();
        if (this$payId == null ? other$payId != null : !this$payId.equals(other$payId)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$paySubject = this.getPaySubject();
        final Object other$paySubject = other.getPaySubject();
        if (this$paySubject == null ? other$paySubject != null : !this$paySubject.equals(other$paySubject)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PaySubjectInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $payId = this.getPayId();
        result = result * PRIME + ($payId == null ? 43 : $payId.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $paySubject = this.getPaySubject();
        result = result * PRIME + ($paySubject == null ? 43 : $paySubject.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PaySubjectInfo(payId=" + this.getPayId() + ", paySubject=" + this.getPaySubject() + ", requestId=" + this.getRequestId() + ")";
    }
}
