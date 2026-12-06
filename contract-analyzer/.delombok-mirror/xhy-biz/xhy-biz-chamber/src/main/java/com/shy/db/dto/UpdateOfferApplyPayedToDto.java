package com.shy.db.dto;

import com.shy.common.dto.TenantShIdBody;

/**
 * 任职申请「申请缴费限制」保存入参。
 */
public class UpdateOfferApplyPayedToDto implements TenantShIdBody {
    /**
     * 登录租户，由请求体切面按令牌覆盖
     */
    private Integer shId;
    /**
     * 会籍须已缴费至的日期，格式 yyyy-MM-dd；空或 null 表示清除限制。
     */
    private String payedTo;

    public UpdateOfferApplyPayedToDto() {
    }

    /**
     * 登录租户，由请求体切面按令牌覆盖
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 会籍须已缴费至的日期，格式 yyyy-MM-dd；空或 null 表示清除限制。
     */
    public String getPayedTo() {
        return this.payedTo;
    }

    /**
     * 登录租户，由请求体切面按令牌覆盖
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 会籍须已缴费至的日期，格式 yyyy-MM-dd；空或 null 表示清除限制。
     */
    public void setPayedTo(final String payedTo) {
        this.payedTo = payedTo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UpdateOfferApplyPayedToDto)) return false;
        final UpdateOfferApplyPayedToDto other = (UpdateOfferApplyPayedToDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$payedTo = this.getPayedTo();
        final Object other$payedTo = other.getPayedTo();
        if (this$payedTo == null ? other$payedTo != null : !this$payedTo.equals(other$payedTo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UpdateOfferApplyPayedToDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $payedTo = this.getPayedTo();
        result = result * PRIME + ($payedTo == null ? 43 : $payedTo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UpdateOfferApplyPayedToDto(shId=" + this.getShId() + ", payedTo=" + this.getPayedTo() + ")";
    }
}
