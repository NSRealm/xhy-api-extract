package com.shy.db.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/9/11
 */
public class UserSmsSendVO {
    private Long id;
    private String username;
    private String jobName;
    private String companyName;
    private String companyJobName;
    private String mobile;
    private Integer sortOrder;
    private Integer jobId;
    private Long userId;
    private Long memberId;
    private String jobIds;
    private String bornPlace;
    private String nativePlace;
    private Integer branchId;
    private String branchName;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date joinTime;
    private Integer industryId;
    private String industryName;
    private Integer mobilePrivate;
    private Integer noticeTimes;
    private Integer registrationStatus;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date expireTime;
    private Byte memberType;

    public UserSmsSendVO() {
    }

    public Long getId() {
        return this.id;
    }

    public String getUsername() {
        return this.username;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJobName() {
        return this.companyJobName;
    }

    public String getMobile() {
        return this.mobile;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public String getJobIds() {
        return this.jobIds;
    }

    public String getBornPlace() {
        return this.bornPlace;
    }

    public String getNativePlace() {
        return this.nativePlace;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public String getBranchName() {
        return this.branchName;
    }

    public Date getJoinTime() {
        return this.joinTime;
    }

    public Integer getIndustryId() {
        return this.industryId;
    }

    public String getIndustryName() {
        return this.industryName;
    }

    public Integer getMobilePrivate() {
        return this.mobilePrivate;
    }

    public Integer getNoticeTimes() {
        return this.noticeTimes;
    }

    public Integer getRegistrationStatus() {
        return this.registrationStatus;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    public Byte getMemberType() {
        return this.memberType;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJobName(final String companyJobName) {
        this.companyJobName = companyJobName;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setJobIds(final String jobIds) {
        this.jobIds = jobIds;
    }

    public void setBornPlace(final String bornPlace) {
        this.bornPlace = bornPlace;
    }

    public void setNativePlace(final String nativePlace) {
        this.nativePlace = nativePlace;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    @JsonFormat(pattern = "yyyy-MM-dd")
    public void setJoinTime(final Date joinTime) {
        this.joinTime = joinTime;
    }

    public void setIndustryId(final Integer industryId) {
        this.industryId = industryId;
    }

    public void setIndustryName(final String industryName) {
        this.industryName = industryName;
    }

    public void setMobilePrivate(final Integer mobilePrivate) {
        this.mobilePrivate = mobilePrivate;
    }

    public void setNoticeTimes(final Integer noticeTimes) {
        this.noticeTimes = noticeTimes;
    }

    public void setRegistrationStatus(final Integer registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    @JsonFormat(pattern = "yyyy-MM-dd")
    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    public void setMemberType(final Byte memberType) {
        this.memberType = memberType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserSmsSendVO)) return false;
        final UserSmsSendVO other = (UserSmsSendVO) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$industryId = this.getIndustryId();
        final Object other$industryId = other.getIndustryId();
        if (this$industryId == null ? other$industryId != null : !this$industryId.equals(other$industryId)) return false;
        final Object this$mobilePrivate = this.getMobilePrivate();
        final Object other$mobilePrivate = other.getMobilePrivate();
        if (this$mobilePrivate == null ? other$mobilePrivate != null : !this$mobilePrivate.equals(other$mobilePrivate)) return false;
        final Object this$noticeTimes = this.getNoticeTimes();
        final Object other$noticeTimes = other.getNoticeTimes();
        if (this$noticeTimes == null ? other$noticeTimes != null : !this$noticeTimes.equals(other$noticeTimes)) return false;
        final Object this$registrationStatus = this.getRegistrationStatus();
        final Object other$registrationStatus = other.getRegistrationStatus();
        if (this$registrationStatus == null ? other$registrationStatus != null : !this$registrationStatus.equals(other$registrationStatus)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJobName = this.getCompanyJobName();
        final Object other$companyJobName = other.getCompanyJobName();
        if (this$companyJobName == null ? other$companyJobName != null : !this$companyJobName.equals(other$companyJobName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$jobIds = this.getJobIds();
        final Object other$jobIds = other.getJobIds();
        if (this$jobIds == null ? other$jobIds != null : !this$jobIds.equals(other$jobIds)) return false;
        final Object this$bornPlace = this.getBornPlace();
        final Object other$bornPlace = other.getBornPlace();
        if (this$bornPlace == null ? other$bornPlace != null : !this$bornPlace.equals(other$bornPlace)) return false;
        final Object this$nativePlace = this.getNativePlace();
        final Object other$nativePlace = other.getNativePlace();
        if (this$nativePlace == null ? other$nativePlace != null : !this$nativePlace.equals(other$nativePlace)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$joinTime = this.getJoinTime();
        final Object other$joinTime = other.getJoinTime();
        if (this$joinTime == null ? other$joinTime != null : !this$joinTime.equals(other$joinTime)) return false;
        final Object this$industryName = this.getIndustryName();
        final Object other$industryName = other.getIndustryName();
        if (this$industryName == null ? other$industryName != null : !this$industryName.equals(other$industryName)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserSmsSendVO;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $industryId = this.getIndustryId();
        result = result * PRIME + ($industryId == null ? 43 : $industryId.hashCode());
        final Object $mobilePrivate = this.getMobilePrivate();
        result = result * PRIME + ($mobilePrivate == null ? 43 : $mobilePrivate.hashCode());
        final Object $noticeTimes = this.getNoticeTimes();
        result = result * PRIME + ($noticeTimes == null ? 43 : $noticeTimes.hashCode());
        final Object $registrationStatus = this.getRegistrationStatus();
        result = result * PRIME + ($registrationStatus == null ? 43 : $registrationStatus.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJobName = this.getCompanyJobName();
        result = result * PRIME + ($companyJobName == null ? 43 : $companyJobName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $jobIds = this.getJobIds();
        result = result * PRIME + ($jobIds == null ? 43 : $jobIds.hashCode());
        final Object $bornPlace = this.getBornPlace();
        result = result * PRIME + ($bornPlace == null ? 43 : $bornPlace.hashCode());
        final Object $nativePlace = this.getNativePlace();
        result = result * PRIME + ($nativePlace == null ? 43 : $nativePlace.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $joinTime = this.getJoinTime();
        result = result * PRIME + ($joinTime == null ? 43 : $joinTime.hashCode());
        final Object $industryName = this.getIndustryName();
        result = result * PRIME + ($industryName == null ? 43 : $industryName.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserSmsSendVO(id=" + this.getId() + ", username=" + this.getUsername() + ", jobName=" + this.getJobName() + ", companyName=" + this.getCompanyName() + ", companyJobName=" + this.getCompanyJobName() + ", mobile=" + this.getMobile() + ", sortOrder=" + this.getSortOrder() + ", jobId=" + this.getJobId() + ", userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", jobIds=" + this.getJobIds() + ", bornPlace=" + this.getBornPlace() + ", nativePlace=" + this.getNativePlace() + ", branchId=" + this.getBranchId() + ", branchName=" + this.getBranchName() + ", joinTime=" + this.getJoinTime() + ", industryId=" + this.getIndustryId() + ", industryName=" + this.getIndustryName() + ", mobilePrivate=" + this.getMobilePrivate() + ", noticeTimes=" + this.getNoticeTimes() + ", registrationStatus=" + this.getRegistrationStatus() + ", expireTime=" + this.getExpireTime() + ", memberType=" + this.getMemberType() + ")";
    }
}
