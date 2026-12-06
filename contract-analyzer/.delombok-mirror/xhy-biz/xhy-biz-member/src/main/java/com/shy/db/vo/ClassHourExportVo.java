package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import java.math.BigDecimal;

public class ClassHourExportVo {
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("身份")
    private String identity;
    @ExcelProperty("手机号")
    private String mobile;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("单位职务")
    private String companyJob;
    @ExcelProperty("学时")
    private BigDecimal classHours;

    public ClassHourExportVo() {
    }

    public String getUsername() {
        return this.username;
    }

    public String getIdentity() {
        return this.identity;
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

    public BigDecimal getClassHours() {
        return this.classHours;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setIdentity(final String identity) {
        this.identity = identity;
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

    public void setClassHours(final BigDecimal classHours) {
        this.classHours = classHours;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ClassHourExportVo)) return false;
        final ClassHourExportVo other = (ClassHourExportVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$identity = this.getIdentity();
        final Object other$identity = other.getIdentity();
        if (this$identity == null ? other$identity != null : !this$identity.equals(other$identity)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$classHours = this.getClassHours();
        final Object other$classHours = other.getClassHours();
        if (this$classHours == null ? other$classHours != null : !this$classHours.equals(other$classHours)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ClassHourExportVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $identity = this.getIdentity();
        result = result * PRIME + ($identity == null ? 43 : $identity.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $classHours = this.getClassHours();
        result = result * PRIME + ($classHours == null ? 43 : $classHours.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ClassHourExportVo(username=" + this.getUsername() + ", identity=" + this.getIdentity() + ", mobile=" + this.getMobile() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", classHours=" + this.getClassHours() + ")";
    }
}
