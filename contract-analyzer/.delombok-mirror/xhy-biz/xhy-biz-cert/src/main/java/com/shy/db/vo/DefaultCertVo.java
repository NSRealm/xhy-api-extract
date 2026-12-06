package com.shy.db.vo;

import com.shy.common.dto.TenantShIdBody;

public class DefaultCertVo implements TenantShIdBody {
    private Integer shId;
    private Integer defaultPersonalCert;
    private Integer defaultCompanyCert;
    private Integer defaultExpertCert;
    private Integer defaultOfferCert;
    private Integer defaultClassHourCert;
    private String defaultPersonalCertName;
    private String defaultCompanyCertName;
    private String defaultExpertCertName;
    private String defaultOfferCertName;
    private String defaultClassHourCertName;
    private Boolean oweFeeDisplay;
    private Boolean expiredAutoOffline;

    public DefaultCertVo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getDefaultPersonalCert() {
        return this.defaultPersonalCert;
    }

    public Integer getDefaultCompanyCert() {
        return this.defaultCompanyCert;
    }

    public Integer getDefaultExpertCert() {
        return this.defaultExpertCert;
    }

    public Integer getDefaultOfferCert() {
        return this.defaultOfferCert;
    }

    public Integer getDefaultClassHourCert() {
        return this.defaultClassHourCert;
    }

    public String getDefaultPersonalCertName() {
        return this.defaultPersonalCertName;
    }

    public String getDefaultCompanyCertName() {
        return this.defaultCompanyCertName;
    }

    public String getDefaultExpertCertName() {
        return this.defaultExpertCertName;
    }

    public String getDefaultOfferCertName() {
        return this.defaultOfferCertName;
    }

    public String getDefaultClassHourCertName() {
        return this.defaultClassHourCertName;
    }

    public Boolean getOweFeeDisplay() {
        return this.oweFeeDisplay;
    }

