package com.shy.db.vo;

import com.shy.db.entity.ZpCertPermitLevel;
import java.util.List;
import java.util.Map;

public class CertPermitLevelUpdateVo {
    private Integer certId;
    private Integer defaultPageId;
    private Integer multiType;
    Map<String, Integer> levelPage;

    public CertPermitLevelUpdateVo() {
    }

    public Integer getCertId() {
        return this.certId;
    }

    public Integer getDefaultPageId() {
        return this.defaultPageId;
    }

    public Integer getMultiType() {
        return this.multiType;
    }

    public Map<String, Integer> getLevelPage() {
        return this.levelPage;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setDefaultPageId(final Integer defaultPageId) {
        this.defaultPageId = defaultPageId;
    }

    public void setMultiType(final Integer multiType) {
        this.multiType = multiType;
    }

    public void setLevelPage(final Map<String, Integer> levelPage) {
        this.levelPage = levelPage;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertPermitLevelUpdateVo)) return false;
        final CertPermitLevelUpdateVo other = (CertPermitLevelUpdateVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$defaultPageId = this.getDefaultPageId();
        final Object other$defaultPageId = other.getDefaultPageId();
        if (this$defaultPageId == null ? other$defaultPageId != null : !this$defaultPageId.equals(other$defaultPageId)) return false;
        final Object this$multiType = this.getMultiType();
        final Object other$multiType = other.getMultiType();
        if (this$multiType == null ? other$multiType != null : !this$multiType.equals(other$multiType)) return false;
        final Object this$levelPage = this.getLevelPage();
        final Object other$levelPage = other.getLevelPage();
        if (this$levelPage == null ? other$levelPage != null : !this$levelPage.equals(other$levelPage)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertPermitLevelUpdateVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $defaultPageId = this.getDefaultPageId();
        result = result * PRIME + ($defaultPageId == null ? 43 : $defaultPageId.hashCode());
        final Object $multiType = this.getMultiType();
        result = result * PRIME + ($multiType == null ? 43 : $multiType.hashCode());
        final Object $levelPage = this.getLevelPage();
        result = result * PRIME + ($levelPage == null ? 43 : $levelPage.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertPermitLevelUpdateVo(certId=" + this.getCertId() + ", defaultPageId=" + this.getDefaultPageId() + ", multiType=" + this.getMultiType() + ", levelPage=" + this.getLevelPage() + ")";
    }
}
