package com.shy.db.vo;

import java.math.BigDecimal;
import java.util.Date;

public class MemberSubjectInfo {
    private Long memberId;
    private Long muId;
    private Long companyId;
    private Long userId;
    private String userName;
    private Integer jobId;
    private String jobName;
    private String companyName;
    private String companyAddress;
    private String companyJob;
    private String mobile;
    private String creditCode;
    private Date payedTo;
    private Integer memberType;
    private BigDecimal eachUserFee;

    public MemberSubjectInfo() {
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getMuId() {
        return this.muId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getUserName() {
        return this.userName;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyAddress() {
        return this.companyAddress;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getCreditCode() {
        return this.creditCode;
    }

    public Date getPayedTo() {
        return this.payedTo;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public BigDecimal getEachUserFee() {
        return this.eachUserFee;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setMuId(final Long muId) {
        this.muId = muId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setUserName(final String userName) {
        this.userName = userName;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyAddress(final String companyAddress) {
        this.companyAddress = companyAddress;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCreditCode(final String creditCode) {
        this.creditCode = creditCode;
    }

    public void setPayedTo(final Date payedTo) {
        this.payedTo = payedTo;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setEachUserFee(final BigDecimal eachUserFee) {
        this.eachUserFee = eachUserFee;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberSubjectInfo)) return false;
        final MemberSubjectInfo other = (MemberSubjectInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$muId = this.getMuId();
        final Object other$muId = other.getMuId();
        if (this$muId == null ? other$muId != null : !this$muId.equals(other$muId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$userName = this.getUserName();
        final Object other$userName = other.getUserName();
        if (this$userName == null ? other$userName != null : !this$userName.equals(other$userName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyAddress = this.getCompanyAddress();
        final Object other$companyAddress = other.getCompanyAddress();
        if (this$companyAddress == null ? other$companyAddress != null : !this$companyAddress.equals(other$companyAddress)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$creditCode = this.getCreditCode();
        final Object other$creditCode = other.getCreditCode();
        if (this$creditCode == null ? other$creditCode != null : !this$creditCode.equals(other$creditCode)) return false;
        final Object this$payedTo = this.getPayedTo();
        final Object other$payedTo = other.getPayedTo();
        if (this$payedTo == null ? other$payedTo != null : !this$payedTo.equals(other$payedTo)) return false;
        final Object this$eachUserFee = this.getEachUserFee();
        final Object other$eachUserFee = other.getEachUserFee();
        if (this$eachUserFee == null ? other$eachUserFee != null : !this$eachUserFee.equals(other$eachUserFee)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberSubjectInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $muId = this.getMuId();
        result = result * PRIME + ($muId == null ? 43 : $muId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $userName = this.getUserName();
        result = result * PRIME + ($userName == null ? 43 : $userName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyAddress = this.getCompanyAddress();
        result = result * PRIME + ($companyAddress == null ? 43 : $companyAddress.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $creditCode = this.getCreditCode();
        result = result * PRIME + ($creditCode == null ? 43 : $creditCode.hashCode());
        final Object $payedTo = this.getPayedTo();
        result = result * PRIME + ($payedTo == null ? 43 : $payedTo.hashCode());
        final Object $eachUserFee = this.getEachUserFee();
        result = result * PRIME + ($eachUserFee == null ? 43 : $eachUserFee.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberSubjectInfo(memberId=" + this.getMemberId() + ", muId=" + this.getMuId() + ", companyId=" + this.getCompanyId() + ", userId=" + this.getUserId() + ", userName=" + this.getUserName() + ", jobId=" + this.getJobId() + ", jobName=" + this.getJobName() + ", companyName=" + this.getCompanyName() + ", companyAddress=" + this.getCompanyAddress() + ", companyJob=" + this.getCompanyJob() + ", mobile=" + this.getMobile() + ", creditCode=" + this.getCreditCode() + ", payedTo=" + this.getPayedTo() + ", memberType=" + this.getMemberType() + ", eachUserFee=" + this.getEachUserFee() + ")";
    }
}
