package com.shy.common.bo;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class MemberFeePriceConfig {
    public static final BigDecimal MAX_PRICE = new BigDecimal("1000000.00");
    public static final int PRICING_VERSION_V2 = 2;
    public static final String TERM_TYPE_YEAR = "YEAR";
    public static final String TERM_TYPE_LIFETIME = "LIFETIME";
    public static final String OPTION_KEY_LIFETIME = "LIFETIME";
    public static final String PRICE_SOURCE_ANNUAL_STANDARD = "memberFeeAnnualStandardPrice";
    public static final String PRICE_SOURCE_APPLY = "applyPrice";
    public static final String PRICE_SOURCE_LIFETIME = "lifetimePrice";
    private Integer pricingVersion;
    private BigDecimal applyPrice;
    private BigDecimal year1Price;
    private BigDecimal year2Price;
    private BigDecimal year3Price;
    private BigDecimal year4Price;
    private BigDecimal year5Price;
    private BigDecimal lifetimePrice;

    public BigDecimal getPrice(Integer payYear, boolean memberApply) {
        if (payYear == null) {
            return null;
        }
        if (memberApply && payYear == 1) {
            return applyPrice;
        }
        switch (payYear) {
        case 1: 
            return year1Price;
        case 2: 
            return year2Price;
        case 3: 
            return year3Price;
        case 4: 
            return year4Price;
        case 5: 
            return year5Price;
        default: 
            return null;
        }
    }

    public List<BigDecimal> configuredPrices() {
        return Arrays.asList(applyPrice, year1Price, year2Price, year3Price, year4Price, year5Price, lifetimePrice);
    }

    public static String yearOptionKey(Integer payYear) {
        return "YEAR_" + payYear;
    }

    public static String yearPriceSource(Integer payYear) {
        return "year" + payYear + "Price";
    }


    public static class PriceOption {
        private String optionKey;
        private String termType;
        private Integer payYear;
        private BigDecimal amount;
        private Boolean isDefault;
        private String priceSource;

        public PriceOption() {
        }

        public String getOptionKey() {
            return this.optionKey;
        }

        public String getTermType() {
            return this.termType;
        }

        public Integer getPayYear() {
            return this.payYear;
        }

        public BigDecimal getAmount() {
            return this.amount;
        }

        public Boolean getIsDefault() {
            return this.isDefault;
        }

        public String getPriceSource() {
            return this.priceSource;
        }

        public void setOptionKey(final String optionKey) {
            this.optionKey = optionKey;
        }

        public void setTermType(final String termType) {
            this.termType = termType;
        }

        public void setPayYear(final Integer payYear) {
            this.payYear = payYear;
        }

        public void setAmount(final BigDecimal amount) {
            this.amount = amount;
        }

        public void setIsDefault(final Boolean isDefault) {
            this.isDefault = isDefault;
        }

        public void setPriceSource(final String priceSource) {
            this.priceSource = priceSource;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof MemberFeePriceConfig.PriceOption)) return false;
            final MemberFeePriceConfig.PriceOption other = (MemberFeePriceConfig.PriceOption) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$payYear = this.getPayYear();
            final Object other$payYear = other.getPayYear();
            if (this$payYear == null ? other$payYear != null : !this$payYear.equals(other$payYear)) return false;
            final Object this$isDefault = this.getIsDefault();
            final Object other$isDefault = other.getIsDefault();
            if (this$isDefault == null ? other$isDefault != null : !this$isDefault.equals(other$isDefault)) return false;
            final Object this$optionKey = this.getOptionKey();
            final Object other$optionKey = other.getOptionKey();
            if (this$optionKey == null ? other$optionKey != null : !this$optionKey.equals(other$optionKey)) return false;
            final Object this$termType = this.getTermType();
            final Object other$termType = other.getTermType();
            if (this$termType == null ? other$termType != null : !this$termType.equals(other$termType)) return false;
            final Object this$amount = this.getAmount();
            final Object other$amount = other.getAmount();
            if (this$amount == null ? other$amount != null : !this$amount.equals(other$amount)) return false;
            final Object this$priceSource = this.getPriceSource();
            final Object other$priceSource = other.getPriceSource();
            if (this$priceSource == null ? other$priceSource != null : !this$priceSource.equals(other$priceSource)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof MemberFeePriceConfig.PriceOption;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $payYear = this.getPayYear();
            result = result * PRIME + ($payYear == null ? 43 : $payYear.hashCode());
            final Object $isDefault = this.getIsDefault();
            result = result * PRIME + ($isDefault == null ? 43 : $isDefault.hashCode());
            final Object $optionKey = this.getOptionKey();
            result = result * PRIME + ($optionKey == null ? 43 : $optionKey.hashCode());
            final Object $termType = this.getTermType();
            result = result * PRIME + ($termType == null ? 43 : $termType.hashCode());
            final Object $amount = this.getAmount();
            result = result * PRIME + ($amount == null ? 43 : $amount.hashCode());
            final Object $priceSource = this.getPriceSource();
            result = result * PRIME + ($priceSource == null ? 43 : $priceSource.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "MemberFeePriceConfig.PriceOption(optionKey=" + this.getOptionKey() + ", termType=" + this.getTermType() + ", payYear=" + this.getPayYear() + ", amount=" + this.getAmount() + ", isDefault=" + this.getIsDefault() + ", priceSource=" + this.getPriceSource() + ")";
        }
    }

    public MemberFeePriceConfig() {
    }

    public Integer getPricingVersion() {
        return this.pricingVersion;
    }

    public BigDecimal getApplyPrice() {
        return this.applyPrice;
    }

    public BigDecimal getYear1Price() {
        return this.year1Price;
    }

    public BigDecimal getYear2Price() {
        return this.year2Price;
    }

    public BigDecimal getYear3Price() {
        return this.year3Price;
    }

    public BigDecimal getYear4Price() {
        return this.year4Price;
    }

    public BigDecimal getYear5Price() {
        return this.year5Price;
    }

    public BigDecimal getLifetimePrice() {
        return this.lifetimePrice;
    }

    public void setPricingVersion(final Integer pricingVersion) {
        this.pricingVersion = pricingVersion;
    }

    public void setApplyPrice(final BigDecimal applyPrice) {
        this.applyPrice = applyPrice;
    }

    public void setYear1Price(final BigDecimal year1Price) {
        this.year1Price = year1Price;
    }

    public void setYear2Price(final BigDecimal year2Price) {
        this.year2Price = year2Price;
    }

    public void setYear3Price(final BigDecimal year3Price) {
        this.year3Price = year3Price;
    }

    public void setYear4Price(final BigDecimal year4Price) {
        this.year4Price = year4Price;
    }

    public void setYear5Price(final BigDecimal year5Price) {
        this.year5Price = year5Price;
    }

    public void setLifetimePrice(final BigDecimal lifetimePrice) {
        this.lifetimePrice = lifetimePrice;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberFeePriceConfig)) return false;
        final MemberFeePriceConfig other = (MemberFeePriceConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$pricingVersion = this.getPricingVersion();
        final Object other$pricingVersion = other.getPricingVersion();
        if (this$pricingVersion == null ? other$pricingVersion != null : !this$pricingVersion.equals(other$pricingVersion)) return false;
        final Object this$applyPrice = this.getApplyPrice();
        final Object other$applyPrice = other.getApplyPrice();
        if (this$applyPrice == null ? other$applyPrice != null : !this$applyPrice.equals(other$applyPrice)) return false;
        final Object this$year1Price = this.getYear1Price();
        final Object other$year1Price = other.getYear1Price();
        if (this$year1Price == null ? other$year1Price != null : !this$year1Price.equals(other$year1Price)) return false;
        final Object this$year2Price = this.getYear2Price();
        final Object other$year2Price = other.getYear2Price();
        if (this$year2Price == null ? other$year2Price != null : !this$year2Price.equals(other$year2Price)) return false;
        final Object this$year3Price = this.getYear3Price();
        final Object other$year3Price = other.getYear3Price();
        if (this$year3Price == null ? other$year3Price != null : !this$year3Price.equals(other$year3Price)) return false;
        final Object this$year4Price = this.getYear4Price();
        final Object other$year4Price = other.getYear4Price();
        if (this$year4Price == null ? other$year4Price != null : !this$year4Price.equals(other$year4Price)) return false;
        final Object this$year5Price = this.getYear5Price();
        final Object other$year5Price = other.getYear5Price();
        if (this$year5Price == null ? other$year5Price != null : !this$year5Price.equals(other$year5Price)) return false;
        final Object this$lifetimePrice = this.getLifetimePrice();
        final Object other$lifetimePrice = other.getLifetimePrice();
        if (this$lifetimePrice == null ? other$lifetimePrice != null : !this$lifetimePrice.equals(other$lifetimePrice)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberFeePriceConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $pricingVersion = this.getPricingVersion();
        result = result * PRIME + ($pricingVersion == null ? 43 : $pricingVersion.hashCode());
        final Object $applyPrice = this.getApplyPrice();
        result = result * PRIME + ($applyPrice == null ? 43 : $applyPrice.hashCode());
        final Object $year1Price = this.getYear1Price();
        result = result * PRIME + ($year1Price == null ? 43 : $year1Price.hashCode());
        final Object $year2Price = this.getYear2Price();
        result = result * PRIME + ($year2Price == null ? 43 : $year2Price.hashCode());
        final Object $year3Price = this.getYear3Price();
        result = result * PRIME + ($year3Price == null ? 43 : $year3Price.hashCode());
        final Object $year4Price = this.getYear4Price();
        result = result * PRIME + ($year4Price == null ? 43 : $year4Price.hashCode());
        final Object $year5Price = this.getYear5Price();
        result = result * PRIME + ($year5Price == null ? 43 : $year5Price.hashCode());
        final Object $lifetimePrice = this.getLifetimePrice();
        result = result * PRIME + ($lifetimePrice == null ? 43 : $lifetimePrice.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberFeePriceConfig(pricingVersion=" + this.getPricingVersion() + ", applyPrice=" + this.getApplyPrice() + ", year1Price=" + this.getYear1Price() + ", year2Price=" + this.getYear2Price() + ", year3Price=" + this.getYear3Price() + ", year4Price=" + this.getYear4Price() + ", year5Price=" + this.getYear5Price() + ", lifetimePrice=" + this.getLifetimePrice() + ")";
    }
}
