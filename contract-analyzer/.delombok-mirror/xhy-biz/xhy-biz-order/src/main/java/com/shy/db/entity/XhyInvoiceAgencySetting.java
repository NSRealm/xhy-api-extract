package com.shy.db.entity;

import com.shy.db.eleInvoice.dto.pst.TaxBureauRegionEnum;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Table(name = "`xhy_invoice_agency_setting`")
public class XhyInvoiceAgencySetting implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    @NotNull(message = "shId can\'t be null!")
    private Integer shId;
    /**
     * 购方名称
     */
    @Column(name = "`buyer_name`")
    @NotBlank(message = "购方名称不能为空!")
    private String buyerName;
    /**
     * 购方税号
     */
    @Column(name = "`buyer_tax_no`")
    @NotBlank(message = "购方税号不能为空!")
    private String buyerTaxNo;
    /**
     * 税收分类编码
     */
    @Column(name = "`tax_type_no`")
    @NotBlank(message = "税收分类编码不能为空!")
    private String taxTypeNo;
    /**
     * 电子税务局地区
     */
    @Column(name = "`tax_bureau`")
    @NotBlank(message = "电子税务局所在地区不能为空!")
    private String taxBureau;
    /**
     * 开票项目别名
     */
    @Column(name = "`item_alias`")
    private String ItemAlias;
    /**
     * 税率
     */
    @Column(name = "`tax_rate`")
    @NotNull(message = "税率不能为空!")
    private Integer taxRate;
    /**
     * 税收发生地，对应省市区
     */
    @Column(name = "`tax_region`")
    @NotNull(message = "税收发生地不能为空!")
    private String taxRegion;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public String taxBureauCode() {
        return TaxBureauRegionEnum.getCodeByName(taxBureau);
    }

    public XhyInvoiceAgencySetting() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 购方名称
     */
    public String getBuyerName() {
        return this.buyerName;
    }

    /**
     * 购方税号
     */
    public String getBuyerTaxNo() {
        return this.buyerTaxNo;
    }

    /**
     * 税收分类编码
     */
    public String getTaxTypeNo() {
        return this.taxTypeNo;
    }

    /**
     * 电子税务局地区
     */
    public String getTaxBureau() {
        return this.taxBureau;
    }

    /**
     * 开票项目别名
     */
    public String getItemAlias() {
        return this.ItemAlias;
    }

    /**
     * 税率
     */
    public Integer getTaxRate() {
        return this.taxRate;
    }

    /**
     * 税收发生地，对应省市区
     */
    public String getTaxRegion() {
        return this.taxRegion;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 购方名称
     */
    public void setBuyerName(final String buyerName) {
        this.buyerName = buyerName;
    }

    /**
     * 购方税号
     */
    public void setBuyerTaxNo(final String buyerTaxNo) {
        this.buyerTaxNo = buyerTaxNo;
    }

    /**
     * 税收分类编码
     */
    public void setTaxTypeNo(final String taxTypeNo) {
        this.taxTypeNo = taxTypeNo;
    }

    /**
     * 电子税务局地区
     */
    public void setTaxBureau(final String taxBureau) {
        this.taxBureau = taxBureau;
    }

    /**
     * 开票项目别名
     */
    public void setItemAlias(final String ItemAlias) {
        this.ItemAlias = ItemAlias;
    }

    /**
     * 税率
     */
    public void setTaxRate(final Integer taxRate) {
        this.taxRate = taxRate;
    }

    /**
     * 税收发生地，对应省市区
     */
    public void setTaxRegion(final String taxRegion) {
        this.taxRegion = taxRegion;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyInvoiceAgencySetting)) return false;
        final XhyInvoiceAgencySetting other = (XhyInvoiceAgencySetting) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$taxRate = this.getTaxRate();
        final Object other$taxRate = other.getTaxRate();
        if (this$taxRate == null ? other$taxRate != null : !this$taxRate.equals(other$taxRate)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$buyerName = this.getBuyerName();
        final Object other$buyerName = other.getBuyerName();
        if (this$buyerName == null ? other$buyerName != null : !this$buyerName.equals(other$buyerName)) return false;
        final Object this$buyerTaxNo = this.getBuyerTaxNo();
        final Object other$buyerTaxNo = other.getBuyerTaxNo();
        if (this$buyerTaxNo == null ? other$buyerTaxNo != null : !this$buyerTaxNo.equals(other$buyerTaxNo)) return false;
        final Object this$taxTypeNo = this.getTaxTypeNo();
        final Object other$taxTypeNo = other.getTaxTypeNo();
        if (this$taxTypeNo == null ? other$taxTypeNo != null : !this$taxTypeNo.equals(other$taxTypeNo)) return false;
        final Object this$taxBureau = this.getTaxBureau();
        final Object other$taxBureau = other.getTaxBureau();
        if (this$taxBureau == null ? other$taxBureau != null : !this$taxBureau.equals(other$taxBureau)) return false;
        final Object this$ItemAlias = this.getItemAlias();
        final Object other$ItemAlias = other.getItemAlias();
        if (this$ItemAlias == null ? other$ItemAlias != null : !this$ItemAlias.equals(other$ItemAlias)) return false;
        final Object this$taxRegion = this.getTaxRegion();
        final Object other$taxRegion = other.getTaxRegion();
        if (this$taxRegion == null ? other$taxRegion != null : !this$taxRegion.equals(other$taxRegion)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyInvoiceAgencySetting;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $taxRate = this.getTaxRate();
        result = result * PRIME + ($taxRate == null ? 43 : $taxRate.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $buyerName = this.getBuyerName();
        result = result * PRIME + ($buyerName == null ? 43 : $buyerName.hashCode());
        final Object $buyerTaxNo = this.getBuyerTaxNo();
        result = result * PRIME + ($buyerTaxNo == null ? 43 : $buyerTaxNo.hashCode());
        final Object $taxTypeNo = this.getTaxTypeNo();
        result = result * PRIME + ($taxTypeNo == null ? 43 : $taxTypeNo.hashCode());
        final Object $taxBureau = this.getTaxBureau();
        result = result * PRIME + ($taxBureau == null ? 43 : $taxBureau.hashCode());
        final Object $ItemAlias = this.getItemAlias();
        result = result * PRIME + ($ItemAlias == null ? 43 : $ItemAlias.hashCode());
        final Object $taxRegion = this.getTaxRegion();
        result = result * PRIME + ($taxRegion == null ? 43 : $taxRegion.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyInvoiceAgencySetting(id=" + this.getId() + ", shId=" + this.getShId() + ", buyerName=" + this.getBuyerName() + ", buyerTaxNo=" + this.getBuyerTaxNo() + ", taxTypeNo=" + this.getTaxTypeNo() + ", taxBureau=" + this.getTaxBureau() + ", ItemAlias=" + this.getItemAlias() + ", taxRate=" + this.getTaxRate() + ", taxRegion=" + this.getTaxRegion() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
