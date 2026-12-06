package com.shy.common.entity;

import com.shy.common.annotation.Property;
import java.util.Date;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/10/25
 */
public class CompanyBusinessInfo {
    //经营状态-工商
    private String regStatus1;
    //经营状态-归一
    private String regStatus2;
    //公司名
    private String companyName;
    //注册号
    private String regNumber;
    //统一社会信用代码
    private String creditCode;
    //成立日期
    private String establishTime;
    //注册资本
    private String regCapital;
    //法人
    private String legalPersonName;
    //组织机构代码
    private String orgNumber;
    //省份
    private String province;

    public CompanyBusinessInfo() {
    }

    public String getRegStatus1() {
        return this.regStatus1;
    }

    public String getRegStatus2() {
        return this.regStatus2;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getRegNumber() {
        return this.regNumber;
    }

    public String getCreditCode() {
        return this.creditCode;
    }

    public String getEstablishTime() {
        return this.establishTime;
    }

    public String getRegCapital() {
        return this.regCapital;
    }

    public String getLegalPersonName() {
        return this.legalPersonName;
    }

    public String getOrgNumber() {
        return this.orgNumber;
    }

    public String getProvince() {
        return this.province;
    }

    public void setRegStatus1(final String regStatus1) {
        this.regStatus1 = regStatus1;
    }

    public void setRegStatus2(final String regStatus2) {
        this.regStatus2 = regStatus2;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setRegNumber(final String regNumber) {
        this.regNumber = regNumber;
    }

    public void setCreditCode(final String creditCode) {
        this.creditCode = creditCode;
    }

    public void setEstablishTime(final String establishTime) {
        this.establishTime = establishTime;
    }

    public void setRegCapital(final String regCapital) {
        this.regCapital = regCapital;
    }

    public void setLegalPersonName(final String legalPersonName) {
        this.legalPersonName = legalPersonName;
    }

    public void setOrgNumber(final String orgNumber) {
        this.orgNumber = orgNumber;
    }

    public void setProvince(final String province) {
        this.province = province;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanyBusinessInfo)) return false;
        final CompanyBusinessInfo other = (CompanyBusinessInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$regStatus1 = this.getRegStatus1();
        final Object other$regStatus1 = other.getRegStatus1();
        if (this$regStatus1 == null ? other$regStatus1 != null : !this$regStatus1.equals(other$regStatus1)) return false;
        final Object this$regStatus2 = this.getRegStatus2();
        final Object other$regStatus2 = other.getRegStatus2();
        if (this$regStatus2 == null ? other$regStatus2 != null : !this$regStatus2.equals(other$regStatus2)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$regNumber = this.getRegNumber();
        final Object other$regNumber = other.getRegNumber();
        if (this$regNumber == null ? other$regNumber != null : !this$regNumber.equals(other$regNumber)) return false;
        final Object this$creditCode = this.getCreditCode();
        final Object other$creditCode = other.getCreditCode();
        if (this$creditCode == null ? other$creditCode != null : !this$creditCode.equals(other$creditCode)) return false;
        final Object this$establishTime = this.getEstablishTime();
        final Object other$establishTime = other.getEstablishTime();
        if (this$establishTime == null ? other$establishTime != null : !this$establishTime.equals(other$establishTime)) return false;
        final Object this$regCapital = this.getRegCapital();
        final Object other$regCapital = other.getRegCapital();
        if (this$regCapital == null ? other$regCapital != null : !this$regCapital.equals(other$regCapital)) return false;
        final Object this$legalPersonName = this.getLegalPersonName();
        final Object other$legalPersonName = other.getLegalPersonName();
        if (this$legalPersonName == null ? other$legalPersonName != null : !this$legalPersonName.equals(other$legalPersonName)) return false;
        final Object this$orgNumber = this.getOrgNumber();
        final Object other$orgNumber = other.getOrgNumber();
        if (this$orgNumber == null ? other$orgNumber != null : !this$orgNumber.equals(other$orgNumber)) return false;
        final Object this$province = this.getProvince();
        final Object other$province = other.getProvince();
        if (this$province == null ? other$province != null : !this$province.equals(other$province)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanyBusinessInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $regStatus1 = this.getRegStatus1();
        result = result * PRIME + ($regStatus1 == null ? 43 : $regStatus1.hashCode());
        final Object $regStatus2 = this.getRegStatus2();
        result = result * PRIME + ($regStatus2 == null ? 43 : $regStatus2.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $regNumber = this.getRegNumber();
        result = result * PRIME + ($regNumber == null ? 43 : $regNumber.hashCode());
        final Object $creditCode = this.getCreditCode();
        result = result * PRIME + ($creditCode == null ? 43 : $creditCode.hashCode());
        final Object $establishTime = this.getEstablishTime();
        result = result * PRIME + ($establishTime == null ? 43 : $establishTime.hashCode());
        final Object $regCapital = this.getRegCapital();
        result = result * PRIME + ($regCapital == null ? 43 : $regCapital.hashCode());
        final Object $legalPersonName = this.getLegalPersonName();
        result = result * PRIME + ($legalPersonName == null ? 43 : $legalPersonName.hashCode());
        final Object $orgNumber = this.getOrgNumber();
        result = result * PRIME + ($orgNumber == null ? 43 : $orgNumber.hashCode());
        final Object $province = this.getProvince();
        result = result * PRIME + ($province == null ? 43 : $province.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanyBusinessInfo(regStatus1=" + this.getRegStatus1() + ", regStatus2=" + this.getRegStatus2() + ", companyName=" + this.getCompanyName() + ", regNumber=" + this.getRegNumber() + ", creditCode=" + this.getCreditCode() + ", establishTime=" + this.getEstablishTime() + ", regCapital=" + this.getRegCapital() + ", legalPersonName=" + this.getLegalPersonName() + ", orgNumber=" + this.getOrgNumber() + ", province=" + this.getProvince() + ")";
    }
}
