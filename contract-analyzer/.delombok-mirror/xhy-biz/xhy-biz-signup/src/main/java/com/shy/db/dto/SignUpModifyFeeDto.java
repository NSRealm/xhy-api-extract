package com.shy.db.dto;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 改价入参：秘书处修改待支付订单金额。
 * <p>
 * 订单操作日志需要同时记录"给谁改"和"改成多少"，而日志切面只接收一个入参对象，
 * 故把 requestId 与 totalFee 收进同一个 DTO。
 */
public class SignUpModifyFeeDto implements Serializable {
    /**
     * 报名请求id
     */
    @NotNull(message = "报名ID不能为空")
    private Long requestId;
    /**
     * 修改后的订单金额
     */
    @NotNull(message = "订单金额不能为空")
    private BigDecimal totalFee;
    private static final long serialVersionUID = 1L;

    public SignUpModifyFeeDto() {
    }

    /**
     * 报名请求id
     */
    public Long getRequestId() {
        return this.requestId;
    }

    /**
     * 修改后的订单金额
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
     * 修改后的订单金额
     */
    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpModifyFeeDto)) return false;
        final SignUpModifyFeeDto other = (SignUpModifyFeeDto) o;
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
        return other instanceof SignUpModifyFeeDto;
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
        return "SignUpModifyFeeDto(requestId=" + this.getRequestId() + ", totalFee=" + this.getTotalFee() + ")";
    }
}
