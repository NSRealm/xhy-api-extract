package com.info.entity.bo;

import com.info.entity.po.XhyWebDomainSite;
import org.springframework.stereotype.Component;

/**
 * @author 
 * @since 2025-05-07
 */
@Component
public class XhyWebDomainSiteBo extends XhyWebDomainSite {
    private String chamberName;
    private String logo;
    private Integer copySiteId;

    public XhyWebDomainSiteBo() {
    }

    public String getChamberName() {
        return this.chamberName;
    }

    public String getLogo() {
        return this.logo;
    }

    public Integer getCopySiteId() {
        return this.copySiteId;
    }

    public void setChamberName(final String chamberName) {
        this.chamberName = chamberName;
    }

    public void setLogo(final String logo) {
        this.logo = logo;
    }

    public void setCopySiteId(final Integer copySiteId) {
        this.copySiteId = copySiteId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyWebDomainSiteBo)) return false;
        final XhyWebDomainSiteBo other = (XhyWebDomainSiteBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$copySiteId = this.getCopySiteId();
        final Object other$copySiteId = other.getCopySiteId();
        if (this$copySiteId == null ? other$copySiteId != null : !this$copySiteId.equals(other$copySiteId)) return false;
        final Object this$chamberName = this.getChamberName();
        final Object other$chamberName = other.getChamberName();
        if (this$chamberName == null ? other$chamberName != null : !this$chamberName.equals(other$chamberName)) return false;
        final Object this$logo = this.getLogo();
        final Object other$logo = other.getLogo();
        if (this$logo == null ? other$logo != null : !this$logo.equals(other$logo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyWebDomainSiteBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $copySiteId = this.getCopySiteId();
        result = result * PRIME + ($copySiteId == null ? 43 : $copySiteId.hashCode());
        final Object $chamberName = this.getChamberName();
        result = result * PRIME + ($chamberName == null ? 43 : $chamberName.hashCode());
        final Object $logo = this.getLogo();
        result = result * PRIME + ($logo == null ? 43 : $logo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyWebDomainSiteBo(chamberName=" + this.getChamberName() + ", logo=" + this.getLogo() + ", copySiteId=" + this.getCopySiteId() + ")";
    }
}
