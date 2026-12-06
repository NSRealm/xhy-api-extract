package com.shy.common.dto;

/**
 * @author lxl
 * @Description 名片数据传输类
 * @createTime 2024年07月15日 11:57:00
 */
public class BizCardInfo {
    private String mobile;
    private String email;
    private String address;
    private String socialDuty;
    private String telephone;
    private String memberIntroduction;
    private String companyProduct;
    private String companyBrief;

    public BizCardInfo() {
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getEmail() {
        return this.email;
    }

    public String getAddress() {
        return this.address;
    }

    public String getSocialDuty() {
        return this.socialDuty;
    }

    public String getTelephone() {
        return this.telephone;
    }

    public String getMemberIntroduction() {
        return this.memberIntroduction;
    }

    public String getCompanyProduct() {
        return this.companyProduct;
    }

    public String getCompanyBrief() {
        return this.companyBrief;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setAddress(final String address) {
        this.address = address;
    }

    public void setSocialDuty(final String socialDuty) {
        this.socialDuty = socialDuty;
    }

    public void setTelephone(final String telephone) {
        this.telephone = telephone;
    }

    public void setMemberIntroduction(final String memberIntroduction) {
        this.memberIntroduction = memberIntroduction;
    }

    public void setCompanyProduct(final String companyProduct) {
        this.companyProduct = companyProduct;
    }

    public void setCompanyBrief(final String companyBrief) {
        this.companyBrief = companyBrief;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BizCardInfo)) return false;
        final BizCardInfo other = (BizCardInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$email = this.getEmail();
        final Object other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$socialDuty = this.getSocialDuty();
        final Object other$socialDuty = other.getSocialDuty();
        if (this$socialDuty == null ? other$socialDuty != null : !this$socialDuty.equals(other$socialDuty)) return false;
        final Object this$telephone = this.getTelephone();
        final Object other$telephone = other.getTelephone();
        if (this$telephone == null ? other$telephone != null : !this$telephone.equals(other$telephone)) return false;
        final Object this$memberIntroduction = this.getMemberIntroduction();
        final Object other$memberIntroduction = other.getMemberIntroduction();
        if (this$memberIntroduction == null ? other$memberIntroduction != null : !this$memberIntroduction.equals(other$memberIntroduction)) return false;
        final Object this$companyProduct = this.getCompanyProduct();
        final Object other$companyProduct = other.getCompanyProduct();
        if (this$companyProduct == null ? other$companyProduct != null : !this$companyProduct.equals(other$companyProduct)) return false;
        final Object this$companyBrief = this.getCompanyBrief();
        final Object other$companyBrief = other.getCompanyBrief();
        if (this$companyBrief == null ? other$companyBrief != null : !this$companyBrief.equals(other$companyBrief)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BizCardInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $socialDuty = this.getSocialDuty();
        result = result * PRIME + ($socialDuty == null ? 43 : $socialDuty.hashCode());
        final Object $telephone = this.getTelephone();
        result = result * PRIME + ($telephone == null ? 43 : $telephone.hashCode());
        final Object $memberIntroduction = this.getMemberIntroduction();
        result = result * PRIME + ($memberIntroduction == null ? 43 : $memberIntroduction.hashCode());
        final Object $companyProduct = this.getCompanyProduct();
        result = result * PRIME + ($companyProduct == null ? 43 : $companyProduct.hashCode());
        final Object $companyBrief = this.getCompanyBrief();
        result = result * PRIME + ($companyBrief == null ? 43 : $companyBrief.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BizCardInfo(mobile=" + this.getMobile() + ", email=" + this.getEmail() + ", address=" + this.getAddress() + ", socialDuty=" + this.getSocialDuty() + ", telephone=" + this.getTelephone() + ", memberIntroduction=" + this.getMemberIntroduction() + ", companyProduct=" + this.getCompanyProduct() + ", companyBrief=" + this.getCompanyBrief() + ")";
    }
}
