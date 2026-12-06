package com.shy.db.vo;

import com.shy.common.annotation.Desensitization;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.common.itfc.DisposeJobName;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author lxl
 * @date 2022/1/5
 * @desc
 */
public class MemberExpireInfo implements DisposeJobName {
    private Long memberId;
    private Long userId;
    private Integer memberType;
    private String memberNo;
    private String username;
    private String memberName;
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String mobile;
    private String companyName;
    private String jobName;
    private BigDecimal membershipFees;
    private BigDecimal customFee;
    private String companyJob;
    private String adminName;
    private Long adminId;
    private Date payedTo;
    private Date followTime;
    private Boolean payed;
    private BigDecimal totalFee;
    private BigDecimal hasPayedFee;
    private BigDecimal noPayedFee;

    public MemberExpireInfo() {
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public String getMemberNo() {
        return this.memberNo;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getJobName() {
        return this.jobName;
    }

    public BigDecimal getMembershipFees() {
        return this.membershipFees;
    }

    public BigDecimal getCustomFee() {
        return this.customFee;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getAdminName() {
        return this.adminName;
    }

    public Long getAdminId() {
        return this.adminId;
    }

    public Date getPayedTo() {
        return this.payedTo;
    }

    public Date getFollowTime() {
        return this.followTime;
    }

    public Boolean getPayed() {
        return this.payed;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public BigDecimal getHasPayedFee() {
        return this.hasPayedFee;
    }

    public BigDecimal getNoPayedFee() {
        return this.noPayedFee;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setMembershipFees(final BigDecimal membershipFees) {
        this.membershipFees = membershipFees;
    }

    public void setCustomFee(final BigDecimal customFee) {
        this.customFee = customFee;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setAdminName(final String adminName) {
        this.adminName = adminName;
    }

    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    public void setPayedTo(final Date payedTo) {
        this.payedTo = payedTo;
    }

    public void setFollowTime(final Date followTime) {
        this.followTime = followTime;
    }

    public void setPayed(final Boolean payed) {
        this.payed = payed;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setHasPayedFee(final BigDecimal hasPayedFee) {
        this.hasPayedFee = hasPayedFee;
    }

    public void setNoPayedFee(final BigDecimal noPayedFee) {
        this.noPayedFee = noPayedFee;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberExpireInfo)) return false;
        final MemberExpireInfo other = (MemberExpireInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$payed = this.getPayed();
        final Object other$payed = other.getPayed();
        if (this$payed == null ? other$payed != null : !this$payed.equals(other$payed)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$membershipFees = this.getMembershipFees();
        final Object other$membershipFees = other.getMembershipFees();
        if (this$membershipFees == null ? other$membershipFees != null : !this$membershipFees.equals(other$membershipFees)) return false;
        final Object this$customFee = this.getCustomFee();
        final Object other$customFee = other.getCustomFee();
        if (this$customFee == null ? other$customFee != null : !this$customFee.equals(other$customFee)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$adminName = this.getAdminName();
        final Object other$adminName = other.getAdminName();
        if (this$adminName == null ? other$adminName != null : !this$adminName.equals(other$adminName)) return false;
        final Object this$payedTo = this.getPayedTo();
        final Object other$payedTo = other.getPayedTo();
        if (this$payedTo == null ? other$payedTo != null : !this$payedTo.equals(other$payedTo)) return false;
        final Object this$followTime = this.getFollowTime();
        final Object other$followTime = other.getFollowTime();
        if (this$followTime == null ? other$followTime != null : !this$followTime.equals(other$followTime)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$hasPayedFee = this.getHasPayedFee();
        final Object other$hasPayedFee = other.getHasPayedFee();
        if (this$hasPayedFee == null ? other$hasPayedFee != null : !this$hasPayedFee.equals(other$hasPayedFee)) return false;
        final Object this$noPayedFee = this.getNoPayedFee();
        final Object other$noPayedFee = other.getNoPayedFee();
        if (this$noPayedFee == null ? other$noPayedFee != null : !this$noPayedFee.equals(other$noPayedFee)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberExpireInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $payed = this.getPayed();
        result = result * PRIME + ($payed == null ? 43 : $payed.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $membershipFees = this.getMembershipFees();
        result = result * PRIME + ($membershipFees == null ? 43 : $membershipFees.hashCode());
        final Object $customFee = this.getCustomFee();
        result = result * PRIME + ($customFee == null ? 43 : $customFee.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $adminName = this.getAdminName();
        result = result * PRIME + ($adminName == null ? 43 : $adminName.hashCode());
        final Object $payedTo = this.getPayedTo();
        result = result * PRIME + ($payedTo == null ? 43 : $payedTo.hashCode());
        final Object $followTime = this.getFollowTime();
        result = result * PRIME + ($followTime == null ? 43 : $followTime.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $hasPayedFee = this.getHasPayedFee();
        result = result * PRIME + ($hasPayedFee == null ? 43 : $hasPayedFee.hashCode());
        final Object $noPayedFee = this.getNoPayedFee();
        result = result * PRIME + ($noPayedFee == null ? 43 : $noPayedFee.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberExpireInfo(memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", memberType=" + this.getMemberType() + ", memberNo=" + this.getMemberNo() + ", username=" + this.getUsername() + ", memberName=" + this.getMemberName() + ", mobile=" + this.getMobile() + ", companyName=" + this.getCompanyName() + ", jobName=" + this.getJobName() + ", membershipFees=" + this.getMembershipFees() + ", customFee=" + this.getCustomFee() + ", companyJob=" + this.getCompanyJob() + ", adminName=" + this.getAdminName() + ", adminId=" + this.getAdminId() + ", payedTo=" + this.getPayedTo() + ", followTime=" + this.getFollowTime() + ", payed=" + this.getPayed() + ", totalFee=" + this.getTotalFee() + ", hasPayedFee=" + this.getHasPayedFee() + ", noPayedFee=" + this.getNoPayedFee() + ")";
    }
}
