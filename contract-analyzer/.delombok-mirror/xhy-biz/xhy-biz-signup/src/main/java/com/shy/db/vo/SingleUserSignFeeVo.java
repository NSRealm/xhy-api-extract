package com.shy.db.vo;

import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.db.dto.MultiFeeDto;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author lxl
 * @Description 报名提交人支付费用vo
 * @createTime 2024年06月04日 09:56:00
 */
public class SingleUserSignFeeVo {
    private Boolean isMember = false;
    private BigDecimal discount = BigDecimal.ZERO;
    private String discountSource = "none";
    /**
     * 团购优惠类型：1折扣 2价格（透出给前端展示「团购X折」或「团购价」）
     */
    private Integer groupPreferType;
    private BigDecimal fee = BigDecimal.ZERO;

    public SingleUserSignFeeVo() {
    }

    public Boolean getIsMember() {
        return this.isMember;
    }

    public BigDecimal getDiscount() {
        return this.discount;
    }

    public String getDiscountSource() {
        return this.discountSource;
    }

    /**
     * 团购优惠类型：1折扣 2价格（透出给前端展示「团购X折」或「团购价」）
     */
    public Integer getGroupPreferType() {
        return this.groupPreferType;
    }

    public BigDecimal getFee() {
        return this.fee;
    }

    public void setIsMember(final Boolean isMember) {
        this.isMember = isMember;
    }

    public void setDiscount(final BigDecimal discount) {
        this.discount = discount;
    }

    public void setDiscountSource(final String discountSource) {
        this.discountSource = discountSource;
    }

    /**
     * 团购优惠类型：1折扣 2价格（透出给前端展示「团购X折」或「团购价」）
     */
    public void setGroupPreferType(final Integer groupPreferType) {
        this.groupPreferType = groupPreferType;
    }

    public void setFee(final BigDecimal fee) {
        this.fee = fee;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SingleUserSignFeeVo)) return false;
        final SingleUserSignFeeVo other = (SingleUserSignFeeVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$isMember = this.getIsMember();
        final Object other$isMember = other.getIsMember();
        if (this$isMember == null ? other$isMember != null : !this$isMember.equals(other$isMember)) return false;
        final Object this$groupPreferType = this.getGroupPreferType();
        final Object other$groupPreferType = other.getGroupPreferType();
        if (this$groupPreferType == null ? other$groupPreferType != null : !this$groupPreferType.equals(other$groupPreferType)) return false;
        final Object this$discount = this.getDiscount();
        final Object other$discount = other.getDiscount();
        if (this$discount == null ? other$discount != null : !this$discount.equals(other$discount)) return false;
        final Object this$discountSource = this.getDiscountSource();
        final Object other$discountSource = other.getDiscountSource();
        if (this$discountSource == null ? other$discountSource != null : !this$discountSource.equals(other$discountSource)) return false;
        final Object this$fee = this.getFee();
        final Object other$fee = other.getFee();
        if (this$fee == null ? other$fee != null : !this$fee.equals(other$fee)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SingleUserSignFeeVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $isMember = this.getIsMember();
        result = result * PRIME + ($isMember == null ? 43 : $isMember.hashCode());
        final Object $groupPreferType = this.getGroupPreferType();
        result = result * PRIME + ($groupPreferType == null ? 43 : $groupPreferType.hashCode());
        final Object $discount = this.getDiscount();
        result = result * PRIME + ($discount == null ? 43 : $discount.hashCode());
        final Object $discountSource = this.getDiscountSource();
        result = result * PRIME + ($discountSource == null ? 43 : $discountSource.hashCode());
        final Object $fee = this.getFee();
        result = result * PRIME + ($fee == null ? 43 : $fee.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SingleUserSignFeeVo(isMember=" + this.getIsMember() + ", discount=" + this.getDiscount() + ", discountSource=" + this.getDiscountSource() + ", groupPreferType=" + this.getGroupPreferType() + ", fee=" + this.getFee() + ")";
    }
}
