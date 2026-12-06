package com.shy.db.dto;

/**
 * @author lxl
 * @Description
 * @createTime 2023年06月20日 09:13:00
 */
public class SimpleMemberInfoDto {
    private Long memberId;
    private Long companyId;
    private Long linkId;
    private Long userId;
    private Integer memberType;
    private Integer userType;
    private Integer branchId;
    private Integer jobId;
    private Integer job2;
    private Integer job3;
    private String mobile;
    private String companyName;
    private String username;
    private String memberTag;

    public SimpleMemberInfoDto() {
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Long getLinkId() {
        return this.linkId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public Integer getUserType() {
        return this.userType;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public Integer getJob2() {
        return this.job2;
    }

    public Integer getJob3() {
        return this.job3;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMemberTag() {
        return this.memberTag;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setLinkId(final Long linkId) {
        this.linkId = linkId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setUserType(final Integer userType) {
        this.userType = userType;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setJob2(final Integer job2) {
        this.job2 = job2;
    }

    public void setJob3(final Integer job3) {
        this.job3 = job3;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMemberTag(final String memberTag) {
        this.memberTag = memberTag;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SimpleMemberInfoDto)) return false;
        final SimpleMemberInfoDto other = (SimpleMemberInfoDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$linkId = this.getLinkId();
        final Object other$linkId = other.getLinkId();
        if (this$linkId == null ? other$linkId != null : !this$linkId.equals(other$linkId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$userType = this.getUserType();
        final Object other$userType = other.getUserType();
        if (this$userType == null ? other$userType != null : !this$userType.equals(other$userType)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$job2 = this.getJob2();
        final Object other$job2 = other.getJob2();
        if (this$job2 == null ? other$job2 != null : !this$job2.equals(other$job2)) return false;
        final Object this$job3 = this.getJob3();
        final Object other$job3 = other.getJob3();
        if (this$job3 == null ? other$job3 != null : !this$job3.equals(other$job3)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$memberTag = this.getMemberTag();
        final Object other$memberTag = other.getMemberTag();
        if (this$memberTag == null ? other$memberTag != null : !this$memberTag.equals(other$memberTag)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SimpleMemberInfoDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $linkId = this.getLinkId();
        result = result * PRIME + ($linkId == null ? 43 : $linkId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $userType = this.getUserType();
        result = result * PRIME + ($userType == null ? 43 : $userType.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $job2 = this.getJob2();
        result = result * PRIME + ($job2 == null ? 43 : $job2.hashCode());
        final Object $job3 = this.getJob3();
        result = result * PRIME + ($job3 == null ? 43 : $job3.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $memberTag = this.getMemberTag();
        result = result * PRIME + ($memberTag == null ? 43 : $memberTag.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SimpleMemberInfoDto(memberId=" + this.getMemberId() + ", companyId=" + this.getCompanyId() + ", linkId=" + this.getLinkId() + ", userId=" + this.getUserId() + ", memberType=" + this.getMemberType() + ", userType=" + this.getUserType() + ", branchId=" + this.getBranchId() + ", jobId=" + this.getJobId() + ", job2=" + this.getJob2() + ", job3=" + this.getJob3() + ", mobile=" + this.getMobile() + ", companyName=" + this.getCompanyName() + ", username=" + this.getUsername() + ", memberTag=" + this.getMemberTag() + ")";
    }
}
