package com.shy.db.vo;

public class ZpMyJobList {
    private String jobName;
    private Integer jobId;
    private Integer job2;
    private Integer job3;
    private Integer jobCode;
    private Integer jobCode2;
    private Integer jobCode3;
    private String branchName;
    private Integer jobLevel;
    private Integer branchId;
    private Integer memberLevel;
    private Integer roleCode;
    private Integer branchType;

    public ZpMyJobList() {
    }

    public String getJobName() {
        return this.jobName;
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

    public Integer getJobCode() {
        return this.jobCode;
    }

    public Integer getJobCode2() {
        return this.jobCode2;
    }

    public Integer getJobCode3() {
        return this.jobCode3;
    }

    public String getBranchName() {
        return this.branchName;
    }

    public Integer getJobLevel() {
        return this.jobLevel;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public Integer getMemberLevel() {
        return this.memberLevel;
    }

    public Integer getRoleCode() {
        return this.roleCode;
    }

    public Integer getBranchType() {
        return this.branchType;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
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

    public void setJobCode(final Integer jobCode) {
        this.jobCode = jobCode;
    }

    public void setJobCode2(final Integer jobCode2) {
        this.jobCode2 = jobCode2;
    }

    public void setJobCode3(final Integer jobCode3) {
        this.jobCode3 = jobCode3;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setJobLevel(final Integer jobLevel) {
        this.jobLevel = jobLevel;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setMemberLevel(final Integer memberLevel) {
        this.memberLevel = memberLevel;
    }

    public void setRoleCode(final Integer roleCode) {
        this.roleCode = roleCode;
    }

    public void setBranchType(final Integer branchType) {
        this.branchType = branchType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpMyJobList)) return false;
        final ZpMyJobList other = (ZpMyJobList) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$job2 = this.getJob2();
        final Object other$job2 = other.getJob2();
        if (this$job2 == null ? other$job2 != null : !this$job2.equals(other$job2)) return false;
        final Object this$job3 = this.getJob3();
        final Object other$job3 = other.getJob3();
        if (this$job3 == null ? other$job3 != null : !this$job3.equals(other$job3)) return false;
        final Object this$jobCode = this.getJobCode();
        final Object other$jobCode = other.getJobCode();
        if (this$jobCode == null ? other$jobCode != null : !this$jobCode.equals(other$jobCode)) return false;
        final Object this$jobCode2 = this.getJobCode2();
        final Object other$jobCode2 = other.getJobCode2();
        if (this$jobCode2 == null ? other$jobCode2 != null : !this$jobCode2.equals(other$jobCode2)) return false;
        final Object this$jobCode3 = this.getJobCode3();
        final Object other$jobCode3 = other.getJobCode3();
        if (this$jobCode3 == null ? other$jobCode3 != null : !this$jobCode3.equals(other$jobCode3)) return false;
        final Object this$jobLevel = this.getJobLevel();
        final Object other$jobLevel = other.getJobLevel();
        if (this$jobLevel == null ? other$jobLevel != null : !this$jobLevel.equals(other$jobLevel)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$memberLevel = this.getMemberLevel();
        final Object other$memberLevel = other.getMemberLevel();
        if (this$memberLevel == null ? other$memberLevel != null : !this$memberLevel.equals(other$memberLevel)) return false;
        final Object this$roleCode = this.getRoleCode();
        final Object other$roleCode = other.getRoleCode();
        if (this$roleCode == null ? other$roleCode != null : !this$roleCode.equals(other$roleCode)) return false;
        final Object this$branchType = this.getBranchType();
        final Object other$branchType = other.getBranchType();
        if (this$branchType == null ? other$branchType != null : !this$branchType.equals(other$branchType)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpMyJobList;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $job2 = this.getJob2();
        result = result * PRIME + ($job2 == null ? 43 : $job2.hashCode());
        final Object $job3 = this.getJob3();
        result = result * PRIME + ($job3 == null ? 43 : $job3.hashCode());
        final Object $jobCode = this.getJobCode();
        result = result * PRIME + ($jobCode == null ? 43 : $jobCode.hashCode());
        final Object $jobCode2 = this.getJobCode2();
        result = result * PRIME + ($jobCode2 == null ? 43 : $jobCode2.hashCode());
        final Object $jobCode3 = this.getJobCode3();
        result = result * PRIME + ($jobCode3 == null ? 43 : $jobCode3.hashCode());
        final Object $jobLevel = this.getJobLevel();
        result = result * PRIME + ($jobLevel == null ? 43 : $jobLevel.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $memberLevel = this.getMemberLevel();
        result = result * PRIME + ($memberLevel == null ? 43 : $memberLevel.hashCode());
        final Object $roleCode = this.getRoleCode();
        result = result * PRIME + ($roleCode == null ? 43 : $roleCode.hashCode());
        final Object $branchType = this.getBranchType();
        result = result * PRIME + ($branchType == null ? 43 : $branchType.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpMyJobList(jobName=" + this.getJobName() + ", jobId=" + this.getJobId() + ", job2=" + this.getJob2() + ", job3=" + this.getJob3() + ", jobCode=" + this.getJobCode() + ", jobCode2=" + this.getJobCode2() + ", jobCode3=" + this.getJobCode3() + ", branchName=" + this.getBranchName() + ", jobLevel=" + this.getJobLevel() + ", branchId=" + this.getBranchId() + ", memberLevel=" + this.getMemberLevel() + ", roleCode=" + this.getRoleCode() + ", branchType=" + this.getBranchType() + ")";
    }
}
