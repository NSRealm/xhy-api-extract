package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;

/**
 * 参会者列表「单位视图」导出的 Excel 行。
 * <p>列与列表保持一致：单位名称 / 身份 / 报名人数 / 报名时间 / 签到时间 / 管理员。</p>
 */
public class CompanySignStatExportInfo {
    @ExcelProperty("单位名称")
    private String companyName;
    /**
     * 会员等级名称；无单位会籍时写「非会员」
     */
    @ExcelProperty("身份")
    private String jobName;
    @ExcelProperty("报名人数")
    private Integer registerNum;
    @ExcelProperty("报名时间")
    private String registrationTime;
    @ExcelProperty("签到时间")
    private String checkTime;
    @ExcelProperty("管理员")
    private String adminName;
    @ExcelIgnore
    private Long companyId;

    public CompanySignStatExportInfo() {
    }

    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 会员等级名称；无单位会籍时写「非会员」
     */
    public String getJobName() {
        return this.jobName;
    }

    public Integer getRegisterNum() {
        return this.registerNum;
    }

    public String getRegistrationTime() {
        return this.registrationTime;
    }

    public String getCheckTime() {
        return this.checkTime;
    }

    public String getAdminName() {
        return this.adminName;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 会员等级名称；无单位会籍时写「非会员」
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setRegisterNum(final Integer registerNum) {
        this.registerNum = registerNum;
    }

    public void setRegistrationTime(final String registrationTime) {
        this.registrationTime = registrationTime;
    }

    public void setCheckTime(final String checkTime) {
        this.checkTime = checkTime;
    }

    public void setAdminName(final String adminName) {
        this.adminName = adminName;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanySignStatExportInfo)) return false;
        final CompanySignStatExportInfo other = (CompanySignStatExportInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$registerNum = this.getRegisterNum();
        final Object other$registerNum = other.getRegisterNum();
        if (this$registerNum == null ? other$registerNum != null : !this$registerNum.equals(other$registerNum)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$registrationTime = this.getRegistrationTime();
        final Object other$registrationTime = other.getRegistrationTime();
        if (this$registrationTime == null ? other$registrationTime != null : !this$registrationTime.equals(other$registrationTime)) return false;
        final Object this$checkTime = this.getCheckTime();
        final Object other$checkTime = other.getCheckTime();
        if (this$checkTime == null ? other$checkTime != null : !this$checkTime.equals(other$checkTime)) return false;
        final Object this$adminName = this.getAdminName();
        final Object other$adminName = other.getAdminName();
        if (this$adminName == null ? other$adminName != null : !this$adminName.equals(other$adminName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanySignStatExportInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $registerNum = this.getRegisterNum();
        result = result * PRIME + ($registerNum == null ? 43 : $registerNum.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $registrationTime = this.getRegistrationTime();
        result = result * PRIME + ($registrationTime == null ? 43 : $registrationTime.hashCode());
        final Object $checkTime = this.getCheckTime();
        result = result * PRIME + ($checkTime == null ? 43 : $checkTime.hashCode());
        final Object $adminName = this.getAdminName();
        result = result * PRIME + ($adminName == null ? 43 : $adminName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanySignStatExportInfo(companyName=" + this.getCompanyName() + ", jobName=" + this.getJobName() + ", registerNum=" + this.getRegisterNum() + ", registrationTime=" + this.getRegistrationTime() + ", checkTime=" + this.getCheckTime() + ", adminName=" + this.getAdminName() + ", companyId=" + this.getCompanyId() + ")";
    }
}
