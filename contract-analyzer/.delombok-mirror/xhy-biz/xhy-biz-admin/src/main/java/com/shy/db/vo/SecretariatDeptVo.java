package com.shy.db.vo;

import java.util.Date;

/**
 * 部门列表行（console 部门管理页）。
 */
public class SecretariatDeptVo {
    /**
     * 部门id（xhy_secretariat_dept.id）
     */
    private Long id;
    private String deptName;
    /**
     * 成员数：该部门未删除成员数，由列表 SQL 一次分组聚合带出，避免逐个 count
     */
    private Integer memberCount;
    private Date createTime;

    public SecretariatDeptVo() {
    }

    /**
     * 部门id（xhy_secretariat_dept.id）
     */
    public Long getId() {
        return this.id;
    }

    public String getDeptName() {
        return this.deptName;
    }

    /**
     * 成员数：该部门未删除成员数，由列表 SQL 一次分组聚合带出，避免逐个 count
     */
    public Integer getMemberCount() {
        return this.memberCount;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 部门id（xhy_secretariat_dept.id）
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setDeptName(final String deptName) {
        this.deptName = deptName;
    }

    /**
     * 成员数：该部门未删除成员数，由列表 SQL 一次分组聚合带出，避免逐个 count
     */
    public void setMemberCount(final Integer memberCount) {
        this.memberCount = memberCount;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SecretariatDeptVo)) return false;
        final SecretariatDeptVo other = (SecretariatDeptVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$memberCount = this.getMemberCount();
        final Object other$memberCount = other.getMemberCount();
        if (this$memberCount == null ? other$memberCount != null : !this$memberCount.equals(other$memberCount)) return false;
        final Object this$deptName = this.getDeptName();
        final Object other$deptName = other.getDeptName();
        if (this$deptName == null ? other$deptName != null : !this$deptName.equals(other$deptName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SecretariatDeptVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $memberCount = this.getMemberCount();
        result = result * PRIME + ($memberCount == null ? 43 : $memberCount.hashCode());
        final Object $deptName = this.getDeptName();
        result = result * PRIME + ($deptName == null ? 43 : $deptName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SecretariatDeptVo(id=" + this.getId() + ", deptName=" + this.getDeptName() + ", memberCount=" + this.getMemberCount() + ", createTime=" + this.getCreateTime() + ")";
    }
}
