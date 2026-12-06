package com.shy.db.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 新增/编辑部门入参（禅道 #4063）。编辑时部门id走 path，body 只需 deptName。
 * 协会 id 由 Controller 从登录态取，不放进 body。
 */
public class SecretariatDeptSaveDto {
    @NotBlank(message = "部门名称不能为空")
    @Size(max = 50, message = "部门名称不能超过50个字符")
    private String deptName;

    public SecretariatDeptSaveDto() {
    }

    public String getDeptName() {
        return this.deptName;
    }

    public void setDeptName(final String deptName) {
        this.deptName = deptName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SecretariatDeptSaveDto)) return false;
        final SecretariatDeptSaveDto other = (SecretariatDeptSaveDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$deptName = this.getDeptName();
        final Object other$deptName = other.getDeptName();
        if (this$deptName == null ? other$deptName != null : !this$deptName.equals(other$deptName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SecretariatDeptSaveDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $deptName = this.getDeptName();
        result = result * PRIME + ($deptName == null ? 43 : $deptName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SecretariatDeptSaveDto(deptName=" + this.getDeptName() + ")";
    }
}
