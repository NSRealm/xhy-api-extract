package com.shy.db.bo;

import com.shy.db.entity.XhySignUpRequestPre;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.enums.UserSignStateDisplayMode;

public class UserSignStateBo {
    private UserSignStateDisplayMode displayMode;
    private XhySignUpUser formalUser;
    private XhySignUpRequestPre companyPre;
    private XhySignUpUser companyPreUser;

    public static UserSignStateBo formal(XhySignUpUser formalUser) {
        UserSignStateBo bo = new UserSignStateBo();
        bo.setDisplayMode(UserSignStateDisplayMode.FORMAL);
        bo.setFormalUser(formalUser);
        return bo;
    }

    public static UserSignStateBo companyPrePending(XhySignUpRequestPre pre, XhySignUpUser preUser) {
        UserSignStateBo bo = new UserSignStateBo();
        bo.setDisplayMode(UserSignStateDisplayMode.COMPANY_PRE_PENDING);
        bo.setCompanyPre(pre);
        bo.setCompanyPreUser(preUser);
        return bo;
    }

    public static UserSignStateBo companyPreRejected(XhySignUpRequestPre pre, XhySignUpUser preUser) {
        UserSignStateBo bo = new UserSignStateBo();
        bo.setDisplayMode(UserSignStateDisplayMode.COMPANY_PRE_REJECTED);
        bo.setCompanyPre(pre);
        bo.setCompanyPreUser(preUser);
        return bo;
    }

    public static UserSignStateBo none() {
        UserSignStateBo bo = new UserSignStateBo();
        bo.setDisplayMode(UserSignStateDisplayMode.NONE);
        return bo;
    }

    public UserSignStateBo() {
    }

    public UserSignStateDisplayMode getDisplayMode() {
        return this.displayMode;
    }

    public XhySignUpUser getFormalUser() {
        return this.formalUser;
    }

    public XhySignUpRequestPre getCompanyPre() {
        return this.companyPre;
    }

    public XhySignUpUser getCompanyPreUser() {
        return this.companyPreUser;
    }

    public void setDisplayMode(final UserSignStateDisplayMode displayMode) {
        this.displayMode = displayMode;
    }

    public void setFormalUser(final XhySignUpUser formalUser) {
        this.formalUser = formalUser;
    }

    public void setCompanyPre(final XhySignUpRequestPre companyPre) {
        this.companyPre = companyPre;
    }

    public void setCompanyPreUser(final XhySignUpUser companyPreUser) {
        this.companyPreUser = companyPreUser;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserSignStateBo)) return false;
        final UserSignStateBo other = (UserSignStateBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$displayMode = this.getDisplayMode();
        final Object other$displayMode = other.getDisplayMode();
        if (this$displayMode == null ? other$displayMode != null : !this$displayMode.equals(other$displayMode)) return false;
        final Object this$formalUser = this.getFormalUser();
        final Object other$formalUser = other.getFormalUser();
        if (this$formalUser == null ? other$formalUser != null : !this$formalUser.equals(other$formalUser)) return false;
        final Object this$companyPre = this.getCompanyPre();
        final Object other$companyPre = other.getCompanyPre();
        if (this$companyPre == null ? other$companyPre != null : !this$companyPre.equals(other$companyPre)) return false;
        final Object this$companyPreUser = this.getCompanyPreUser();
        final Object other$companyPreUser = other.getCompanyPreUser();
        if (this$companyPreUser == null ? other$companyPreUser != null : !this$companyPreUser.equals(other$companyPreUser)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserSignStateBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $displayMode = this.getDisplayMode();
        result = result * PRIME + ($displayMode == null ? 43 : $displayMode.hashCode());
        final Object $formalUser = this.getFormalUser();
        result = result * PRIME + ($formalUser == null ? 43 : $formalUser.hashCode());
        final Object $companyPre = this.getCompanyPre();
        result = result * PRIME + ($companyPre == null ? 43 : $companyPre.hashCode());
        final Object $companyPreUser = this.getCompanyPreUser();
        result = result * PRIME + ($companyPreUser == null ? 43 : $companyPreUser.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserSignStateBo(displayMode=" + this.getDisplayMode() + ", formalUser=" + this.getFormalUser() + ", companyPre=" + this.getCompanyPre() + ", companyPreUser=" + this.getCompanyPreUser() + ")";
    }
}
