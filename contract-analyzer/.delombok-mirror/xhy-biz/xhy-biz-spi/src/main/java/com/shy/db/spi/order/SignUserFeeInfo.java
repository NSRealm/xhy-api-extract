package com.shy.db.spi.order;

import java.math.BigDecimal;

/**
 * 报名开票拆行费用明细投影（跨域 SPI 契约）：
 * 报名类订单开票时按票种拆商品行所需的费用信息，由 signup 域实现返回，
 * 避免支付核心反向依赖 signup 实体 XhySignUserFee。
 *
 * @author lxl
 */
public class SignUserFeeInfo {
    /**
     * 票种实付单价
     */
    private BigDecimal changeFee;
    /**
     * 购买数量
     */
    private Integer buyNum;
    /**
     * 票种名称
     */
    private String feeName;

    public SignUserFeeInfo() {
    }

    /**
     * 票种实付单价
     */
    public BigDecimal getChangeFee() {
        return this.changeFee;
    }

    /**
     * 购买数量
     */
    public Integer getBuyNum() {
        return this.buyNum;
    }

    /**
     * 票种名称
     */
    public String getFeeName() {
        return this.feeName;
    }

    /**
     * 票种实付单价
     */
    public void setChangeFee(final BigDecimal changeFee) {
        this.changeFee = changeFee;
    }

    /**
     * 购买数量
     */
    public void setBuyNum(final Integer buyNum) {
        this.buyNum = buyNum;
    }

    /**
     * 票种名称
     */
    public void setFeeName(final String feeName) {
        this.feeName = feeName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUserFeeInfo)) return false;
        final SignUserFeeInfo other = (SignUserFeeInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$buyNum = this.getBuyNum();
        final Object other$buyNum = other.getBuyNum();
        if (this$buyNum == null ? other$buyNum != null : !this$buyNum.equals(other$buyNum)) return false;
        final Object this$changeFee = this.getChangeFee();
        final Object other$changeFee = other.getChangeFee();
        if (this$changeFee == null ? other$changeFee != null : !this$changeFee.equals(other$changeFee)) return false;
        final Object this$feeName = this.getFeeName();
        final Object other$feeName = other.getFeeName();
        if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUserFeeInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $buyNum = this.getBuyNum();
        result = result * PRIME + ($buyNum == null ? 43 : $buyNum.hashCode());
        final Object $changeFee = this.getChangeFee();
        result = result * PRIME + ($changeFee == null ? 43 : $changeFee.hashCode());
        final Object $feeName = this.getFeeName();
        result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUserFeeInfo(changeFee=" + this.getChangeFee() + ", buyNum=" + this.getBuyNum() + ", feeName=" + this.getFeeName() + ")";
    }
}
