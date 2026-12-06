package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_company_business`")
public class XhyCompanyBusiness implements Serializable {
    @Id
    @Column(name = "`id` ")
    private Long id;
    @Column(name = "`company_name`")
    private String companyName;
    /**
     * 统一社会信用代码
     */
    @Column(name = "`credit_code`")
    private String creditCode;
    /**
     * 组织机构代码
     */
    @Column(name = "`organization_code`")
    private String organizationCode;
    /**
     * 注册号
     */
    @Column(name = "`register_no`")
    private String registerNo;
    /**
     * 法定代表人
     */
    @Column(name = "`legal_representative`")
    private String legalRepresentative;
    /**
     * 注册资本
     */
    @Column(name = "`register_fund`")
    private String registerFund;
    /**
     * 营业状态
     */
    @Column(name = "`business_status`")
    private String businessStatus;
    /**
     * 成立日期
     */
    @Column(name = "`incorporation_date`")
    private String incorporationDate;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    private static final long serialVersionUID = 1L;

    public XhyCompanyBusiness() {
    }

    public Long getId() {
        return this.id;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 统一社会信用代码
     */
    public String getCreditCode() {
        return this.creditCode;
    }

    /**
     * 组织机构代码
     */
    public String getOrganizationCode() {
        return this.organizationCode;
    }

    /**
     * 注册号
     */
    public String getRegisterNo() {
        return this.registerNo;
    }

    /**
     * 法定代表人
     */
    public String getLegalRepresentative() {
        return this.legalRepresentative;
    }

    /**
     * 注册资本
     */
    public String getRegisterFund() {
        return this.registerFund;
    }

    /**
     * 营业状态
     */
    public String getBusinessStatus() {
        return this.businessStatus;
    }

    /**
     * 成立日期
     */
    public String getIncorporationDate() {
        return this.incorporationDate;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 统一社会信用代码
     */
    public void setCreditCode(final String creditCode) {
        this.creditCode = creditCode;
    }

    /**
     * 组织机构代码
     */
    public void setOrganizationCode(final String organizationCode) {
        this.organizationCode = organizationCode;
    }

    /**
     * 注册号
     */
    public void setRegisterNo(final String registerNo) {
        this.registerNo = registerNo;
    }

    /**
     * 法定代表人
     */
    public void setLegalRepresentative(final String legalRepresentative) {
        this.legalRepresentative = legalRepresentative;
    }

    /**
     * 注册资本
     */
    public void setRegisterFund(final String registerFund) {
        this.registerFund = registerFund;
    }

    /**
     * 营业状态
     */
    public void setBusinessStatus(final String businessStatus) {
        this.businessStatus = businessStatus;
    }

    /**
     * 成立日期
     */
    public void setIncorporationDate(final String incorporationDate) {
        this.incorporationDate = incorporationDate;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyCompanyBusiness)) return false;
        final XhyCompanyBusiness other = (XhyCompanyBusiness) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$creditCode = this.getCreditCode();
        final Object other$creditCode = other.getCreditCode();
        if (this$creditCode == null ? other$creditCode != null : !this$creditCode.equals(other$creditCode)) return false;
        final Object this$organizationCode = this.getOrganizationCode();
        final Object other$organizationCode = other.getOrganizationCode();
        if (this$organizationCode == null ? other$organizationCode != null : !this$organizationCode.equals(other$organizationCode)) return false;
        final Object this$registerNo = this.getRegisterNo();
        final Object other$registerNo = other.getRegisterNo();
        if (this$registerNo == null ? other$registerNo != null : !this$registerNo.equals(other$registerNo)) return false;
        final Object this$legalRepresentative = this.getLegalRepresentative();
        final Object other$legalRepresentative = other.getLegalRepresentative();
        if (this$legalRepresentative == null ? other$legalRepresentative != null : !this$legalRepresentative.equals(other$legalRepresentative)) return false;
        final Object this$registerFund = this.getRegisterFund();
        final Object other$registerFund = other.getRegisterFund();
        if (this$registerFund == null ? other$registerFund != null : !this$registerFund.equals(other$registerFund)) return false;
        final Object this$businessStatus = this.getBusinessStatus();
        final Object other$businessStatus = other.getBusinessStatus();
        if (this$businessStatus == null ? other$businessStatus != null : !this$businessStatus.equals(other$businessStatus)) return false;
        final Object this$incorporationDate = this.getIncorporationDate();
        final Object other$incorporationDate = other.getIncorporationDate();
        if (this$incorporationDate == null ? other$incorporationDate != null : !this$incorporationDate.equals(other$incorporationDate)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyCompanyBusiness;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $creditCode = this.getCreditCode();
        result = result * PRIME + ($creditCode == null ? 43 : $creditCode.hashCode());
        final Object $organizationCode = this.getOrganizationCode();
        result = result * PRIME + ($organizationCode == null ? 43 : $organizationCode.hashCode());
        final Object $registerNo = this.getRegisterNo();
        result = result * PRIME + ($registerNo == null ? 43 : $registerNo.hashCode());
        final Object $legalRepresentative = this.getLegalRepresentative();
        result = result * PRIME + ($legalRepresentative == null ? 43 : $legalRepresentative.hashCode());
        final Object $registerFund = this.getRegisterFund();
        result = result * PRIME + ($registerFund == null ? 43 : $registerFund.hashCode());
        final Object $businessStatus = this.getBusinessStatus();
        result = result * PRIME + ($businessStatus == null ? 43 : $businessStatus.hashCode());
        final Object $incorporationDate = this.getIncorporationDate();
        result = result * PRIME + ($incorporationDate == null ? 43 : $incorporationDate.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyCompanyBusiness(id=" + this.getId() + ", companyName=" + this.getCompanyName() + ", creditCode=" + this.getCreditCode() + ", organizationCode=" + this.getOrganizationCode() + ", registerNo=" + this.getRegisterNo() + ", legalRepresentative=" + this.getLegalRepresentative() + ", registerFund=" + this.getRegisterFund() + ", businessStatus=" + this.getBusinessStatus() + ", incorporationDate=" + this.getIncorporationDate() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
