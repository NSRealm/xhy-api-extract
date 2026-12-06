package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import java.util.Date;

/**
 * 积分明细导出数据。
 */
public class UserPointExportDto {
    @ExcelProperty("会员主体")
    private String memberName;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("手机号")
    private String mobile;
    @ExcelProperty("单位职务")
    private String companyJob;
    @ExcelProperty("积分事项")
    private String pointContent;
    @ExcelProperty("加分依据")
    private String ruleTitle;
    @ExcelProperty("时间")
    @DateTimeFormat("yyyy/MM/dd HH:mm:ss")
    private Date eventTime;
    @ExcelProperty("有效期至")
    @DateTimeFormat("yyyy/MM/dd HH:mm:ss")
    private Date expireTime;
    @ExcelProperty("状态")
    private String status;
    @ExcelProperty("积分")
    private Float point;

    public UserPointExportDto() {
    }

    public String getMemberName() {
        return this.memberName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getPointContent() {
        return this.pointContent;
    }

    public String getRuleTitle() {
        return this.ruleTitle;
    }

    public Date getEventTime() {
        return this.eventTime;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    public String getStatus() {
        return this.status;
    }

    public Float getPoint() {
        return this.point;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setPointContent(final String pointContent) {
        this.pointContent = pointContent;
    }

    public void setRuleTitle(final String ruleTitle) {
        this.ruleTitle = ruleTitle;
    }

    public void setEventTime(final Date eventTime) {
        this.eventTime = eventTime;
    }

    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    public void setStatus(final String status) {
        this.status = status;
    }

    public void setPoint(final Float point) {
        this.point = point;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserPointExportDto)) return false;
        final UserPointExportDto other = (UserPointExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$point = this.getPoint();
        final Object other$point = other.getPoint();
        if (this$point == null ? other$point != null : !this$point.equals(other$point)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$pointContent = this.getPointContent();
        final Object other$pointContent = other.getPointContent();
        if (this$pointContent == null ? other$pointContent != null : !this$pointContent.equals(other$pointContent)) return false;
        final Object this$ruleTitle = this.getRuleTitle();
        final Object other$ruleTitle = other.getRuleTitle();
        if (this$ruleTitle == null ? other$ruleTitle != null : !this$ruleTitle.equals(other$ruleTitle)) return false;
        final Object this$eventTime = this.getEventTime();
        final Object other$eventTime = other.getEventTime();
        if (this$eventTime == null ? other$eventTime != null : !this$eventTime.equals(other$eventTime)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserPointExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $point = this.getPoint();
        result = result * PRIME + ($point == null ? 43 : $point.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $pointContent = this.getPointContent();
        result = result * PRIME + ($pointContent == null ? 43 : $pointContent.hashCode());
        final Object $ruleTitle = this.getRuleTitle();
        result = result * PRIME + ($ruleTitle == null ? 43 : $ruleTitle.hashCode());
        final Object $eventTime = this.getEventTime();
        result = result * PRIME + ($eventTime == null ? 43 : $eventTime.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserPointExportDto(memberName=" + this.getMemberName() + ", companyName=" + this.getCompanyName() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", companyJob=" + this.getCompanyJob() + ", pointContent=" + this.getPointContent() + ", ruleTitle=" + this.getRuleTitle() + ", eventTime=" + this.getEventTime() + ", expireTime=" + this.getExpireTime() + ", status=" + this.getStatus() + ", point=" + this.getPoint() + ")";
    }
}
