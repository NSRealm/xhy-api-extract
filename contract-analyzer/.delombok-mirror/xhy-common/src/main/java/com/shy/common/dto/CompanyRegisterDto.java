package com.shy.common.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author lxl
 * @Description 单位注册数据传输类
 * @createTime 2025年04月24日 09:11:00
 */
public class CompanyRegisterDto {
    @NotNull
    private Integer shId;
    @NotBlank
    private String companyName;
    @NotBlank
    private String creditCode;
    @NotBlank
    private String username;
    @NotBlank
    private String mobile;
    @NotBlank
    private String verifyCode;
    @NotBlank
    private String password;

    public CompanyRegisterDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCreditCode() {
        return this.creditCode;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getVerifyCode() {
        return this.verifyCode;
    }

    public String getPassword() {
        return this.password;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCreditCode(final String creditCode) {
        this.creditCode = creditCode;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setVerifyCode(final String verifyCode) {
        this.verifyCode = verifyCode;
    }

    public void setPassword(final String password) {
        this.password = password;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanyRegisterDto)) return false;
        final CompanyRegisterDto other = (CompanyRegisterDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$creditCode = this.getCreditCode();
        final Object other$creditCode = other.getCreditCode();
        if (this$creditCode == null ? other$creditCode != null : !this$creditCode.equals(other$creditCode)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$verifyCode = this.getVerifyCode();
        final Object other$verifyCode = other.getVerifyCode();
        if (this$verifyCode == null ? other$verifyCode != null : !this$verifyCode.equals(other$verifyCode)) return false;
        final Object this$password = this.getPassword();
        final Object other$password = other.getPassword();
        if (this$password == null ? other$password != null : !this$password.equals(other$password)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanyRegisterDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $creditCode = this.getCreditCode();
        result = result * PRIME + ($creditCode == null ? 43 : $creditCode.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $verifyCode = this.getVerifyCode();
        result = result * PRIME + ($verifyCode == null ? 43 : $verifyCode.hashCode());
        final Object $password = this.getPassword();
        result = result * PRIME + ($password == null ? 43 : $password.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanyRegisterDto(shId=" + this.getShId() + ", companyName=" + this.getCompanyName() + ", creditCode=" + this.getCreditCode() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", verifyCode=" + this.getVerifyCode() + ", password=" + this.getPassword() + ")";
    }
}
