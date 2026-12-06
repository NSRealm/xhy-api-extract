package com.shy.db.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 添加部门成员入参（禅道 #4063）。
 * <p>
 * 只接受 {@code userId}：成员必须是从系统已有用户里搜索选择出来的，本期不做建档
 * （姓名/手机号由后端实时取 xhy_user，不由前端提交，避免出现"部门填的名字"与用户主数据不一致）。
 * 协会 id 由 Controller 从登录态取，不放进 body。
 */
public class SecretariatDeptMemberSaveDto {
    @NotNull(message = "请选择用户")
    private Long userId;
    @NotBlank(message = "部门职务不能为空")
    @Size(max = 50, message = "部门职务不能超过50个字符")
    private String deptJob;

    public SecretariatDeptMemberSaveDto() {
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getDeptJob() {
        return this.deptJob;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setDeptJob(final String deptJob) {
        this.deptJob = deptJob;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SecretariatDeptMemberSaveDto)) return false;
        final SecretariatDeptMemberSaveDto other = (SecretariatDeptMemberSaveDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$deptJob = this.getDeptJob();
        final Object other$deptJob = other.getDeptJob();
        if (this$deptJob == null ? other$deptJob != null : !this$deptJob.equals(other$deptJob)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SecretariatDeptMemberSaveDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $deptJob = this.getDeptJob();
        result = result * PRIME + ($deptJob == null ? 43 : $deptJob.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SecretariatDeptMemberSaveDto(userId=" + this.getUserId() + ", deptJob=" + this.getDeptJob() + ")";
    }
}
