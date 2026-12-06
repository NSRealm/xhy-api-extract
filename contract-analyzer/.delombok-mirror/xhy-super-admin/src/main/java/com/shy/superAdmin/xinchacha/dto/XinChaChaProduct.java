package com.shy.superAdmin.xinchacha.dto;

public class XinChaChaProduct {
    private Integer productId;
    /**
     * 证书年限
     */
    private Integer productYear;
    /**
     * 如 DV 单域名、OV 通配符
     */
    private String productName;

    public XinChaChaProduct() {
    }

    public Integer getProductId() {
        return this.productId;
    }

    /**
     * 证书年限
     */
    public Integer getProductYear() {
        return this.productYear;
    }

    /**
     * 如 DV 单域名、OV 通配符
     */
    public String getProductName() {
        return this.productName;
    }

    public void setProductId(final Integer productId) {
        this.productId = productId;
    }

    /**
     * 证书年限
     */
    public void setProductYear(final Integer productYear) {
        this.productYear = productYear;
    }

    /**
     * 如 DV 单域名、OV 通配符
     */
    public void setProductName(final String productName) {
        this.productName = productName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XinChaChaProduct)) return false;
        final XinChaChaProduct other = (XinChaChaProduct) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$productId = this.getProductId();
        final Object other$productId = other.getProductId();
        if (this$productId == null ? other$productId != null : !this$productId.equals(other$productId)) return false;
        final Object this$productYear = this.getProductYear();
        final Object other$productYear = other.getProductYear();
        if (this$productYear == null ? other$productYear != null : !this$productYear.equals(other$productYear)) return false;
        final Object this$productName = this.getProductName();
        final Object other$productName = other.getProductName();
        if (this$productName == null ? other$productName != null : !this$productName.equals(other$productName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XinChaChaProduct;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $productId = this.getProductId();
        result = result * PRIME + ($productId == null ? 43 : $productId.hashCode());
        final Object $productYear = this.getProductYear();
        result = result * PRIME + ($productYear == null ? 43 : $productYear.hashCode());
        final Object $productName = this.getProductName();
        result = result * PRIME + ($productName == null ? 43 : $productName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XinChaChaProduct(productId=" + this.getProductId() + ", productYear=" + this.getProductYear() + ", productName=" + this.getProductName() + ")";
    }
}
