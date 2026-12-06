package com.shy.common.dto;

import javax.persistence.Transient;

/**
 * @author lxl
 * @Description 证书等级信息
 * @createTime 2025年06月11日 10:42:00
 */
public class CertLevelInfo {
    private String certLevel;
    private String certName;
    private Boolean needUploadCert;

    public CertLevelInfo() {
    }

    public String getCertLevel() {
        return this.certLevel;
    }

    public String getCertName() {
        return this.certName;
    }

    public Boolean getNeedUploadCert() {
        return this.needUploadCert;
    }

    public void setCertLevel(final String certLevel) {
        this.certLevel = certLevel;
    }

    public void setCertName(final String certName) {
        this.certName = certName;
    }

    public void setNeedUploadCert(final Boolean needUploadCert) {
        this.needUploadCert = needUploadCert;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertLevelInfo)) return false;
        final CertLevelInfo other = (CertLevelInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$needUploadCert = this.getNeedUploadCert();
        final Object other$needUploadCert = other.getNeedUploadCert();
        if (this$needUploadCert == null ? other$needUploadCert != null : !this$needUploadCert.equals(other$needUploadCert)) return false;
        final Object this$certLevel = this.getCertLevel();
        final Object other$certLevel = other.getCertLevel();
        if (this$certLevel == null ? other$certLevel != null : !this$certLevel.equals(other$certLevel)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertLevelInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $needUploadCert = this.getNeedUploadCert();
        result = result * PRIME + ($needUploadCert == null ? 43 : $needUploadCert.hashCode());
        final Object $certLevel = this.getCertLevel();
        result = result * PRIME + ($certLevel == null ? 43 : $certLevel.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertLevelInfo(certLevel=" + this.getCertLevel() + ", certName=" + this.getCertName() + ", needUploadCert=" + this.getNeedUploadCert() + ")";
    }
}
