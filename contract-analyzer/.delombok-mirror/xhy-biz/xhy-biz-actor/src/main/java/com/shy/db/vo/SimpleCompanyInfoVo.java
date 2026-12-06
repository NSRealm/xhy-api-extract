package com.shy.db.vo;

public class SimpleCompanyInfoVo {
    private Long memberId;
    private Long companyId;
    private String jobName;
    private String companyName;
    private String companyWebsite;
    private String mainProduct;
    private String industryName;

    public SimpleCompanyInfoVo() {
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyWebsite() {
        return this.companyWebsite;
    }

    public String getMainProduct() {
        return this.mainProduct;
    }

    public String getIndustryName() {
        return this.industryName;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyWebsite(final String companyWebsite) {
        this.companyWebsite = companyWebsite;
    }

    public void setMainProduct(final String mainProduct) {
        this.mainProduct = mainProduct;
    }

    public void setIndustryName(final String industryName) {
        this.industryName = industryName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SimpleCompanyInfoVo)) return false;
        final SimpleCompanyInfoVo other = (SimpleCompanyInfoVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyWebsite = this.getCompanyWebsite();
        final Object other$companyWebsite = other.getCompanyWebsite();
        if (this$companyWebsite == null ? other$companyWebsite != null : !this$companyWebsite.equals(other$companyWebsite)) return false;
        final Object this$mainProduct = this.getMainProduct();
        final Object other$mainProduct = other.getMainProduct();
        if (this$mainProduct == null ? other$mainProduct != null : !this$mainProduct.equals(other$mainProduct)) return false;
        final Object this$industryName = this.getIndustryName();
        final Object other$industryName = other.getIndustryName();
        if (this$industryName == null ? other$industryName != null : !this$industryName.equals(other$industryName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SimpleCompanyInfoVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyWebsite = this.getCompanyWebsite();
        result = result * PRIME + ($companyWebsite == null ? 43 : $companyWebsite.hashCode());
        final Object $mainProduct = this.getMainProduct();
        result = result * PRIME + ($mainProduct == null ? 43 : $mainProduct.hashCode());
        final Object $industryName = this.getIndustryName();
        result = result * PRIME + ($industryName == null ? 43 : $industryName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SimpleCompanyInfoVo(memberId=" + this.getMemberId() + ", companyId=" + this.getCompanyId() + ", jobName=" + this.getJobName() + ", companyName=" + this.getCompanyName() + ", companyWebsite=" + this.getCompanyWebsite() + ", mainProduct=" + this.getMainProduct() + ", industryName=" + this.getIndustryName() + ")";
    }
}
