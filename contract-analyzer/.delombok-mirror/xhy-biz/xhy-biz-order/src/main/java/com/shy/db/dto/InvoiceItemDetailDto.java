package com.shy.db.dto;

import java.math.BigDecimal;

public class InvoiceItemDetailDto {
    /**
     * 项目名称
     */
    private String goodsName;
    /**
     * 规格型号
     */
    private String goodsSpecification;
    /**
     * 商品单位
     */
    private String goodsUnit;
    /**
     * 商品数量
     */
    private Integer goodsNum;
    /**
     * 商品单价 不含税单价
     */
    private BigDecimal goodsPrice;
    /**
     * 总金额
     */
    private BigDecimal goodsAmount;
    /**
     * 税率
     */
    private Integer taxRate;
    /**
     * 税额
     */
    private BigDecimal goodsVat;

    /**
     * 项目名称
     */
    public void setGoodsName(final String goodsName) {
        this.goodsName = goodsName;
    }

    /**
     * 规格型号
     */
    public void setGoodsSpecification(final String goodsSpecification) {
        this.goodsSpecification = goodsSpecification;
    }

    /**
     * 商品单位
     */
    public void setGoodsUnit(final String goodsUnit) {
        this.goodsUnit = goodsUnit;
    }

    /**
     * 商品数量
     */
    public void setGoodsNum(final Integer goodsNum) {
        this.goodsNum = goodsNum;
    }

    /**
     * 商品单价 不含税单价
     */
    public void setGoodsPrice(final BigDecimal goodsPrice) {
        this.goodsPrice = goodsPrice;
    }

    /**
     * 总金额
     */
    public void setGoodsAmount(final BigDecimal goodsAmount) {
        this.goodsAmount = goodsAmount;
    }

    /**
     * 税率
     */
    public void setTaxRate(final Integer taxRate) {
        this.taxRate = taxRate;
    }

    /**
     * 税额
     */
    public void setGoodsVat(final BigDecimal goodsVat) {
        this.goodsVat = goodsVat;
    }

    /**
     * 项目名称
     */
    public String getGoodsName() {
        return this.goodsName;
    }

    /**
     * 规格型号
     */
    public String getGoodsSpecification() {
        return this.goodsSpecification;
    }

    /**
     * 商品单位
     */
    public String getGoodsUnit() {
        return this.goodsUnit;
    }

    /**
     * 商品数量
     */
    public Integer getGoodsNum() {
        return this.goodsNum;
    }

    /**
     * 商品单价 不含税单价
     */
    public BigDecimal getGoodsPrice() {
        return this.goodsPrice;
    }

    /**
     * 总金额
     */
    public BigDecimal getGoodsAmount() {
        return this.goodsAmount;
    }

    /**
     * 税率
     */
    public Integer getTaxRate() {
        return this.taxRate;
    }

    /**
     * 税额
     */
    public BigDecimal getGoodsVat() {
        return this.goodsVat;
    }
}
