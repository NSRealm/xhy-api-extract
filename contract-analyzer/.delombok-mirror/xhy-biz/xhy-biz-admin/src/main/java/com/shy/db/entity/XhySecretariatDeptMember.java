package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 秘书处部门成员（禅道 #4063）。
 * <p>
 * 只存「哪个人在哪个部门、担任什么部门职务」；姓名与手机号不冗余，实时取 {@code xhy_user}，
 * 避免用户改名后部门页显示旧值（两处数据不一致）。
 */
@Table(name = "`xhy_secretariat_dept_member`")
public class XhySecretariatDeptMember implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 部门id（xhy_secretariat_dept.id）
     */
    @Column(name = "`dept_id`")
    private Long deptId;
    /**
     * 系统用户id（xhy_user.id）：部门成员只能从系统已有用户中搜索选择，不做建档
     */
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 部门职务：自由文本（如「部长」「干事」），与「职务设置」的 zp_job 无关
     */
    @Column(name = "`dept_job`")
    private String deptJob;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhySecretariatDeptMember() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 部门id（xhy_secretariat_dept.id）
     */
    public Long getDeptId() {
        return this.deptId;
    }

    /**
     * 系统用户id（xhy_user.id）：部门成员只能从系统已有用户中搜索选择，不做建档
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 部门职务：自由文本（如「部长」「干事」），与「职务设置」的 zp_job 无关
     */
    public String getDeptJob() {
        return this.deptJob;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 部门id（xhy_secretariat_dept.id）
     */
    public void setDeptId(final Long deptId) {
        this.deptId = deptId;
    }

    /**
     * 系统用户id（xhy_user.id）：部门成员只能从系统已有用户中搜索选择，不做建档
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 部门职务：自由文本（如「部长」「干事」），与「职务设置」的 zp_job 无关
     */
    public void setDeptJob(final String deptJob) {
        this.deptJob = deptJob;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySecretariatDeptMember)) return false;
        final XhySecretariatDeptMember other = (XhySecretariatDeptMember) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$deptId = this.getDeptId();
        final Object other$deptId = other.getDeptId();
        if (this$deptId == null ? other$deptId != null : !this$deptId.equals(other$deptId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$deptJob = this.getDeptJob();
        final Object other$deptJob = other.getDeptJob();
        if (this$deptJob == null ? other$deptJob != null : !this$deptJob.equals(other$deptJob)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySecretariatDeptMember;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $deptId = this.getDeptId();
        result = result * PRIME + ($deptId == null ? 43 : $deptId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $deptJob = this.getDeptJob();
        result = result * PRIME + ($deptJob == null ? 43 : $deptJob.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySecretariatDeptMember(id=" + this.getId() + ", shId=" + this.getShId() + ", deptId=" + this.getDeptId() + ", userId=" + this.getUserId() + ", deptJob=" + this.getDeptJob() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
