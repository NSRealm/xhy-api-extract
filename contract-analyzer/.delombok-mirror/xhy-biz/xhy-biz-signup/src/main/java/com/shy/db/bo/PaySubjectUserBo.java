package com.shy.db.bo;

/**
 * 报名支付主体按人投影：供 SPI 按报名状态拼接「已退款/退款中」后缀，不再在 SQL 里 group_concat。
 */
public class PaySubjectUserBo {
    /**
     * 支付单 id（zp_pay_notify.id）
     */
    private Integer payId;
    /**
     * 报名请求 id
     */
    private Long requestId;
    /**
     * 参会者记录 id（xhy_sign_up_user.id），用于按人去重与排序
     */
    private Long signUserId;
    /**
     * 参会者姓名
     */
    private String username;
    /**
     * 报名状态，见 RegistrationStatusEnum
     */
    private Integer registrationStatus;

    public PaySubjectUserBo() {
    }

    /**
     * 支付单 id（zp_pay_notify.id）
     */
    public Integer getPayId() {
        return this.payId;
    }

    /**
     * 报名请求 id
     */
    public Long getRequestId() {
        return this.requestId;
    }

    /**
     * 参会者记录 id（xhy_sign_up_user.id），用于按人去重与排序
     */
    public Long getSignUserId() {
        return this.signUserId;
    }

    /**
     * 参会者姓名
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 报名状态，见 RegistrationStatusEnum
     */
    public Integer getRegistrationStatus() {
        return this.registrationStatus;
    }

    /**
     * 支付单 id（zp_pay_notify.id）
     */
    public void setPayId(final Integer payId) {
        this.payId = payId;
    }

    /**
     * 报名请求 id
     */
    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    /**
     * 参会者记录 id（xhy_sign_up_user.id），用于按人去重与排序
     */
    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    /**
     * 参会者姓名
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 报名状态，见 RegistrationStatusEnum
     */
    public void setRegistrationStatus(final Integer registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PaySubjectUserBo)) return false;
        final PaySubjectUserBo other = (PaySubjectUserBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$payId = this.getPayId();
        final Object other$payId = other.getPayId();
        if (this$payId == null ? other$payId != null : !this$payId.equals(other$payId)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$registrationStatus = this.getRegistrationStatus();
        final Object other$registrationStatus = other.getRegistrationStatus();
        if (this$registrationStatus == null ? other$registrationStatus != null : !this$registrationStatus.equals(other$registrationStatus)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PaySubjectUserBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $payId = this.getPayId();
        result = result * PRIME + ($payId == null ? 43 : $payId.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $registrationStatus = this.getRegistrationStatus();
        result = result * PRIME + ($registrationStatus == null ? 43 : $registrationStatus.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PaySubjectUserBo(payId=" + this.getPayId() + ", requestId=" + this.getRequestId() + ", signUserId=" + this.getSignUserId() + ", username=" + this.getUsername() + ", registrationStatus=" + this.getRegistrationStatus() + ")";
    }
}
