package com.shy.db.dto;

/**
 * 取爱签认证链接入参（接口 2）。
 */
public class AsignAuthUrlDto {
    /**
     * 企业名称：爱签按名称精确匹配（中英文括号不一致会查不到企业）
     */
    private String companyName;
    /**
     * 经办人手机号：爱签给该人发验证码并做实名
     */
    private String personMobile;

    public AsignAuthUrlDto() {
    }

    /**
     * 企业名称：爱签按名称精确匹配（中英文括号不一致会查不到企业）
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 经办人手机号：爱签给该人发验证码并做实名
     */
    public String getPersonMobile() {
        return this.personMobile;
    }

    /**
     * 企业名称：爱签按名称精确匹配（中英文括号不一致会查不到企业）
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 经办人手机号：爱签给该人发验证码并做实名
     */
    public void setPersonMobile(final String personMobile) {
        this.personMobile = personMobile;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AsignAuthUrlDto)) return false;
        final AsignAuthUrlDto other = (AsignAuthUrlDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$personMobile = this.getPersonMobile();
        final Object other$personMobile = other.getPersonMobile();
        if (this$personMobile == null ? other$personMobile != null : !this$personMobile.equals(other$personMobile)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AsignAuthUrlDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $personMobile = this.getPersonMobile();
        result = result * PRIME + ($personMobile == null ? 43 : $personMobile.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AsignAuthUrlDto(companyName=" + this.getCompanyName() + ", personMobile=" + this.getPersonMobile() + ")";
    }
}
