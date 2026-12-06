package com.shy.db.eleInvoice.dto.pst;

import com.shy.db.eleInvoice.dto.nuoNuo.InvoiceCommitDto;
import com.shy.db.eleInvoice.util.InvoiceTextUtils;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class InvoiceGoodsInfo {
    @NotNull(message = "billNumber can\'t be null!")
    private String billNumber;
    private BigDecimal goodsCost;
    @NotNull(message = "goodsName can\'t be null!")
    private String goodsName;
    private Integer goodsNum;
    private BigDecimal goodsPrice;
    private BigDecimal goodsPriceWithTax;
    private String goodsSpecification;
    private BigDecimal goodsSum;
    private String goodsUnit;
    @NotNull(message = "goodsVat can\'t be null!")
    private BigDecimal goodsVat;
    private Integer invRowType;
    private String preferPolicyName;
    private String preferPolicySign;
    private String taxTaxonomyCode;
    @NotNull(message = "taxRate can\'t be null!")
    private BigDecimal taxRate;
    private String zeroTaxSign;

    public InvoiceCommitDto.InvoiceGoodsInfo trans2InvoiceGoodsInfo() {
        InvoiceCommitDto.InvoiceGoodsInfo invoiceGoodsInfo = new InvoiceCommitDto.InvoiceGoodsInfo();
        invoiceGoodsInfo.setGoodsName(goodsName);
        invoiceGoodsInfo.setFavouredPolicyFlag(getPreferPolicySign());
        invoiceGoodsInfo.setFavouredPolicyName(getPreferPolicyName());
        invoiceGoodsInfo.setGoodsCode(taxTaxonomyCode);
        invoiceGoodsInfo.setUnit(goodsUnit);
        invoiceGoodsInfo.setInvoiceLineProperty(preferPolicySign);
        invoiceGoodsInfo.setNum(goodsNum);
        invoiceGoodsInfo.setPrice(goodsPriceWithTax);
        invoiceGoodsInfo.setTax(goodsVat.setScale(2, RoundingMode.HALF_EVEN).toString());
        invoiceGoodsInfo.setSpecType(goodsSpecification);
        invoiceGoodsInfo.setTaxRate(taxRate.toString());
        invoiceGoodsInfo.setTaxExcludedAmount(goodsCost.setScale(2, RoundingMode.HALF_EVEN).toPlainString());
        invoiceGoodsInfo.setTaxIncludedAmount(goodsSum.setScale(2, RoundingMode.HALF_EVEN).toPlainString());
        invoiceGoodsInfo.setWithTaxFlag("1");
        invoiceGoodsInfo.setUnit(goodsUnit);
        invoiceGoodsInfo.setFavouredPolicyName(preferPolicyName);
        invoiceGoodsInfo.setInvoiceLineProperty(invRowType.toString());
        return invoiceGoodsInfo;
    }

    public BigDecimal getTaxrate() {
        return taxRate;
    }

    public BigDecimal getTaxRate() {
        return taxRate;
    }

    /**
     * 清洗商品明细里的单行票面文本：名称、规格、单位不能带换行，否则整张开票会被税局驳回。
     */
    public void stripLineBreaks() {
        this.goodsName = InvoiceTextUtils.stripLineBreak(goodsName);
        this.goodsSpecification = InvoiceTextUtils.stripLineBreak(goodsSpecification);
        this.goodsUnit = InvoiceTextUtils.stripLineBreak(goodsUnit);
    }

    public InvoiceGoodsInfo() {
    }

    public String getBillNumber() {
        return this.billNumber;
    }

    public BigDecimal getGoodsCost() {
        return this.goodsCost;
    }

    public String getGoodsName() {
        return this.goodsName;
    }

    public Integer getGoodsNum() {
        return this.goodsNum;
    }

    public BigDecimal getGoodsPrice() {
        return this.goodsPrice;
    }

    public BigDecimal getGoodsPriceWithTax() {
        return this.goodsPriceWithTax;
    }

    public String getGoodsSpecification() {
        return this.goodsSpecification;
    }

    public BigDecimal getGoodsSum() {
        return this.goodsSum;
    }

    public String getGoodsUnit() {
        return this.goodsUnit;
    }

    public BigDecimal getGoodsVat() {
        return this.goodsVat;
    }

    public Integer getInvRowType() {
        return this.invRowType;
    }

    public String getPreferPolicyName() {
        return this.preferPolicyName;
    }

    public String getPreferPolicySign() {
        return this.preferPolicySign;
    }

    public String getTaxTaxonomyCode() {
        return this.taxTaxonomyCode;
    }

    public String getZeroTaxSign() {
        return this.zeroTaxSign;
    }

    public void setBillNumber(final String billNumber) {
        this.billNumber = billNumber;
    }

    public void setGoodsCost(final BigDecimal goodsCost) {
        this.goodsCost = goodsCost;
    }

    public void setGoodsName(final String goodsName) {
        this.goodsName = goodsName;
    }

    public void setGoodsNum(final Integer goodsNum) {
        this.goodsNum = goodsNum;
    }

    public void setGoodsPrice(final BigDecimal goodsPrice) {
        this.goodsPrice = goodsPrice;
    }

    public void setGoodsPriceWithTax(final BigDecimal goodsPriceWithTax) {
        this.goodsPriceWithTax = goodsPriceWithTax;
    }

    public void setGoodsSpecification(final String goodsSpecification) {
        this.goodsSpecification = goodsSpecification;
    }

    public void setGoodsSum(final BigDecimal goodsSum) {
        this.goodsSum = goodsSum;
    }

    public void setGoodsUnit(final String goodsUnit) {
        this.goodsUnit = goodsUnit;
    }

    public void setGoodsVat(final BigDecimal goodsVat) {
        this.goodsVat = goodsVat;
    }

    public void setInvRowType(final Integer invRowType) {
        this.invRowType = invRowType;
    }

    public void setPreferPolicyName(final String preferPolicyName) {
        this.preferPolicyName = preferPolicyName;
    }

    public void setPreferPolicySign(final String preferPolicySign) {
        this.preferPolicySign = preferPolicySign;
    }

    public void setTaxTaxonomyCode(final String taxTaxonomyCode) {
        this.taxTaxonomyCode = taxTaxonomyCode;
    }

    public void setTaxRate(final BigDecimal taxRate) {
        this.taxRate = taxRate;
    }

    public void setZeroTaxSign(final String zeroTaxSign) {
        this.zeroTaxSign = zeroTaxSign;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof InvoiceGoodsInfo)) return false;
        final InvoiceGoodsInfo other = (InvoiceGoodsInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$goodsNum = this.getGoodsNum();
        final Object other$goodsNum = other.getGoodsNum();
        if (this$goodsNum == null ? other$goodsNum != null : !this$goodsNum.equals(other$goodsNum)) return false;
        final Object this$invRowType = this.getInvRowType();
        final Object other$invRowType = other.getInvRowType();
        if (this$invRowType == null ? other$invRowType != null : !this$invRowType.equals(other$invRowType)) return false;
        final Object this$billNumber = this.getBillNumber();
        final Object other$billNumber = other.getBillNumber();
        if (this$billNumber == null ? other$billNumber != null : !this$billNumber.equals(other$billNumber)) return false;
        final Object this$goodsCost = this.getGoodsCost();
        final Object other$goodsCost = other.getGoodsCost();
        if (this$goodsCost == null ? other$goodsCost != null : !this$goodsCost.equals(other$goodsCost)) return false;
        final Object this$goodsName = this.getGoodsName();
        final Object other$goodsName = other.getGoodsName();
        if (this$goodsName == null ? other$goodsName != null : !this$goodsName.equals(other$goodsName)) return false;
        final Object this$goodsPrice = this.getGoodsPrice();
        final Object other$goodsPrice = other.getGoodsPrice();
        if (this$goodsPrice == null ? other$goodsPrice != null : !this$goodsPrice.equals(other$goodsPrice)) return false;
        final Object this$goodsPriceWithTax = this.getGoodsPriceWithTax();
        final Object other$goodsPriceWithTax = other.getGoodsPriceWithTax();
        if (this$goodsPriceWithTax == null ? other$goodsPriceWithTax != null : !this$goodsPriceWithTax.equals(other$goodsPriceWithTax)) return false;
        final Object this$goodsSpecification = this.getGoodsSpecification();
        final Object other$goodsSpecification = other.getGoodsSpecification();
        if (this$goodsSpecification == null ? other$goodsSpecification != null : !this$goodsSpecification.equals(other$goodsSpecification)) return false;
        final Object this$goodsSum = this.getGoodsSum();
        final Object other$goodsSum = other.getGoodsSum();
        if (this$goodsSum == null ? other$goodsSum != null : !this$goodsSum.equals(other$goodsSum)) return false;
        final Object this$goodsUnit = this.getGoodsUnit();
        final Object other$goodsUnit = other.getGoodsUnit();
        if (this$goodsUnit == null ? other$goodsUnit != null : !this$goodsUnit.equals(other$goodsUnit)) return false;
        final Object this$goodsVat = this.getGoodsVat();
        final Object other$goodsVat = other.getGoodsVat();
        if (this$goodsVat == null ? other$goodsVat != null : !this$goodsVat.equals(other$goodsVat)) return false;
        final Object this$preferPolicyName = this.getPreferPolicyName();
        final Object other$preferPolicyName = other.getPreferPolicyName();
        if (this$preferPolicyName == null ? other$preferPolicyName != null : !this$preferPolicyName.equals(other$preferPolicyName)) return false;
        final Object this$preferPolicySign = this.getPreferPolicySign();
        final Object other$preferPolicySign = other.getPreferPolicySign();
        if (this$preferPolicySign == null ? other$preferPolicySign != null : !this$preferPolicySign.equals(other$preferPolicySign)) return false;
        final Object this$taxTaxonomyCode = this.getTaxTaxonomyCode();
        final Object other$taxTaxonomyCode = other.getTaxTaxonomyCode();
        if (this$taxTaxonomyCode == null ? other$taxTaxonomyCode != null : !this$taxTaxonomyCode.equals(other$taxTaxonomyCode)) return false;
        final Object this$taxRate = this.getTaxrate();
        final Object other$taxRate = other.getTaxrate();
        if (this$taxRate == null ? other$taxRate != null : !this$taxRate.equals(other$taxRate)) return false;
        final Object this$zeroTaxSign = this.getZeroTaxSign();
        final Object other$zeroTaxSign = other.getZeroTaxSign();
        if (this$zeroTaxSign == null ? other$zeroTaxSign != null : !this$zeroTaxSign.equals(other$zeroTaxSign)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof InvoiceGoodsInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $goodsNum = this.getGoodsNum();
        result = result * PRIME + ($goodsNum == null ? 43 : $goodsNum.hashCode());
        final Object $invRowType = this.getInvRowType();
        result = result * PRIME + ($invRowType == null ? 43 : $invRowType.hashCode());
        final Object $billNumber = this.getBillNumber();
        result = result * PRIME + ($billNumber == null ? 43 : $billNumber.hashCode());
        final Object $goodsCost = this.getGoodsCost();
        result = result * PRIME + ($goodsCost == null ? 43 : $goodsCost.hashCode());
        final Object $goodsName = this.getGoodsName();
        result = result * PRIME + ($goodsName == null ? 43 : $goodsName.hashCode());
        final Object $goodsPrice = this.getGoodsPrice();
        result = result * PRIME + ($goodsPrice == null ? 43 : $goodsPrice.hashCode());
        final Object $goodsPriceWithTax = this.getGoodsPriceWithTax();
        result = result * PRIME + ($goodsPriceWithTax == null ? 43 : $goodsPriceWithTax.hashCode());
        final Object $goodsSpecification = this.getGoodsSpecification();
        result = result * PRIME + ($goodsSpecification == null ? 43 : $goodsSpecification.hashCode());
        final Object $goodsSum = this.getGoodsSum();
        result = result * PRIME + ($goodsSum == null ? 43 : $goodsSum.hashCode());
        final Object $goodsUnit = this.getGoodsUnit();
        result = result * PRIME + ($goodsUnit == null ? 43 : $goodsUnit.hashCode());
        final Object $goodsVat = this.getGoodsVat();
        result = result * PRIME + ($goodsVat == null ? 43 : $goodsVat.hashCode());
        final Object $preferPolicyName = this.getPreferPolicyName();
        result = result * PRIME + ($preferPolicyName == null ? 43 : $preferPolicyName.hashCode());
        final Object $preferPolicySign = this.getPreferPolicySign();
        result = result * PRIME + ($preferPolicySign == null ? 43 : $preferPolicySign.hashCode());
        final Object $taxTaxonomyCode = this.getTaxTaxonomyCode();
        result = result * PRIME + ($taxTaxonomyCode == null ? 43 : $taxTaxonomyCode.hashCode());
        final Object $taxRate = this.getTaxrate();
        result = result * PRIME + ($taxRate == null ? 43 : $taxRate.hashCode());
        final Object $zeroTaxSign = this.getZeroTaxSign();
        result = result * PRIME + ($zeroTaxSign == null ? 43 : $zeroTaxSign.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "InvoiceGoodsInfo(billNumber=" + this.getBillNumber() + ", goodsCost=" + this.getGoodsCost() + ", goodsName=" + this.getGoodsName() + ", goodsNum=" + this.getGoodsNum() + ", goodsPrice=" + this.getGoodsPrice() + ", goodsPriceWithTax=" + this.getGoodsPriceWithTax() + ", goodsSpecification=" + this.getGoodsSpecification() + ", goodsSum=" + this.getGoodsSum() + ", goodsUnit=" + this.getGoodsUnit() + ", goodsVat=" + this.getGoodsVat() + ", invRowType=" + this.getInvRowType() + ", preferPolicyName=" + this.getPreferPolicyName() + ", preferPolicySign=" + this.getPreferPolicySign() + ", taxTaxonomyCode=" + this.getTaxTaxonomyCode() + ", taxRate=" + this.getTaxrate() + ", zeroTaxSign=" + this.getZeroTaxSign() + ")";
    }
}
