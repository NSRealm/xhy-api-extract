package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import java.util.Date;

/**
 * @author lxl
 * @Description 个人会员报名信息
 * @createTime 2024年04月16日 15:51:00
 */
public class PersonalMemberSignUpInfo {
    @ExcelProperty("会员等级")
    private String jobName;
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("手机号")
    private String mobile;
    @ExcelProperty("报名时间")
    private Date registerTime;
    @ExcelProperty("签到时间")
    private Date checkTime;
    @ExcelIgnore
    private Long memberId;
    @ExcelIgnore
    private Long userId;

    public PersonalMemberSignUpInfo() {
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

    public Date getRegisterTime() {
        return this.registerTime;
    }

    public Date getCheckTime() {
        return this.checkTime;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getUserId() {
        return this.userId;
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

    public void setRegisterTime(final Date registerTime) {
        this.registerTime = registerTime;
    }

    public void setCheckTime(final Date checkTime) {
        this.checkTime = checkTime;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PersonalMemberSignUpInfo)) return false;
        final PersonalMemberSignUpInfo other = (PersonalMemberSignUpInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$registerTime = this.getRegisterTime();
        final Object other$registerTime = other.getRegisterTime();
        if (this$registerTime == null ? other$registerTime != null : !this$registerTime.equals(other$registerTime)) return false;
        final Object this$checkTime = this.getCheckTime();
        final Object other$checkTime = other.getCheckTime();
        if (this$checkTime == null ? other$checkTime != null : !this$checkTime.equals(other$checkTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PersonalMemberSignUpInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $registerTime = this.getRegisterTime();
        result = result * PRIME + ($registerTime == null ? 43 : $registerTime.hashCode());
        final Object $checkTime = this.getCheckTime();
        result = result * PRIME + ($checkTime == null ? 43 : $checkTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PersonalMemberSignUpInfo(jobName=" + this.getJobName() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", registerTime=" + this.getRegisterTime() + ", checkTime=" + this.getCheckTime() + ", memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ")";
    }
}
