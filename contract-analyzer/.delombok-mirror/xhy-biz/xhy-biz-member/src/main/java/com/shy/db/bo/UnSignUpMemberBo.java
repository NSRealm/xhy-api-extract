package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelProperty;

/**
 * @desc 未报名导出字段
 */
public class UnSignUpMemberBo {
    @ExcelProperty("手机号码")
    private String mobile;
    @ExcelProperty("会员身份")
    private String jobName;
    @ExcelProperty("会员类型")
    private String memberType;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("单位职责")
    private String companyJob;
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("性别")
    private String gender;
    @ExcelProperty("身份证号")
    private String idCard;

    public UnSignUpMemberBo() {
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getMemberType() {
        return this.memberType;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getUsername() {
        return this.username;
    }

    public String getGender() {
        return this.gender;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setMemberType(final String memberType) {
        this.memberType = memberType;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setGender(final String gender) {
        this.gender = gender;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UnSignUpMemberBo)) return false;
        final UnSignUpMemberBo other = (UnSignUpMemberBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UnSignUpMemberBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UnSignUpMemberBo(mobile=" + this.getMobile() + ", jobName=" + this.getJobName() + ", memberType=" + this.getMemberType() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", username=" + this.getUsername() + ", gender=" + this.getGender() + ", idCard=" + this.getIdCard() + ")";
    }
}
