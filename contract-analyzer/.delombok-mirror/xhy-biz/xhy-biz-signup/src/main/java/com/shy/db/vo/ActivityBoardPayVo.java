package com.shy.db.vo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/**
 * 活动看板 - 报名缴费
 * <p>数据来自报名请求关联 {@code zp_pay_notify}（order_type=活动报名）</p>
 *
 * @author xhy
 */
public class ActivityBoardPayVo implements Serializable {
    /**
     * 总订单数
     */
    private Integer totalOrderCount = 0;
    /**
     * 总订单金额
     */
    private BigDecimal totalOrderAmount = BigDecimal.ZERO;
    /**
     * 成功订单数
     */
    private Integer successOrderCount = 0;
    /**
     * 成功订单金额
     */
    private BigDecimal successOrderAmount = BigDecimal.ZERO;
    /**
     * 取消订单数
     */
    private Integer cancelOrderCount = 0;
    /**
     * 取消订单金额
     */
    private BigDecimal cancelOrderAmount = BigDecimal.ZERO;
    /**
     * 其它订单数
     */
    private Integer elseOrderCount = 0;
    /**
     * 其它订单金额
     */
    private BigDecimal elseOrderAmount = BigDecimal.ZERO;
    /**
     * 已开票数
     */
    private Integer invoicedCount = 0;
    /**
     * 待开票数
     */
    private Integer toInvoiceCount = 0;
    /**
     * 支付方式 - 数量分布（微信支付 / 对公转账 / 现场支付 等）
     */
    private List<BoardItemVo> payTypeCountList = Collections.emptyList();
    /**
     * 支付方式 - 金额分布
     */
    private List<BoardItemVo> payTypeAmountList = Collections.emptyList();
    private static final long serialVersionUID = 1L;

    public ActivityBoardPayVo() {
    }

    /**
     * 总订单数
     */
    public Integer getTotalOrderCount() {
        return this.totalOrderCount;
    }

    /**
     * 总订单金额
     */
    public BigDecimal getTotalOrderAmount() {
        return this.totalOrderAmount;
    }

    /**
     * 成功订单数
     */
    public Integer getSuccessOrderCount() {
        return this.successOrderCount;
    }

    /**
     * 成功订单金额
     */
    public BigDecimal getSuccessOrderAmount() {
        return this.successOrderAmount;
    }

    /**
     * 取消订单数
     */
    public Integer getCancelOrderCount() {
        return this.cancelOrderCount;
    }

    /**
     * 取消订单金额
     */
    public BigDecimal getCancelOrderAmount() {
        return this.cancelOrderAmount;
    }

    /**
     * 其它订单数
     */
    public Integer getElseOrderCount() {
        return this.elseOrderCount;
    }

    /**
     * 其它订单金额
     */
    public BigDecimal getElseOrderAmount() {
        return this.elseOrderAmount;
    }

    /**
     * 已开票数
     */
    public Integer getInvoicedCount() {
        return this.invoicedCount;
    }

    /**
     * 待开票数
     */
    public Integer getToInvoiceCount() {
        return this.toInvoiceCount;
    }

    /**
     * 支付方式 - 数量分布（微信支付 / 对公转账 / 现场支付 等）
     */
    public List<BoardItemVo> getPayTypeCountList() {
        return this.payTypeCountList;
    }

    /**
     * 支付方式 - 金额分布
     */
    public List<BoardItemVo> getPayTypeAmountList() {
        return this.payTypeAmountList;
    }

    /**
     * 总订单数
     */
    public void setTotalOrderCount(final Integer totalOrderCount) {
        this.totalOrderCount = totalOrderCount;
    }

    /**
     * 总订单金额
     */
    public void setTotalOrderAmount(final BigDecimal totalOrderAmount) {
        this.totalOrderAmount = totalOrderAmount;
    }

    /**
     * 成功订单数
     */
    public void setSuccessOrderCount(final Integer successOrderCount) {
        this.successOrderCount = successOrderCount;
    }

