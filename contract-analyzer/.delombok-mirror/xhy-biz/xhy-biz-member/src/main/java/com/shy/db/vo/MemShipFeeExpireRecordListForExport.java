package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import java.math.BigDecimal;
import java.util.Date;

public class MemShipFeeExpireRecordListForExport {
    @ExcelProperty("单位")
    private String companyName;
    @ExcelProperty("负责人")
    private String username;
    @ExcelProperty("单位职务")
    private String companyJob;
    @ExcelProperty("手机号")
    private String mobile;
    @ExcelProperty("会员等级")
    private String jobName;
    @ExcelProperty("会费标准")
    private BigDecimal membershipFees;
    @ExcelProperty("已缴费至")
    private Date payedTo;
    @ExcelProperty("状态")
    private String status;
    @ExcelProperty("跟进人")
    private String adminName;
    @ExcelProperty("跟进时间")
    private Date followTime;

    public MemShipFeeExpireRecordListForExport() {
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getUsername() {
        return this.username;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getJobName() {
        return this.jobName;
    }

    public BigDecimal getMembershipFees() {
        return this.membershipFees;
    }

    public Date getPayedTo() {
        return this.payedTo;
    }

    public String getStatus() {
        return this.status;
    }

    public String getAdminName() {
        return this.adminName;
    }

    public Date getFollowTime() {
        return this.followTime;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setMembershipFees(final BigDecimal membershipFees) {
        this.membershipFees = membershipFees;
    }

    public void setPayedTo(final Date payedTo) {
        this.payedTo = payedTo;
    }

    public void setStatus(final String status) {
        this.status = status;
    }

    public void setAdminName(final String adminName) {
        this.adminName = adminName;
    }

    public void setFollowTime(final Date followTime) {
        this.followTime = followTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemShipFeeExpireRecordListForExport)) return false;
        final MemShipFeeExpireRecordListForExport other = (MemShipFeeExpireRecordListForExport) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$membershipFees = this.getMembershipFees();
        final Object other$membershipFees = other.getMembershipFees();
        if (this$membershipFees == null ? other$membershipFees != null : !this$membershipFees.equals(other$membershipFees)) return false;
        final Object this$payedTo = this.getPayedTo();
        final Object other$payedTo = other.getPayedTo();
        if (this$payedTo == null ? other$payedTo != null : !this$payedTo.equals(other$payedTo)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$adminName = this.getAdminName();
        final Object other$adminName = other.getAdminName();
        if (this$adminName == null ? other$adminName != null : !this$adminName.equals(other$adminName)) return false;
        final Object this$followTime = this.getFollowTime();
        final Object other$followTime = other.getFollowTime();
        if (this$followTime == null ? other$followTime != null : !this$followTime.equals(other$followTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemShipFeeExpireRecordListForExport;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $membershipFees = this.getMembershipFees();
        result = result * PRIME + ($membershipFees == null ? 43 : $membershipFees.hashCode());
        final Object $payedTo = this.getPayedTo();
        result = result * PRIME + ($payedTo == null ? 43 : $payedTo.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $adminName = this.getAdminName();
        result = result * PRIME + ($adminName == null ? 43 : $adminName.hashCode());
        final Object $followTime = this.getFollowTime();
        result = result * PRIME + ($followTime == null ? 43 : $followTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemShipFeeExpireRecordListForExport(companyName=" + this.getCompanyName() + ", username=" + this.getUsername() + ", companyJob=" + this.getCompanyJob() + ", mobile=" + this.getMobile() + ", jobName=" + this.getJobName() + ", membershipFees=" + this.getMembershipFees() + ", payedTo=" + this.getPayedTo() + ", status=" + this.getStatus() + ", adminName=" + this.getAdminName() + ", followTime=" + this.getFollowTime() + ")";
    }
}
