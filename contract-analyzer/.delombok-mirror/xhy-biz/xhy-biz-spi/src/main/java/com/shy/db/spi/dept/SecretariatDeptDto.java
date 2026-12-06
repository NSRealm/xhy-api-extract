package com.shy.db.spi.dept;

/**
 * 部门简要信息（跨域只读契约用，避免流程域依赖部门实体）。
 */
public class SecretariatDeptDto {
    /**
     * 部门id（xhy_secretariat_dept.id；与 xhy_process_group.id 同源雪花）
     */
    private Long id;
    private String deptName;

    public SecretariatDeptDto() {
    }

    /**
     * 部门id（xhy_secretariat_dept.id；与 xhy_process_group.id 同源雪花）
     */
    public Long getId() {
        return this.id;
    }

    public String getDeptName() {
        return this.deptName;
    }

    /**
     * 部门id（xhy_secretariat_dept.id；与 xhy_process_group.id 同源雪花）
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setDeptName(final String deptName) {
        this.deptName = deptName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SecretariatDeptDto)) return false;
        final SecretariatDeptDto other = (SecretariatDeptDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$deptName = this.getDeptName();
        final Object other$deptName = other.getDeptName();
        if (this$deptName == null ? other$deptName != null : !this$deptName.equals(other$deptName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SecretariatDeptDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $deptName = this.getDeptName();
        result = result * PRIME + ($deptName == null ? 43 : $deptName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SecretariatDeptDto(id=" + this.getId() + ", deptName=" + this.getDeptName() + ")";
    }
}