    public Boolean getExpiredAutoOffline() {
        return this.expiredAutoOffline;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setDefaultPersonalCert(final Integer defaultPersonalCert) {
        this.defaultPersonalCert = defaultPersonalCert;
    }

    public void setDefaultCompanyCert(final Integer defaultCompanyCert) {
        this.defaultCompanyCert = defaultCompanyCert;
    }

    public void setDefaultExpertCert(final Integer defaultExpertCert) {
        this.defaultExpertCert = defaultExpertCert;
    }

    public void setDefaultOfferCert(final Integer defaultOfferCert) {
        this.defaultOfferCert = defaultOfferCert;
    }

    public void setDefaultClassHourCert(final Integer defaultClassHourCert) {
        this.defaultClassHourCert = defaultClassHourCert;
    }

    public void setDefaultPersonalCertName(final String defaultPersonalCertName) {
        this.defaultPersonalCertName = defaultPersonalCertName;
    }

    public void setDefaultCompanyCertName(final String defaultCompanyCertName) {
        this.defaultCompanyCertName = defaultCompanyCertName;
    }

    public void setDefaultExpertCertName(final String defaultExpertCertName) {
        this.defaultExpertCertName = defaultExpertCertName;
    }

    public void setDefaultOfferCertName(final String defaultOfferCertName) {
        this.defaultOfferCertName = defaultOfferCertName;
    }

    public void setDefaultClassHourCertName(final String defaultClassHourCertName) {
        this.defaultClassHourCertName = defaultClassHourCertName;
    }

    public void setOweFeeDisplay(final Boolean oweFeeDisplay) {
        this.oweFeeDisplay = oweFeeDisplay;
    }

    public void setExpiredAutoOffline(final Boolean expiredAutoOffline) {
        this.expiredAutoOffline = expiredAutoOffline;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DefaultCertVo)) return false;
        final DefaultCertVo other = (DefaultCertVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$defaultPersonalCert = this.getDefaultPersonalCert();
        final Object other$defaultPersonalCert = other.getDefaultPersonalCert();
        if (this$defaultPersonalCert == null ? other$defaultPersonalCert != null : !this$defaultPersonalCert.equals(other$defaultPersonalCert)) return false;
        final Object this$defaultCompanyCert = this.getDefaultCompanyCert();
        final Object other$defaultCompanyCert = other.getDefaultCompanyCert();
        if (this$defaultCompanyCert == null ? other$defaultCompanyCert != null : !this$defaultCompanyCert.equals(other$defaultCompanyCert)) return false;
        final Object this$defaultExpertCert = this.getDefaultExpertCert();
        final Object other$defaultExpertCert = other.getDefaultExpertCert();
        if (this$defaultExpertCert == null ? other$defaultExpertCert != null : !this$defaultExpertCert.equals(other$defaultExpertCert)) return false;
        final Object this$defaultOfferCert = this.getDefaultOfferCert();
        final Object other$defaultOfferCert = other.getDefaultOfferCert();
        if (this$defaultOfferCert == null ? other$defaultOfferCert != null : !this$defaultOfferCert.equals(other$defaultOfferCert)) return false;
        final Object this$defaultClassHourCert = this.getDefaultClassHourCert();
        final Object other$defaultClassHourCert = other.getDefaultClassHourCert();
        if (this$defaultClassHourCert == null ? other$defaultClassHourCert != null : !this$defaultClassHourCert.equals(other$defaultClassHourCert)) return false;
        final Object this$oweFeeDisplay = this.getOweFeeDisplay();
        final Object other$oweFeeDisplay = other.getOweFeeDisplay();
        if (this$oweFeeDisplay == null ? other$oweFeeDisplay != null : !this$oweFeeDisplay.equals(other$oweFeeDisplay)) return false;
        final Object this$expiredAutoOffline = this.getExpiredAutoOffline();
        final Object other$expiredAutoOffline = other.getExpiredAutoOffline();
        if (this$expiredAutoOffline == null ? other$expiredAutoOffline != null : !this$expiredAutoOffline.equals(other$expiredAutoOffline)) return false;
        final Object this$defaultPersonalCertName = this.getDefaultPersonalCertName();
        final Object other$defaultPersonalCertName = other.getDefaultPersonalCertName();
        if (this$defaultPersonalCertName == null ? other$defaultPersonalCertName != null : !this$defaultPersonalCertName.equals(other$defaultPersonalCertName)) return false;
        final Object this$defaultCompanyCertName = this.getDefaultCompanyCertName();
        final Object other$defaultCompanyCertName = other.getDefaultCompanyCertName();
        if (this$defaultCompanyCertName == null ? other$defaultCompanyCertName != null : !this$defaultCompanyCertName.equals(other$defaultCompanyCertName)) return false;
        final Object this$defaultExpertCertName = this.getDefaultExpertCertName();
        final Object other$defaultExpertCertName = other.getDefaultExpertCertName();
        if (this$defaultExpertCertName == null ? other$defaultExpertCertName != null : !this$defaultExpertCertName.equals(other$defaultExpertCertName)) return false;
        final Object this$defaultOfferCertName = this.getDefaultOfferCertName();
        final Object other$defaultOfferCertName = other.getDefaultOfferCertName();
        if (this$defaultOfferCertName == null ? other$defaultOfferCertName != null : !this$defaultOfferCertName.equals(other$defaultOfferCertName)) return false;
        final Object this$defaultClassHourCertName = this.getDefaultClassHourCertName();
        final Object other$defaultClassHourCertName = other.getDefaultClassHourCertName();
        if (this$defaultClassHourCertName == null ? other$defaultClassHourCertName != null : !this$defaultClassHourCertName.equals(other$defaultClassHourCertName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DefaultCertVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $defaultPersonalCert = this.getDefaultPersonalCert();
        result = result * PRIME + ($defaultPersonalCert == null ? 43 : $defaultPersonalCert.hashCode());
        final Object $defaultCompanyCert = this.getDefaultCompanyCert();
        result = result * PRIME + ($defaultCompanyCert == null ? 43 : $defaultCompanyCert.hashCode());
        final Object $defaultExpertCert = this.getDefaultExpertCert();
        result = result * PRIME + ($defaultExpertCert == null ? 43 : $defaultExpertCert.hashCode());
        final Object $defaultOfferCert = this.getDefaultOfferCert();
        result = result * PRIME + ($defaultOfferCert == null ? 43 : $defaultOfferCert.hashCode());
        final Object $defaultClassHourCert = this.getDefaultClassHourCert();
        result = result * PRIME + ($defaultClassHourCert == null ? 43 : $defaultClassHourCert.hashCode());
        final Object $oweFeeDisplay = this.getOweFeeDisplay();
        result = result * PRIME + ($oweFeeDisplay == null ? 43 : $oweFeeDisplay.hashCode());
        final Object $expiredAutoOffline = this.getExpiredAutoOffline();
        result = result * PRIME + ($expiredAutoOffline == null ? 43 : $expiredAutoOffline.hashCode());
        final Object $defaultPersonalCertName = this.getDefaultPersonalCertName();
        result = result * PRIME + ($defaultPersonalCertName == null ? 43 : $defaultPersonalCertName.hashCode());
        final Object $defaultCompanyCertName = this.getDefaultCompanyCertName();
        result = result * PRIME + ($defaultCompanyCertName == null ? 43 : $defaultCompanyCertName.hashCode());
        final Object $defaultExpertCertName = this.getDefaultExpertCertName();
        result = result * PRIME + ($defaultExpertCertName == null ? 43 : $defaultExpertCertName.hashCode());
        final Object $defaultOfferCertName = this.getDefaultOfferCertName();
        result = result * PRIME + ($defaultOfferCertName == null ? 43 : $defaultOfferCertName.hashCode());
        final Object $defaultClassHourCertName = this.getDefaultClassHourCertName();
        result = result * PRIME + ($defaultClassHourCertName == null ? 43 : $defaultClassHourCertName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DefaultCertVo(shId=" + this.getShId() + ", defaultPersonalCert=" + this.getDefaultPersonalCert() + ", defaultCompanyCert=" + this.getDefaultCompanyCert() + ", defaultExpertCert=" + this.getDefaultExpertCert() + ", defaultOfferCert=" + this.getDefaultOfferCert() + ", defaultClassHourCert=" + this.getDefaultClassHourCert() + ", defaultPersonalCertName=" + this.getDefaultPersonalCertName() + ", defaultCompanyCertName=" + this.getDefaultCompanyCertName() + ", defaultExpertCertName=" + this.getDefaultExpertCertName() + ", defaultOfferCertName=" + this.getDefaultOfferCertName() + ", defaultClassHourCertName=" + this.getDefaultClassHourCertName() + ", oweFeeDisplay=" + this.getOweFeeDisplay() + ", expiredAutoOffline=" + this.getExpiredAutoOffline() + ")";
    }
}
