package com.shy.db.vo;

/**
 * 部门成员列表行（console 成员管理页）。
 * <p>
 * username / mobile 来自 xhy_user（不冗余在成员表），因此用户改名后这里自动跟随。
 */
public class SecretariatDeptMemberVo {
    /**
     * 成员行id（xhy_secretariat_dept_member.id），编辑/移除用
     */
    private Long id;
    private Long deptId;
    /**
     * 系统用户id，供前端判重与后续扩展使用
     */
    private Long userId;
    /**
     * 部门职务
     */
    private String deptJob;
    private String username;
    private String mobile;

    public SecretariatDeptMemberVo() {
    }

    /**
     * 成员行id（xhy_secretariat_dept_member.id），编辑/移除用
     */
    public Long getId() {
        return this.id;
    }

    public Long getDeptId() {
        return this.deptId;
    }

    /**
     * 系统用户id，供前端判重与后续扩展使用
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 部门职务
     */
    public String getDeptJob() {
        return this.deptJob;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    /**
     * 成员行id（xhy_secretariat_dept_member.id），编辑/移除用
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setDeptId(final Long deptId) {
        this.deptId = deptId;
    }

    /**
     * 系统用户id，供前端判重与后续扩展使用
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 部门职务
     */
    public void setDeptJob(final String deptJob) {
        this.deptJob = deptJob;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SecretariatDeptMemberVo)) return false;
        final SecretariatDeptMemberVo other = (SecretariatDeptMemberVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$deptId = this.getDeptId();
        final Object other$deptId = other.getDeptId();
        if (this$deptId == null ? other$deptId != null : !this$deptId.equals(other$deptId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$deptJob = this.getDeptJob();
        final Object other$deptJob = other.getDeptJob();
        if (this$deptJob == null ? other$deptJob != null : !this$deptJob.equals(other$deptJob)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SecretariatDeptMemberVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $deptId = this.getDeptId();
        result = result * PRIME + ($deptId == null ? 43 : $deptId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $deptJob = this.getDeptJob();
        result = result * PRIME + ($deptJob == null ? 43 : $deptJob.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SecretariatDeptMemberVo(id=" + this.getId() + ", deptId=" + this.getDeptId() + ", userId=" + this.getUserId() + ", deptJob=" + this.getDeptJob() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ")";
    }
}
