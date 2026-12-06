package com.shy.db.vo;

import java.math.BigDecimal;

/**
 * @author Administrator
 */
public class StatUserFeeVo {
    private Long feeId;
    private Integer buyNum;
    private BigDecimal totalFee;

    public StatUserFeeVo() {
    }

    public Long getFeeId() {
        return this.feeId;
    }

    public Integer getBuyNum() {
        return this.buyNum;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public void setFeeId(final Long feeId) {
        this.feeId = feeId;
    }

    public void setBuyNum(final Integer buyNum) {
        this.buyNum = buyNum;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StatUserFeeVo)) return false;
        final StatUserFeeVo other = (StatUserFeeVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$feeId = this.getFeeId();
        final Object other$feeId = other.getFeeId();
        if (this$feeId == null ? other$feeId != null : !this$feeId.equals(other$feeId)) return false;
        final Object this$buyNum = this.getBuyNum();
        final Object other$buyNum = other.getBuyNum();
        if (this$buyNum == null ? other$buyNum != null : !this$buyNum.equals(other$buyNum)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StatUserFeeVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $feeId = this.getFeeId();
        result = result * PRIME + ($feeId == null ? 43 : $feeId.hashCode());
        final Object $buyNum = this.getBuyNum();
        result = result * PRIME + ($buyNum == null ? 43 : $buyNum.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StatUserFeeVo(feeId=" + this.getFeeId() + ", buyNum=" + this.getBuyNum() + ", totalFee=" + this.getTotalFee() + ")";
    }
}
