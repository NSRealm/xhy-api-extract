package com.shy.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 订单列表响应（含总金额）
 *
 * @author system
 */
@Schema(description = "订单列表响应（含总金额）")
public class OrderListWithAmountVo implements Serializable {
    @Schema(description = "当前页列表")
    private List<ChamberOrderRespVo> list;
    @Schema(description = "总条数")
    private int total;
    @Schema(description = "总金额")
    private BigDecimal totalAmount;
    private static final long serialVersionUID = 1L;

    public List<ChamberOrderRespVo> getList() {
        return this.list;
    }

    public int getTotal() {
        return this.total;
    }

    public BigDecimal getTotalAmount() {
        return this.totalAmount;
    }

    public void setList(final List<ChamberOrderRespVo> list) {
        this.list = list;
    }

    public void setTotal(final int total) {
        this.total = total;
    }

    public void setTotalAmount(final BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OrderListWithAmountVo)) return false;
        final OrderListWithAmountVo other = (OrderListWithAmountVo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getTotal() != other.getTotal()) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        final Object this$totalAmount = this.getTotalAmount();
        final Object other$totalAmount = other.getTotalAmount();
        if (this$totalAmount == null ? other$totalAmount != null : !this$totalAmount.equals(other$totalAmount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OrderListWithAmountVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getTotal();
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        final Object $totalAmount = this.getTotalAmount();
        result = result * PRIME + ($totalAmount == null ? 43 : $totalAmount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OrderListWithAmountVo(list=" + this.getList() + ", total=" + this.getTotal() + ", totalAmount=" + this.getTotalAmount() + ")";
    }

    public OrderListWithAmountVo() {
    }

    public OrderListWithAmountVo(final List<ChamberOrderRespVo> list, final int total, final BigDecimal totalAmount) {
        this.list = list;
        this.total = total;
        this.totalAmount = totalAmount;
    }
}
