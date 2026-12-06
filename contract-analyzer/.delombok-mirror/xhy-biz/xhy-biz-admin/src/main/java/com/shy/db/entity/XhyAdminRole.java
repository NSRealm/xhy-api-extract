package com.shy.db.entity;

import com.alibaba.fastjson.JSONArray;
import com.shy.common.mybatis.annotation.JavaType;
import com.shy.common.mybatis.typeHandler.JsonArrayTypeHandler;
import com.shy.common.mybatis.typeHandler.ListTypeHandler;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`xhy_admin_role`")
public class XhyAdminRole implements Serializable {
    /**
     * 管理角色表主键
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 角色名称
     */
    @Column(name = "`role_name`")
    private String roleName;
    /**
     * 角色等级 高管2 普管1 最低是普通管理员
     */
    @Column(name = "`role_level`")
    private Integer roleLevel;
    /**
     * 是否是默认的 0不是默认的 1是默认的
     */
    @Column(name = "`defaulted`")
    private Boolean defaulted;
    /**
     * 新建时间
     */
    @Column(name = "`create_time`")
    private Date createTime;
    /**
     * 修改时间
     */
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 是否删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 按钮权限
     */
    @Column(name = "`button_permission`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(String.class)
    private List<String> buttonPermission;
    private static final long serialVersionUID = 1L;

    public XhyAdminRole() {
    }

    /**
     * 管理角色表主键
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 角色名称
     */
    public String getRoleName() {
        return this.roleName;
    }

    /**
     * 角色等级 高管2 普管1 最低是普通管理员
     */
    public Integer getRoleLevel() {
        return this.roleLevel;
    }

    /**
     * 是否是默认的 0不是默认的 1是默认的
     */
    public Boolean getDefaulted() {
        return this.defaulted;
    }

    /**
     * 新建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 修改时间
     */
    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 是否删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 按钮权限
     */
    public List<String> getButtonPermission() {
        return this.buttonPermission;
    }

    /**
     * 管理角色表主键
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 角色名称
     */
    public void setRoleName(final String roleName) {
        this.roleName = roleName;
    }

    /**
     * 角色等级 高管2 普管1 最低是普通管理员
     */
    public void setRoleLevel(final Integer roleLevel) {
        this.roleLevel = roleLevel;
    }

    /**
     * 是否是默认的 0不是默认的 1是默认的
     */
    public void setDefaulted(final Boolean defaulted) {
        this.defaulted = defaulted;
    }

    /**
     * 新建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 修改时间
     */
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 是否删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 按钮权限
     */
    public void setButtonPermission(final List<String> buttonPermission) {
        this.buttonPermission = buttonPermission;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyAdminRole)) return false;
        final XhyAdminRole other = (XhyAdminRole) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$roleLevel = this.getRoleLevel();
        final Object other$roleLevel = other.getRoleLevel();
        if (this$roleLevel == null ? other$roleLevel != null : !this$roleLevel.equals(other$roleLevel)) return false;
        final Object this$defaulted = this.getDefaulted();
        final Object other$defaulted = other.getDefaulted();
        if (this$defaulted == null ? other$defaulted != null : !this$defaulted.equals(other$defaulted)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$roleName = this.getRoleName();
        final Object other$roleName = other.getRoleName();
        if (this$roleName == null ? other$roleName != null : !this$roleName.equals(other$roleName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$buttonPermission = this.getButtonPermission();
        final Object other$buttonPermission = other.getButtonPermission();
        if (this$buttonPermission == null ? other$buttonPermission != null : !this$buttonPermission.equals(other$buttonPermission)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyAdminRole;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $roleLevel = this.getRoleLevel();
        result = result * PRIME + ($roleLevel == null ? 43 : $roleLevel.hashCode());
        final Object $defaulted = this.getDefaulted();
        result = result * PRIME + ($defaulted == null ? 43 : $defaulted.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $roleName = this.getRoleName();
        result = result * PRIME + ($roleName == null ? 43 : $roleName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $buttonPermission = this.getButtonPermission();
        result = result * PRIME + ($buttonPermission == null ? 43 : $buttonPermission.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyAdminRole(id=" + this.getId() + ", shId=" + this.getShId() + ", roleName=" + this.getRoleName() + ", roleLevel=" + this.getRoleLevel() + ", defaulted=" + this.getDefaulted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", buttonPermission=" + this.getButtonPermission() + ")";
    }
}
