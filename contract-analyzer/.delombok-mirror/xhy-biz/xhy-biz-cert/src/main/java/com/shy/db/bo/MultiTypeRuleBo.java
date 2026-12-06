package com.shy.db.bo;

public class MultiTypeRuleBo {
    private Integer shId;
    private Integer certId;
    private Long permitLevelId;
    private Long memberCertId;

    public MultiTypeRuleBo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public Long getPermitLevelId() {
        return this.permitLevelId;
    }

    public Long getMemberCertId() {
        return this.memberCertId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setPermitLevelId(final Long permitLevelId) {
        this.permitLevelId = permitLevelId;
    }

    public void setMemberCertId(final Long memberCertId) {
        this.memberCertId = memberCertId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MultiTypeRuleBo)) return false;
        final MultiTypeRuleBo other = (MultiTypeRuleBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$permitLevelId = this.getPermitLevelId();
        final Object other$permitLevelId = other.getPermitLevelId();
        if (this$permitLevelId == null ? other$permitLevelId != null : !this$permitLevelId.equals(other$permitLevelId)) return false;
        final Object this$memberCertId = this.getMemberCertId();
        final Object other$memberCertId = other.getMemberCertId();
        if (this$memberCertId == null ? other$memberCertId != null : !this$memberCertId.equals(other$memberCertId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MultiTypeRuleBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $permitLevelId = this.getPermitLevelId();
        result = result * PRIME + ($permitLevelId == null ? 43 : $permitLevelId.hashCode());
        final Object $memberCertId = this.getMemberCertId();
        result = result * PRIME + ($memberCertId == null ? 43 : $memberCertId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MultiTypeRuleBo(shId=" + this.getShId() + ", certId=" + this.getCertId() + ", permitLevelId=" + this.getPermitLevelId() + ", memberCertId=" + this.getMemberCertId() + ")";
    }
}
