package com.shy.common.dto;

import java.io.Serializable;

/**
 * 支付宝订单附加信息dto
 * @author ：ZhaoYuhao
 * @date   ：2025/3/5 9:29
 */
public class AliPayOrderInfo implements Serializable {
    /**
     * 操作用户id
     */
    private Long optUserId;

    public AliPayOrderInfo() {
    }

    /**
     * 操作用户id
     */
    public Long getOptUserId() {
        return this.optUserId;
    }

    /**
     * 操作用户id
     */
    public void setOptUserId(final Long optUserId) {
        this.optUserId = optUserId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AliPayOrderInfo)) return false;
        final AliPayOrderInfo other = (AliPayOrderInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$optUserId = this.getOptUserId();
        final Object other$optUserId = other.getOptUserId();
        if (this$optUserId == null ? other$optUserId != null : !this$optUserId.equals(other$optUserId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AliPayOrderInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $optUserId = this.getOptUserId();
        result = result * PRIME + ($optUserId == null ? 43 : $optUserId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AliPayOrderInfo(optUserId=" + this.getOptUserId() + ")";
    }
}
