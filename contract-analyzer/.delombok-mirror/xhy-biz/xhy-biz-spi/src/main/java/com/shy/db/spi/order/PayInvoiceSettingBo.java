package com.shy.db.spi.order;

import java.math.BigDecimal;

/**
 * 支付发票设置投影 BO —— 供 signup 域经 {@link PayInvoiceSettingSpi} 读取发票折扣设置（替代 ZpPayInvoiceSetting 实体）。
 */
public class PayInvoiceSettingBo {
    /**
     * 公司折扣
     */
    private BigDecimal companyDiscount;
    /**
     * 折扣公司名单
     */
    private String companyDiscountCompanies;

    public PayInvoiceSettingBo() {
    }

    /**
     * 公司折扣
     */
    public BigDecimal getCompanyDiscount() {
        return this.companyDiscount;
    }

    /**
     * 折扣公司名单
     */
    public String getCompanyDiscountCompanies() {
        return this.companyDiscountCompanies;
    }

    /**
     * 公司折扣
     */
    public void setCompanyDiscount(final BigDecimal companyDiscount) {
        this.companyDiscount = companyDiscount;
    }

    /**
     * 折扣公司名单
     */
    public void setCompanyDiscountCompanies(final String companyDiscountCompanies) {
        this.companyDiscountCompanies = companyDiscountCompanies;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PayInvoiceSettingBo)) return false;
        final PayInvoiceSettingBo other = (PayInvoiceSettingBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$companyDiscount = this.getCompanyDiscount();
        final Object other$companyDiscount = other.getCompanyDiscount();
        if (this$companyDiscount == null ? other$companyDiscount != null : !this$companyDiscount.equals(other$companyDiscount)) return false;
        final Object this$companyDiscountCompanies = this.getCompanyDiscountCompanies();
        final Object other$companyDiscountCompanies = other.getCompanyDiscountCompanies();
        if (this$companyDiscountCompanies == null ? other$companyDiscountCompanies != null : !this$companyDiscountCompanies.equals(other$companyDiscountCompanies)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PayInvoiceSettingBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $companyDiscount = this.getCompanyDiscount();
        result = result * PRIME + ($companyDiscount == null ? 43 : $companyDiscount.hashCode());
        final Object $companyDiscountCompanies = this.getCompanyDiscountCompanies();
        result = result * PRIME + ($companyDiscountCompanies == null ? 43 : $companyDiscountCompanies.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PayInvoiceSettingBo(companyDiscount=" + this.getCompanyDiscount() + ", companyDiscountCompanies=" + this.getCompanyDiscountCompanies() + ")";
    }
}
