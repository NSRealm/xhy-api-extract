package com.shy.db.vo.setupAcceptance;

public class ChamberSetupAcceptanceProcessFlowsVo {
    private ChamberSetupAcceptanceProcessFlowVo personalMemberApply;
    private ChamberSetupAcceptanceProcessFlowVo companyMemberApply;
    private ChamberSetupAcceptanceProcessFlowVo memberOfferApply;
    private ChamberSetupAcceptanceProcessFlowVo articleSecret;

    public ChamberSetupAcceptanceProcessFlowsVo() {
    }

    public ChamberSetupAcceptanceProcessFlowVo getPersonalMemberApply() {
        return this.personalMemberApply;
    }

    public ChamberSetupAcceptanceProcessFlowVo getCompanyMemberApply() {
        return this.companyMemberApply;
    }

    public ChamberSetupAcceptanceProcessFlowVo getMemberOfferApply() {
        return this.memberOfferApply;
    }

    public ChamberSetupAcceptanceProcessFlowVo getArticleSecret() {
        return this.articleSecret;
    }

    public void setPersonalMemberApply(final ChamberSetupAcceptanceProcessFlowVo personalMemberApply) {
        this.personalMemberApply = personalMemberApply;
    }

    public void setCompanyMemberApply(final ChamberSetupAcceptanceProcessFlowVo companyMemberApply) {
        this.companyMemberApply = companyMemberApply;
    }

    public void setMemberOfferApply(final ChamberSetupAcceptanceProcessFlowVo memberOfferApply) {
        this.memberOfferApply = memberOfferApply;
    }

    public void setArticleSecret(final ChamberSetupAcceptanceProcessFlowVo articleSecret) {
        this.articleSecret = articleSecret;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberSetupAcceptanceProcessFlowsVo)) return false;
        final ChamberSetupAcceptanceProcessFlowsVo other = (ChamberSetupAcceptanceProcessFlowsVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$personalMemberApply = this.getPersonalMemberApply();
        final Object other$personalMemberApply = other.getPersonalMemberApply();
        if (this$personalMemberApply == null ? other$personalMemberApply != null : !this$personalMemberApply.equals(other$personalMemberApply)) return false;
        final Object this$companyMemberApply = this.getCompanyMemberApply();
        final Object other$companyMemberApply = other.getCompanyMemberApply();
        if (this$companyMemberApply == null ? other$companyMemberApply != null : !this$companyMemberApply.equals(other$companyMemberApply)) return false;
        final Object this$memberOfferApply = this.getMemberOfferApply();
        final Object other$memberOfferApply = other.getMemberOfferApply();
        if (this$memberOfferApply == null ? other$memberOfferApply != null : !this$memberOfferApply.equals(other$memberOfferApply)) return false;
        final Object this$articleSecret = this.getArticleSecret();
        final Object other$articleSecret = other.getArticleSecret();
        if (this$articleSecret == null ? other$articleSecret != null : !this$articleSecret.equals(other$articleSecret)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberSetupAcceptanceProcessFlowsVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $personalMemberApply = this.getPersonalMemberApply();
        result = result * PRIME + ($personalMemberApply == null ? 43 : $personalMemberApply.hashCode());
        final Object $companyMemberApply = this.getCompanyMemberApply();
        result = result * PRIME + ($companyMemberApply == null ? 43 : $companyMemberApply.hashCode());
        final Object $memberOfferApply = this.getMemberOfferApply();
        result = result * PRIME + ($memberOfferApply == null ? 43 : $memberOfferApply.hashCode());
        final Object $articleSecret = this.getArticleSecret();
        result = result * PRIME + ($articleSecret == null ? 43 : $articleSecret.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberSetupAcceptanceProcessFlowsVo(personalMemberApply=" + this.getPersonalMemberApply() + ", companyMemberApply=" + this.getCompanyMemberApply() + ", memberOfferApply=" + this.getMemberOfferApply() + ", articleSecret=" + this.getArticleSecret() + ")";
    }
}
