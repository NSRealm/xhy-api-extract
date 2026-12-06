package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 秘书处部门（禅道 #4063）。
 * <p>
 * 部门是独立业务实体，与流程用户组 {@code xhy_process_group} 无任何关联：不绑组、不投影、不做同步。
 * 它只服务于「流程节点操作人」这一处：节点上落 {@code operate_user_type='dept'} + {@code operate_user_id=部门id}。
 */
@Table(name = "`xhy_secretariat_dept`")
public class XhySecretariatDept implements Serializable {
    /**
     * 主键：由应用层 SequenceUtils.getLongSequence() 赋值（非自增）。
     * 必须与 xhy_process_group.id 同源生成 —— 待办可见范围是「自己 + 所在组id + 所在部门id」一个扁平列表，
     * 最终落到 xhy_process.operate_user IN (...) 匹配，同源才能保证两类 id 永不碰撞。
     */
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 部门名称：同协会内部门之间不重名（应用层校验）；与流程用户组名无关，允许与用户组同名。
     */
    @Column(name = "`dept_name`")
    private String deptName;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 软删标记：bit(1)，0 未删 / 1 已删
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhySecretariatDept() {
    }

    /**
     * 主键：由应用层 SequenceUtils.getLongSequence() 赋值（非自增）。
     * 必须与 xhy_process_group.id 同源生成 —— 待办可见范围是「自己 + 所在组id + 所在部门id」一个扁平列表，
     * 最终落到 xhy_process.operate_user IN (...) 匹配，同源才能保证两类 id 永不碰撞。
     */
    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 部门名称：同协会内部门之间不重名（应用层校验）；与流程用户组名无关，允许与用户组同名。
     */
    public String getDeptName() {
        return this.deptName;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 软删标记：bit(1)，0 未删 / 1 已删
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 主键：由应用层 SequenceUtils.getLongSequence() 赋值（非自增）。
     * 必须与 xhy_process_group.id 同源生成 —— 待办可见范围是「自己 + 所在组id + 所在部门id」一个扁平列表，
     * 最终落到 xhy_process.operate_user IN (...) 匹配，同源才能保证两类 id 永不碰撞。
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 部门名称：同协会内部门之间不重名（应用层校验）；与流程用户组名无关，允许与用户组同名。
     */
    public void setDeptName(final String deptName) {
        this.deptName = deptName;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 软删标记：bit(1)，0 未删 / 1 已删
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySecretariatDept)) return false;
        final XhySecretariatDept other = (XhySecretariatDept) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$deptName = this.getDeptName();
        final Object other$deptName = other.getDeptName();
        if (this$deptName == null ? other$deptName != null : !this$deptName.equals(other$deptName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySecretariatDept;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $deptName = this.getDeptName();
        result = result * PRIME + ($deptName == null ? 43 : $deptName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySecretariatDept(id=" + this.getId() + ", shId=" + this.getShId() + ", deptName=" + this.getDeptName() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
