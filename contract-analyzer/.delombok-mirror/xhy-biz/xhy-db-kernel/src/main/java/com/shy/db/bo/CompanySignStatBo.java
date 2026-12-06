package com.shy.db.bo;

import java.util.Date;

/**
 * 参会者列表「单位视图」的单位维度统计行。
 * <p>按 company_id 聚合报名记录得到人数与时间，会员等级/管理员由拆分查询回填。</p>
 *
 * @author zhaoli
 */
public class CompanySignStatBo {
    /**
     * 报名单位 id（xhy_sign_up_user.company_id）
     */
    private Long companyId;
    /**
     * 单位名称（报名时的快照，同一单位多人报名取任一非空值）
     */
    private String companyName;
    /**
     * 会员等级名称（单位会籍 zp_job.job_name）；同一单位多条会籍时按等级顺序用「,」拼接；空 = 非会员单位
     */
    private String jobName;
    /**
     * 报名人数（该单位报名成功记录数）
     */
    private Integer registerNum;
    /**
     * 最早报名时间
     */
    private Date registrationTime;
    /**
     * 最早签到时间（无人签到则为空）
     */
    private Date checkTime;
    /**
     * 单位会籍的会员管理员（xhy_member.admin_id）；空 = 非会员单位
     */
    private Long adminId;
    /**
     * 会员管理员姓名（由 activity 域批量回填）
     */
    private String adminName;

    public CompanySignStatBo() {
    }

    /**
     * 报名单位 id（xhy_sign_up_user.company_id）
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 单位名称（报名时的快照，同一单位多人报名取任一非空值）
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 会员等级名称（单位会籍 zp_job.job_name）；同一单位多条会籍时按等级顺序用「,」拼接；空 = 非会员单位
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 报名人数（该单位报名成功记录数）
     */
    public Integer getRegisterNum() {
        return this.registerNum;
    }

    /**
     * 最早报名时间
     */
    public Date getRegistrationTime() {
        return this.registrationTime;
    }

    /**
     * 最早签到时间（无人签到则为空）
     */
    public Date getCheckTime() {
        return this.checkTime;
    }

    /**
     * 单位会籍的会员管理员（xhy_member.admin_id）；空 = 非会员单位
     */
    public Long getAdminId() {
        return this.adminId;
    }

    /**
     * 会员管理员姓名（由 activity 域批量回填）
     */
    public String getAdminName() {
        return this.adminName;
    }

    /**
     * 报名单位 id（xhy_sign_up_user.company_id）
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 单位名称（报名时的快照，同一单位多人报名取任一非空值）
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 会员等级名称（单位会籍 zp_job.job_name）；同一单位多条会籍时按等级顺序用「,」拼接；空 = 非会员单位
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 报名人数（该单位报名成功记录数）
     */
    public void setRegisterNum(final Integer registerNum) {
        this.registerNum = registerNum;
    }

    /**
     * 最早报名时间
     */
    public void setRegistrationTime(final Date registrationTime) {
        this.registrationTime = registrationTime;
    }

    /**
     * 最早签到时间（无人签到则为空）
     */
    public void setCheckTime(final Date checkTime) {
        this.checkTime = checkTime;
    }

    /**
     * 单位会籍的会员管理员（xhy_member.admin_id）；空 = 非会员单位
     */
    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    /**
     * 会员管理员姓名（由 activity 域批量回填）
     */
    public void setAdminName(final String adminName) {
        this.adminName = adminName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanySignStatBo)) return false;
        final CompanySignStatBo other = (CompanySignStatBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$registerNum = this.getRegisterNum();
        final Object other$registerNum = other.getRegisterNum();
        if (this$registerNum == null ? other$registerNum != null : !this$registerNum.equals(other$registerNum)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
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
        return other instanceof CompanySignStatBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $registerNum = this.getRegisterNum();
        result = result * PRIME + ($registerNum == null ? 43 : $registerNum.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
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
        return "CompanySignStatBo(companyId=" + this.getCompanyId() + ", companyName=" + this.getCompanyName() + ", jobName=" + this.getJobName() + ", registerNum=" + this.getRegisterNum() + ", registrationTime=" + this.getRegistrationTime() + ", checkTime=" + this.getCheckTime() + ", adminId=" + this.getAdminId() + ", adminName=" + this.getAdminName() + ")";
    }
}
