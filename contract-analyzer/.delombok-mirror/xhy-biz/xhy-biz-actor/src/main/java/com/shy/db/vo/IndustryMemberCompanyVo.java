package com.shy.db.vo;

import java.util.List;

public class IndustryMemberCompanyVo {
    private Integer industryId;
    private Integer jobId;
    private String industryName;
    private String jobName;
    private List<SimpleCompanyInfoVo> companyInfos;

    public IndustryMemberCompanyVo() {
    }

    public Integer getIndustryId() {
        return this.industryId;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public String getIndustryName() {
        return this.industryName;
    }

    public String getJobName() {
        return this.jobName;
    }

    public List<SimpleCompanyInfoVo> getCompanyInfos() {
        return this.companyInfos;
    }

    public void setIndustryId(final Integer industryId) {
        this.industryId = industryId;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setIndustryName(final String industryName) {
        this.industryName = industryName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setCompanyInfos(final List<SimpleCompanyInfoVo> companyInfos) {
        this.companyInfos = companyInfos;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof IndustryMemberCompanyVo)) return false;
        final IndustryMemberCompanyVo other = (IndustryMemberCompanyVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$industryId = this.getIndustryId();
        final Object other$industryId = other.getIndustryId();
        if (this$industryId == null ? other$industryId != null : !this$industryId.equals(other$industryId)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$industryName = this.getIndustryName();
        final Object other$industryName = other.getIndustryName();
        if (this$industryName == null ? other$industryName != null : !this$industryName.equals(other$industryName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyInfos = this.getCompanyInfos();
        final Object other$companyInfos = other.getCompanyInfos();
        if (this$companyInfos == null ? other$companyInfos != null : !this$companyInfos.equals(other$companyInfos)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof IndustryMemberCompanyVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $industryId = this.getIndustryId();
        result = result * PRIME + ($industryId == null ? 43 : $industryId.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $industryName = this.getIndustryName();
        result = result * PRIME + ($industryName == null ? 43 : $industryName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyInfos = this.getCompanyInfos();
        result = result * PRIME + ($companyInfos == null ? 43 : $companyInfos.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "IndustryMemberCompanyVo(industryId=" + this.getIndustryId() + ", jobId=" + this.getJobId() + ", industryName=" + this.getIndustryName() + ", jobName=" + this.getJobName() + ", companyInfos=" + this.getCompanyInfos() + ")";
    }
}
