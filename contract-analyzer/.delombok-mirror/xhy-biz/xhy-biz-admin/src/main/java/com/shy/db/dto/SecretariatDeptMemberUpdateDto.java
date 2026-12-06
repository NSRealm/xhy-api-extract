package com.shy.db.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 编辑部门成员入参（禅道 #4063）：只允许改「部门职务」。
 * <p>
 * 姓名/手机号是系统用户主数据，改动入口在 用户管理，不在部门页 —— 避免在部门页误改主数据、把别人的账号换绑。
 * 协会 id 由 Controller 从登录态取，不放进 body。
 */
public class SecretariatDeptMemberUpdateDto {
    @NotBlank(message = "部门职务不能为空")
    @Size(max = 50, message = "部门职务不能超过50个字符")
    private String deptJob;

    public SecretariatDeptMemberUpdateDto() {
    }

    public String getDeptJob() {
        return this.deptJob;
    }

    public void setDeptJob(final String deptJob) {
        this.deptJob = deptJob;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SecretariatDeptMemberUpdateDto)) return false;
        final SecretariatDeptMemberUpdateDto other = (SecretariatDeptMemberUpdateDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$deptJob = this.getDeptJob();
        final Object other$deptJob = other.getDeptJob();
        if (this$deptJob == null ? other$deptJob != null : !this$deptJob.equals(other$deptJob)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SecretariatDeptMemberUpdateDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $deptJob = this.getDeptJob();
        result = result * PRIME + ($deptJob == null ? 43 : $deptJob.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SecretariatDeptMemberUpdateDto(deptJob=" + this.getDeptJob() + ")";
    }
}
