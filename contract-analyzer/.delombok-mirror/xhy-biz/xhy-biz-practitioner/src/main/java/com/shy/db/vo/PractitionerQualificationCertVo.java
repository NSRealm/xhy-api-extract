package com.shy.db.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;
import java.util.List;

/**
 * 从业主体（机构/人员）自动关联的资格证书展示对象。
 */
public class PractitionerQualificationCertVo {
    private Long mcId;
    private Integer certId;
    private String certName;
    private String certImg;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date awardTime;
    /**
     * 证书展示字段（不含 certImg）
     */
    private List<PractitionerCertDisplayFieldVo> displayFields;

    public PractitionerQualificationCertVo() {
    }

    public Long getMcId() {
        return this.mcId;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public String getCertName() {
        return this.certName;
    }

    public String getCertImg() {
        return this.certImg;
    }

    public Date getAwardTime() {
        return this.awardTime;
    }

    /**
     * 证书展示字段（不含 certImg）
     */
    public List<PractitionerCertDisplayFieldVo> getDisplayFields() {
        return this.displayFields;
    }

    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setCertName(final String certName) {
        this.certName = certName;
    }

    public void setCertImg(final String certImg) {
        this.certImg = certImg;
    }

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    public void setAwardTime(final Date awardTime) {
        this.awardTime = awardTime;
    }

    /**
     * 证书展示字段（不含 certImg）
     */
    public void setDisplayFields(final List<PractitionerCertDisplayFieldVo> displayFields) {
        this.displayFields = displayFields;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PractitionerQualificationCertVo)) return false;
        final PractitionerQualificationCertVo other = (PractitionerQualificationCertVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        final Object this$certImg = this.getCertImg();
        final Object other$certImg = other.getCertImg();
        if (this$certImg == null ? other$certImg != null : !this$certImg.equals(other$certImg)) return false;
        final Object this$awardTime = this.getAwardTime();
        final Object other$awardTime = other.getAwardTime();
        if (this$awardTime == null ? other$awardTime != null : !this$awardTime.equals(other$awardTime)) return false;
        final Object this$displayFields = this.getDisplayFields();
        final Object other$displayFields = other.getDisplayFields();
        if (this$displayFields == null ? other$displayFields != null : !this$displayFields.equals(other$displayFields)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PractitionerQualificationCertVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        final Object $certImg = this.getCertImg();
        result = result * PRIME + ($certImg == null ? 43 : $certImg.hashCode());
        final Object $awardTime = this.getAwardTime();
        result = result * PRIME + ($awardTime == null ? 43 : $awardTime.hashCode());
        final Object $displayFields = this.getDisplayFields();
        result = result * PRIME + ($displayFields == null ? 43 : $displayFields.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PractitionerQualificationCertVo(mcId=" + this.getMcId() + ", certId=" + this.getCertId() + ", certName=" + this.getCertName() + ", certImg=" + this.getCertImg() + ", awardTime=" + this.getAwardTime() + ", displayFields=" + this.getDisplayFields() + ")";
    }
}
