package com.shy.db.bo;

import com.shy.common.bo.UserBo;
import java.util.Date;
import java.util.List;

/**
 * @author zhaoli
 */
public class CompanyMembersBo {
    private Long memberId;
    /**
     * 单位会员对应的公司id：拆分查询时用于把"已报名单位（公司维度）"与单位会员行对齐
     */
    private Long companyId;
    private String jobName;
    private String companyName;
    private Date registrationTime;
    private Date checkTime;
    private Date checkOutTime;
    private Long adminId;
    private String adminName;
    private List<UserBo> users;

    public CompanyMembersBo() {
    }

    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 单位会员对应的公司id：拆分查询时用于把"已报名单位（公司维度）"与单位会员行对齐
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public Date getRegistrationTime() {
        return this.registrationTime;
    }

    public Date getCheckTime() {
        return this.checkTime;
    }

    public Date getCheckOutTime() {
        return this.checkOutTime;
    }

    public Long getAdminId() {
        return this.adminId;
    }

    public String getAdminName() {
        return this.adminName;
    }

    public List<UserBo> getUsers() {
        return this.users;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 单位会员对应的公司id：拆分查询时用于把"已报名单位（公司维度）"与单位会员行对齐
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setRegistrationTime(final Date registrationTime) {
        this.registrationTime = registrationTime;
    }

    public void setCheckTime(final Date checkTime) {
        this.checkTime = checkTime;
    }

    public void setCheckOutTime(final Date checkOutTime) {
        this.checkOutTime = checkOutTime;
    }

    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    public void setAdminName(final String adminName) {
        this.adminName = adminName;
    }

    public void setUsers(final List<UserBo> users) {
        this.users = users;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanyMembersBo)) return false;
        final CompanyMembersBo other = (CompanyMembersBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$registrationTime = this.getRegistrationTime();
        final Object other$registrationTime = other.getRegistrationTime();
        if (this$registrationTime == null ? other$registrationTime != null : !this$registrationTime.equals(other$registrationTime)) return false;
        final Object this$checkTime = this.getCheckTime();
        final Object other$checkTime = other.getCheckTime();
        if (this$checkTime == null ? other$checkTime != null : !this$checkTime.equals(other$checkTime)) return false;
        final Object this$checkOutTime = this.getCheckOutTime();
        final Object other$checkOutTime = other.getCheckOutTime();
        if (this$checkOutTime == null ? other$checkOutTime != null : !this$checkOutTime.equals(other$checkOutTime)) return false;
        final Object this$adminName = this.getAdminName();
        final Object other$adminName = other.getAdminName();
        if (this$adminName == null ? other$adminName != null : !this$adminName.equals(other$adminName)) return false;
        final Object this$users = this.getUsers();
        final Object other$users = other.getUsers();
        if (this$users == null ? other$users != null : !this$users.equals(other$users)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanyMembersBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $registrationTime = this.getRegistrationTime();
        result = result * PRIME + ($registrationTime == null ? 43 : $registrationTime.hashCode());
        final Object $checkTime = this.getCheckTime();
        result = result * PRIME + ($checkTime == null ? 43 : $checkTime.hashCode());
        final Object $checkOutTime = this.getCheckOutTime();
        result = result * PRIME + ($checkOutTime == null ? 43 : $checkOutTime.hashCode());
        final Object $adminName = this.getAdminName();
        result = result * PRIME + ($adminName == null ? 43 : $adminName.hashCode());
        final Object $users = this.getUsers();
        result = result * PRIME + ($users == null ? 43 : $users.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanyMembersBo(memberId=" + this.getMemberId() + ", companyId=" + this.getCompanyId() + ", jobName=" + this.getJobName() + ", companyName=" + this.getCompanyName() + ", registrationTime=" + this.getRegistrationTime() + ", checkTime=" + this.getCheckTime() + ", checkOutTime=" + this.getCheckOutTime() + ", adminId=" + this.getAdminId() + ", adminName=" + this.getAdminName() + ", users=" + this.getUsers() + ")";
    }
}
