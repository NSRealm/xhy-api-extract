package com.shy.common.vo;

import java.math.BigDecimal;

/**
 * @author lxl
 * @Description 会费统计vo
 * @createTime 2024年10月22日 14:28:00
 */
public class MembershipStatVo {
    private String name;
    private BigDecimal hasPayedFee;
    private BigDecimal noPayedFee;

    public MembershipStatVo() {
    }

    public String getName() {
        return this.name;
    }

    public BigDecimal getHasPayedFee() {
        return this.hasPayedFee;
    }

    public BigDecimal getNoPayedFee() {
        return this.noPayedFee;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setHasPayedFee(final BigDecimal hasPayedFee) {
        this.hasPayedFee = hasPayedFee;
    }

    public void setNoPayedFee(final BigDecimal noPayedFee) {
        this.noPayedFee = noPayedFee;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MembershipStatVo)) return false;
        final MembershipStatVo other = (MembershipStatVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$hasPayedFee = this.getHasPayedFee();
        final Object other$hasPayedFee = other.getHasPayedFee();
        if (this$hasPayedFee == null ? other$hasPayedFee != null : !this$hasPayedFee.equals(other$hasPayedFee)) return false;
        final Object this$noPayedFee = this.getNoPayedFee();
        final Object other$noPayedFee = other.getNoPayedFee();
        if (this$noPayedFee == null ? other$noPayedFee != null : !this$noPayedFee.equals(other$noPayedFee)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MembershipStatVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $hasPayedFee = this.getHasPayedFee();
        result = result * PRIME + ($hasPayedFee == null ? 43 : $hasPayedFee.hashCode());
        final Object $noPayedFee = this.getNoPayedFee();
        result = result * PRIME + ($noPayedFee == null ? 43 : $noPayedFee.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MembershipStatVo(name=" + this.getName() + ", hasPayedFee=" + this.getHasPayedFee() + ", noPayedFee=" + this.getNoPayedFee() + ")";
    }
}
