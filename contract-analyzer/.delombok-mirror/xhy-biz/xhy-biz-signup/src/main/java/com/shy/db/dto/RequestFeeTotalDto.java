package com.shy.db.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 报名请求总费用dto
 * @author ：ZhaoYuhao
 * @date   ：2025/4/9 11:32
 */
public class RequestFeeTotalDto implements Serializable {
    /**
     * 报名请求id
     */
    private Long requestId;
    /**
     * 总费用
     */
    private BigDecimal totalFee;

    public RequestFeeTotalDto() {
    }

    /**
     * 报名请求id
     */
    public Long getRequestId() {
        return this.requestId;
    }

    /**
     * 总费用
     */
    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    /**
     * 报名请求id
     */
    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    /**
     * 总费用
     */
    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof RequestFeeTotalDto)) return false;
        final RequestFeeTotalDto other = (RequestFeeTotalDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof RequestFeeTotalDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "RequestFeeTotalDto(requestId=" + this.getRequestId() + ", totalFee=" + this.getTotalFee() + ")";
    }
}
