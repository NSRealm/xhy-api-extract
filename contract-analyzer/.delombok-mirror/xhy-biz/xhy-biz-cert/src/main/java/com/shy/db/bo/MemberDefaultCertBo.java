package com.shy.db.bo;

import java.io.Serializable;

public class MemberDefaultCertBo implements Serializable {
    private Integer defaultPersonalCert;
    private Integer defaultCompanyCert;
    private Integer defaultExpertCert;
    private static final long serialVersionUID = 1L;

    public MemberDefaultCertBo() {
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

    public void setDefaultPersonalCert(final Integer defaultPersonalCert) {
        this.defaultPersonalCert = defaultPersonalCert;
    }

    public void setDefaultCompanyCert(final Integer defaultCompanyCert) {
        this.defaultCompanyCert = defaultCompanyCert;
    }

    public void setDefaultExpertCert(final Integer defaultExpertCert) {
        this.defaultExpertCert = defaultExpertCert;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberDefaultCertBo)) return false;
        final MemberDefaultCertBo other = (MemberDefaultCertBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$defaultPersonalCert = this.getDefaultPersonalCert();
        final Object other$defaultPersonalCert = other.getDefaultPersonalCert();
        if (this$defaultPersonalCert == null ? other$defaultPersonalCert != null : !this$defaultPersonalCert.equals(other$defaultPersonalCert)) return false;
        final Object this$defaultCompanyCert = this.getDefaultCompanyCert();
        final Object other$defaultCompanyCert = other.getDefaultCompanyCert();
        if (this$defaultCompanyCert == null ? other$defaultCompanyCert != null : !this$defaultCompanyCert.equals(other$defaultCompanyCert)) return false;
        final Object this$defaultExpertCert = this.getDefaultExpertCert();
        final Object other$defaultExpertCert = other.getDefaultExpertCert();
        if (this$defaultExpertCert == null ? other$defaultExpertCert != null : !this$defaultExpertCert.equals(other$defaultExpertCert)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberDefaultCertBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $defaultPersonalCert = this.getDefaultPersonalCert();
        result = result * PRIME + ($defaultPersonalCert == null ? 43 : $defaultPersonalCert.hashCode());
        final Object $defaultCompanyCert = this.getDefaultCompanyCert();
        result = result * PRIME + ($defaultCompanyCert == null ? 43 : $defaultCompanyCert.hashCode());
        final Object $defaultExpertCert = this.getDefaultExpertCert();
        result = result * PRIME + ($defaultExpertCert == null ? 43 : $defaultExpertCert.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberDefaultCertBo(defaultPersonalCert=" + this.getDefaultPersonalCert() + ", defaultCompanyCert=" + this.getDefaultCompanyCert() + ", defaultExpertCert=" + this.getDefaultExpertCert() + ")";
    }
}
