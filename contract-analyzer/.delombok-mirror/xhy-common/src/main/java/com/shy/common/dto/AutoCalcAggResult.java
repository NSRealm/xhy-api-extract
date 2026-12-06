package com.shy.common.dto;

import java.math.BigDecimal;

/**
 * 自动计算聚合答案。
 */
public class AutoCalcAggResult {
    /**
     * 最大值
     */
    private BigDecimal max;
    /**
     * 最小值
     */
    private BigDecimal min;
    /**
     * 求和
     */
    private BigDecimal sum;
    /**
     * 求平均
     */
    private BigDecimal avg;

    public BigDecimal getMax() {
        return max == null ? BigDecimal.ZERO : max;
    }

    public BigDecimal getMin() {
        return min == null ? BigDecimal.ZERO : min;
    }

    public BigDecimal getSum() {
        return sum == null ? BigDecimal.ZERO : sum;
    }

    public BigDecimal getAvg() {
        return avg == null ? BigDecimal.ZERO : avg;
    }

    /**
     * 最大值
     */
    public void setMax(final BigDecimal max) {
        this.max = max;
    }

    /**
     * 最小值
     */
    public void setMin(final BigDecimal min) {
        this.min = min;
    }

    /**
     * 求和
     */
    public void setSum(final BigDecimal sum) {
        this.sum = sum;
    }

    /**
     * 求平均
     */
    public void setAvg(final BigDecimal avg) {
        this.avg = avg;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AutoCalcAggResult)) return false;
        final AutoCalcAggResult other = (AutoCalcAggResult) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$max = this.getMax();
        final Object other$max = other.getMax();
        if (this$max == null ? other$max != null : !this$max.equals(other$max)) return false;
        final Object this$min = this.getMin();
        final Object other$min = other.getMin();
        if (this$min == null ? other$min != null : !this$min.equals(other$min)) return false;
        final Object this$sum = this.getSum();
        final Object other$sum = other.getSum();
        if (this$sum == null ? other$sum != null : !this$sum.equals(other$sum)) return false;
        final Object this$avg = this.getAvg();
        final Object other$avg = other.getAvg();
        if (this$avg == null ? other$avg != null : !this$avg.equals(other$avg)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AutoCalcAggResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $max = this.getMax();
        result = result * PRIME + ($max == null ? 43 : $max.hashCode());
        final Object $min = this.getMin();
        result = result * PRIME + ($min == null ? 43 : $min.hashCode());
        final Object $sum = this.getSum();
        result = result * PRIME + ($sum == null ? 43 : $sum.hashCode());
        final Object $avg = this.getAvg();
        result = result * PRIME + ($avg == null ? 43 : $avg.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AutoCalcAggResult(max=" + this.getMax() + ", min=" + this.getMin() + ", sum=" + this.getSum() + ", avg=" + this.getAvg() + ")";
    }

    public AutoCalcAggResult() {
    }

    public AutoCalcAggResult(final BigDecimal max, final BigDecimal min, final BigDecimal sum, final BigDecimal avg) {
        this.max = max;
        this.min = min;
        this.sum = sum;
        this.avg = avg;
    }
}
