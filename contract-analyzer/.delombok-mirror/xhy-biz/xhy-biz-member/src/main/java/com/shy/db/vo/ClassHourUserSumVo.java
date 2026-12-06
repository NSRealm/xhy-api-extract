package com.shy.db.vo;

import java.math.BigDecimal;

/**
 * 学时导出取数结果：按「用户」汇总学时（一人一行）。
 * 学时是该用户全部未删除流水之和，与学员列表的「累计学时」同一口径。
 */
public class ClassHourUserSumVo {
    private Long userId;
    private String username;
    private String mobile;
    private String companyName;
    private String companyJob;
    private BigDecimal classHours;

    public ClassHourUserSumVo() {
    }

    public Long getUserId() {
        return this.userId;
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

    public BigDecimal getClassHours() {
        return this.classHours;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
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

    public void setClassHours(final BigDecimal classHours) {
        this.classHours = classHours;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ClassHourUserSumVo)) return false;
        final ClassHourUserSumVo other = (ClassHourUserSumVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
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
        final Object this$classHours = this.getClassHours();
        final Object other$classHours = other.getClassHours();
        if (this$classHours == null ? other$classHours != null : !this$classHours.equals(other$classHours)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ClassHourUserSumVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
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
        return "ClassHourUserSumVo(userId=" + this.getUserId() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", classHours=" + this.getClassHours() + ")";
    }
}
