package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import java.util.Date;

/**
 * 历届成员导入 DTO
 *
 * @author PC
 */
public class SessionMemberImportDto {
    @ExcelProperty("任职")
    private String jobName;
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("手机号")
    private String mobile;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("单位职务")
    private String companyJob;
    @ExcelProperty("开始时间")
    private Date startTime;
    @ExcelProperty("结束时间")
    private Date endTime;
    @ExcelProperty("排序")
    private Integer sortOrder;

    public SessionMemberImportDto() {
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SessionMemberImportDto)) return false;
        final SessionMemberImportDto other = (SessionMemberImportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SessionMemberImportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SessionMemberImportDto(jobName=" + this.getJobName() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", sortOrder=" + this.getSortOrder() + ")";
    }
}
