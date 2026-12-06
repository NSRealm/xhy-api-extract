package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;

@Table(name = "`zp_company_content`")
public class ZpCompanyContent implements Serializable {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 企业简介
     */
    @Column(name = "`company_brief`")
    private String companyBrief;
    /**
     * 企业宣传资料
     */
    @Column(name = "`publicity_material`")
    private String publicityMaterial;
    /**
     * 公司产品介绍，用于名片
     */
    @Column(name = "`company_product`")
    private String companyProduct;
    private static final long serialVersionUID = 1L;

    public ZpCompanyContent() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 企业简介
     */
    public String getCompanyBrief() {
        return this.companyBrief;
    }

    /**
     * 企业宣传资料
     */
    public String getPublicityMaterial() {
        return this.publicityMaterial;
    }

    /**
     * 公司产品介绍，用于名片
     */
    public String getCompanyProduct() {
        return this.companyProduct;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 企业简介
     */
    public void setCompanyBrief(final String companyBrief) {
        this.companyBrief = companyBrief;
    }

    /**
     * 企业宣传资料
     */
    public void setPublicityMaterial(final String publicityMaterial) {
        this.publicityMaterial = publicityMaterial;
    }

    /**
     * 公司产品介绍，用于名片
     */
    public void setCompanyProduct(final String companyProduct) {
        this.companyProduct = companyProduct;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpCompanyContent)) return false;
        final ZpCompanyContent other = (ZpCompanyContent) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$companyBrief = this.getCompanyBrief();
        final Object other$companyBrief = other.getCompanyBrief();
        if (this$companyBrief == null ? other$companyBrief != null : !this$companyBrief.equals(other$companyBrief)) return false;
        final Object this$publicityMaterial = this.getPublicityMaterial();
        final Object other$publicityMaterial = other.getPublicityMaterial();
        if (this$publicityMaterial == null ? other$publicityMaterial != null : !this$publicityMaterial.equals(other$publicityMaterial)) return false;
        final Object this$companyProduct = this.getCompanyProduct();
        final Object other$companyProduct = other.getCompanyProduct();
        if (this$companyProduct == null ? other$companyProduct != null : !this$companyProduct.equals(other$companyProduct)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpCompanyContent;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $companyBrief = this.getCompanyBrief();
        result = result * PRIME + ($companyBrief == null ? 43 : $companyBrief.hashCode());
        final Object $publicityMaterial = this.getPublicityMaterial();
        result = result * PRIME + ($publicityMaterial == null ? 43 : $publicityMaterial.hashCode());
        final Object $companyProduct = this.getCompanyProduct();
        result = result * PRIME + ($companyProduct == null ? 43 : $companyProduct.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpCompanyContent(id=" + this.getId() + ", shId=" + this.getShId() + ", deleted=" + this.getDeleted() + ", companyBrief=" + this.getCompanyBrief() + ", publicityMaterial=" + this.getPublicityMaterial() + ", companyProduct=" + this.getCompanyProduct() + ")";
    }
}