    /**
     * 成功订单金额
     */
    public void setSuccessOrderAmount(final BigDecimal successOrderAmount) {
        this.successOrderAmount = successOrderAmount;
    }

    /**
     * 取消订单数
     */
    public void setCancelOrderCount(final Integer cancelOrderCount) {
        this.cancelOrderCount = cancelOrderCount;
    }

    /**
     * 取消订单金额
     */
    public void setCancelOrderAmount(final BigDecimal cancelOrderAmount) {
        this.cancelOrderAmount = cancelOrderAmount;
    }

    /**
     * 其它订单数
     */
    public void setElseOrderCount(final Integer elseOrderCount) {
        this.elseOrderCount = elseOrderCount;
    }

    /**
     * 其它订单金额
     */
    public void setElseOrderAmount(final BigDecimal elseOrderAmount) {
        this.elseOrderAmount = elseOrderAmount;
    }

    /**
     * 已开票数
     */
    public void setInvoicedCount(final Integer invoicedCount) {
        this.invoicedCount = invoicedCount;
    }

    /**
     * 待开票数
     */
    public void setToInvoiceCount(final Integer toInvoiceCount) {
        this.toInvoiceCount = toInvoiceCount;
    }

    /**
     * 支付方式 - 数量分布（微信支付 / 对公转账 / 现场支付 等）
     */
    public void setPayTypeCountList(final List<BoardItemVo> payTypeCountList) {
        this.payTypeCountList = payTypeCountList;
    }

