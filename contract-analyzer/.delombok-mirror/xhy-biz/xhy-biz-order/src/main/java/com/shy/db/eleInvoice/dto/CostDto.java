package com.shy.db.eleInvoice.dto;

public class CostDto {
    private Double goodsCost;
    private Double goodsVat;
    private Double goodsPrice;

    public CostDto() {
    }

    public Double getGoodsCost() {
        return this.goodsCost;
    }

    public Double getGoodsVat() {
        return this.goodsVat;
    }

    public Double getGoodsPrice() {
        return this.goodsPrice;
    }

    public void setGoodsCost(final Double goodsCost) {
        this.goodsCost = goodsCost;
    }

    public void setGoodsVat(final Double goodsVat) {
        this.goodsVat = goodsVat;
    }

    public void setGoodsPrice(final Double goodsPrice) {
        this.goodsPrice = goodsPrice;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CostDto)) return false;
        final CostDto other = (CostDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$goodsCost = this.getGoodsCost();
        final Object other$goodsCost = other.getGoodsCost();
        if (this$goodsCost == null ? other$goodsCost != null : !this$goodsCost.equals(other$goodsCost)) return false;
        final Object this$goodsVat = this.getGoodsVat();
        final Object other$goodsVat = other.getGoodsVat();
        if (this$goodsVat == null ? other$goodsVat != null : !this$goodsVat.equals(other$goodsVat)) return false;
        final Object this$goodsPrice = this.getGoodsPrice();
        final Object other$goodsPrice = other.getGoodsPrice();
        if (this$goodsPrice == null ? other$goodsPrice != null : !this$goodsPrice.equals(other$goodsPrice)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CostDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $goodsCost = this.getGoodsCost();
        result = result * PRIME + ($goodsCost == null ? 43 : $goodsCost.hashCode());
        final Object $goodsVat = this.getGoodsVat();
        result = result * PRIME + ($goodsVat == null ? 43 : $goodsVat.hashCode());
        final Object $goodsPrice = this.getGoodsPrice();
        result = result * PRIME + ($goodsPrice == null ? 43 : $goodsPrice.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CostDto(goodsCost=" + this.getGoodsCost() + ", goodsVat=" + this.getGoodsVat() + ", goodsPrice=" + this.getGoodsPrice() + ")";
    }
}
