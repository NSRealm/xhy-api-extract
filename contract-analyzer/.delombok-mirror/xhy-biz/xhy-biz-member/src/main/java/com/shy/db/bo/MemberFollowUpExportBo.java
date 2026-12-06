package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelProperty;
import java.util.Date;

public class MemberFollowUpExportBo {
    @ExcelProperty("跟进时间")
    private Date publishTime;
    @ExcelProperty("会员名称")
    private String memberName;
    @ExcelProperty("会员职务")
    private String jobName;
    @ExcelProperty("跟进人")
    private String adminName;

    public MemberFollowUpExportBo() {
    }

    public Date getPublishTime() {
        return this.publishTime;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getAdminName() {
        return this.adminName;
    }

    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setAdminName(final String adminName) {
        this.adminName = adminName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberFollowUpExportBo)) return false;
        final MemberFollowUpExportBo other = (MemberFollowUpExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$adminName = this.getAdminName();
        final Object other$adminName = other.getAdminName();
        if (this$adminName == null ? other$adminName != null : !this$adminName.equals(other$adminName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberFollowUpExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $adminName = this.getAdminName();
        result = result * PRIME + ($adminName == null ? 43 : $adminName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberFollowUpExportBo(publishTime=" + this.getPublishTime() + ", memberName=" + this.getMemberName() + ", jobName=" + this.getJobName() + ", adminName=" + this.getAdminName() + ")";
    }
}