    /**
     * 支付方式 - 金额分布
     */
    public void setPayTypeAmountList(final List<BoardItemVo> payTypeAmountList) {
        this.payTypeAmountList = payTypeAmountList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityBoardPayVo)) return false;
        final ActivityBoardPayVo other = (ActivityBoardPayVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$totalOrderCount = this.getTotalOrderCount();
        final Object other$totalOrderCount = other.getTotalOrderCount();
        if (this$totalOrderCount == null ? other$totalOrderCount != null : !this$totalOrderCount.equals(other$totalOrderCount)) return false;
        final Object this$successOrderCount = this.getSuccessOrderCount();
        final Object other$successOrderCount = other.getSuccessOrderCount();
        if (this$successOrderCount == null ? other$successOrderCount != null : !this$successOrderCount.equals(other$successOrderCount)) return false;
        final Object this$cancelOrderCount = this.getCancelOrderCount();
        final Object other$cancelOrderCount = other.getCancelOrderCount();
        if (this$cancelOrderCount == null ? other$cancelOrderCount != null : !this$cancelOrderCount.equals(other$cancelOrderCount)) return false;
        final Object this$elseOrderCount = this.getElseOrderCount();
        final Object other$elseOrderCount = other.getElseOrderCount();
        if (this$elseOrderCount == null ? other$elseOrderCount != null : !this$elseOrderCount.equals(other$elseOrderCount)) return false;
        final Object this$invoicedCount = this.getInvoicedCount();
        final Object other$invoicedCount = other.getInvoicedCount();
        if (this$invoicedCount == null ? other$invoicedCount != null : !this$invoicedCount.equals(other$invoicedCount)) return false;
        final Object this$toInvoiceCount = this.getToInvoiceCount();
        final Object other$toInvoiceCount = other.getToInvoiceCount();
        if (this$toInvoiceCount == null ? other$toInvoiceCount != null : !this$toInvoiceCount.equals(other$toInvoiceCount)) return false;
        final Object this$totalOrderAmount = this.getTotalOrderAmount();
        final Object other$totalOrderAmount = other.getTotalOrderAmount();
        if (this$totalOrderAmount == null ? other$totalOrderAmount != null : !this$totalOrderAmount.equals(other$totalOrderAmount)) return false;
        final Object this$successOrderAmount = this.getSuccessOrderAmount();
        final Object other$successOrderAmount = other.getSuccessOrderAmount();
        if (this$successOrderAmount == null ? other$successOrderAmount != null : !this$successOrderAmount.equals(other$successOrderAmount)) return false;
        final Object this$cancelOrderAmount = this.getCancelOrderAmount();
        final Object other$cancelOrderAmount = other.getCancelOrderAmount();
        if (this$cancelOrderAmount == null ? other$cancelOrderAmount != null : !this$cancelOrderAmount.equals(other$cancelOrderAmount)) return false;
        final Object this$elseOrderAmount = this.getElseOrderAmount();
        final Object other$elseOrderAmount = other.getElseOrderAmount();
        if (this$elseOrderAmount == null ? other$elseOrderAmount != null : !this$elseOrderAmount.equals(other$elseOrderAmount)) return false;
        final Object this$payTypeCountList = this.getPayTypeCountList();
        final Object other$payTypeCountList = other.getPayTypeCountList();
        if (this$payTypeCountList == null ? other$payTypeCountList != null : !this$payTypeCountList.equals(other$payTypeCountList)) return false;
        final Object this$payTypeAmountList = this.getPayTypeAmountList();
        final Object other$payTypeAmountList = other.getPayTypeAmountList();
        if (this$payTypeAmountList == null ? other$payTypeAmountList != null : !this$payTypeAmountList.equals(other$payTypeAmountList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityBoardPayVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $totalOrderCount = this.getTotalOrderCount();
        result = result * PRIME + ($totalOrderCount == null ? 43 : $totalOrderCount.hashCode());
        final Object $successOrderCount = this.getSuccessOrderCount();
        result = result * PRIME + ($successOrderCount == null ? 43 : $successOrderCount.hashCode());
        final Object $cancelOrderCount = this.getCancelOrderCount();
        result = result * PRIME + ($cancelOrderCount == null ? 43 : $cancelOrderCount.hashCode());
        final Object $elseOrderCount = this.getElseOrderCount();
        result = result * PRIME + ($elseOrderCount == null ? 43 : $elseOrderCount.hashCode());
        final Object $invoicedCount = this.getInvoicedCount();
        result = result * PRIME + ($invoicedCount == null ? 43 : $invoicedCount.hashCode());
        final Object $toInvoiceCount = this.getToInvoiceCount();
        result = result * PRIME + ($toInvoiceCount == null ? 43 : $toInvoiceCount.hashCode());
        final Object $totalOrderAmount = this.getTotalOrderAmount();
        result = result * PRIME + ($totalOrderAmount == null ? 43 : $totalOrderAmount.hashCode());
        final Object $successOrderAmount = this.getSuccessOrderAmount();
        result = result * PRIME + ($successOrderAmount == null ? 43 : $successOrderAmount.hashCode());
        final Object $cancelOrderAmount = this.getCancelOrderAmount();
        result = result * PRIME + ($cancelOrderAmount == null ? 43 : $cancelOrderAmount.hashCode());
        final Object $elseOrderAmount = this.getElseOrderAmount();
        result = result * PRIME + ($elseOrderAmount == null ? 43 : $elseOrderAmount.hashCode());
        final Object $payTypeCountList = this.getPayTypeCountList();
        result = result * PRIME + ($payTypeCountList == null ? 43 : $payTypeCountList.hashCode());
        final Object $payTypeAmountList = this.getPayTypeAmountList();
        result = result * PRIME + ($payTypeAmountList == null ? 43 : $payTypeAmountList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityBoardPayVo(totalOrderCount=" + this.getTotalOrderCount() + ", totalOrderAmount=" + this.getTotalOrderAmount() + ", successOrderCount=" + this.getSuccessOrderCount() + ", successOrderAmount=" + this.getSuccessOrderAmount() + ", cancelOrderCount=" + this.getCancelOrderCount() + ", cancelOrderAmount=" + this.getCancelOrderAmount() + ", elseOrderCount=" + this.getElseOrderCount() + ", elseOrderAmount=" + this.getElseOrderAmount() + ", invoicedCount=" + this.getInvoicedCount() + ", toInvoiceCount=" + this.getToInvoiceCount() + ", payTypeCountList=" + this.getPayTypeCountList() + ", payTypeAmountList=" + this.getPayTypeAmountList() + ")";
    }
}
