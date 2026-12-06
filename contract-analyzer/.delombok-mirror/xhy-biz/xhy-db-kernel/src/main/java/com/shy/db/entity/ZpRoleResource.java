package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_role_resource`")
public class ZpRoleResource implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "SELECT LAST_INSERT_ID()")
    private Long id;

    @Column(name = "`sh_id`")
    private Integer shId;

    @Column(name = "`role_id`")
    private Integer roleId;

    @Column(name = "`role_code`")
    private Integer roleCode;

    /**
     * 资源id
     */
    @Column(name = "`resource_id`")
    private Integer resourceId;

    /**
     * 可读
     */
    @Column(name = "`can_read`")
    private Boolean canRead;

    /**
     * 可写
     */
    @Column(name = "`can_write`")
    private Boolean canWrite;

    /**
     * 可联系
     */
    @Column(name = "`can_contact`")
    private Boolean canContact;

    /**
     * 读权限的区间
     */
    @Column(name = "`read_range`")
    private String readRange;

    /**
     * 可进入的区间
     */
    @Column(name = "`accessible`")
    private Boolean access;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`deleted`")
    private Boolean deleted;


    private static final long serialVersionUID = 1L;

    public Boolean getAccess() {
        return access;
    }

    public void setAccess(Boolean access) {
        this.access = access;
    }

    public Integer getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(Integer roleCode) {
        this.roleCode = roleCode;
    }

    /**
     * @return id
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return sh_id
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * @param shId
     */
    public void setShId(Integer shId) {
        this.shId = shId;
    }

    /**
     * @return role_id
     */
    public Integer getRoleId() {
        return roleId;
    }

    /**
     * @param roleId
     */
    public void setRoleId(Integer roleId) {
        this.roleId = roleId;
    }

    /**
     * 获取资源id
     *
     * @return resource_id - 资源id
     */
    public Integer getResourceId() {
        return resourceId;
    }

    /**
     * 设置资源id
     *
     * @param resourceId 资源id
     */
    public void setResourceId(Integer resourceId) {
        this.resourceId = resourceId;
    }

    /**
     * 获取可读
     *
     * @return can_read - 可读
     */
    public Boolean getCanRead() {
        return canRead;
    }

    /**
     * 设置可读
     *
     * @param canRead 可读
     */
    public void setCanRead(Boolean canRead) {
        this.canRead = canRead;
    }

    /**
     * 获取可写
     *
     * @return can_write - 可写
     */
    public Boolean getCanWrite() {
        return canWrite;
    }

    /**
     * 设置可写
     *
     * @param canWrite 可写
     */
    public void setCanWrite(Boolean canWrite) {
        this.canWrite = canWrite;
    }

    /**
     * 获取可联系
     *
     * @return can_contact - 可联系
     */
    public Boolean getCanContact() {
        return canContact;
    }

    /**
     * 设置可联系
     *
     * @param canContact 可联系
     */
    public void setCanContact(Boolean canContact) {
        this.canContact = canContact;
    }

    /**
     * 获取读权限的区间
     *
     * @return read_range - 读权限的区间
     */
    public String getReadRange() {
        return readRange;
    }

    /**
     * 设置读权限的区间
     *
     * @param readRange 读权限的区间
     */
    public void setReadRange(String readRange) {
        this.readRange = readRange;
    }

    /**
     * @return create_time
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * @param createTime
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * @return update_time
     */
    public Date getUpdateTime() {
        return updateTime;
    }

    /**
     * @param updateTime
     */
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * @return deleted
     */
    public Boolean getDeleted() {
        return deleted;
    }

    /**
     * @param deleted
     */
    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", roleId=").append(roleId);
        sb.append(", resourceId=").append(resourceId);
        sb.append(", canRead=").append(canRead);
        sb.append(", canWrite=").append(canWrite);
        sb.append(", canContact=").append(canContact);
        sb.append(", readRange=").append(readRange);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", deleted=").append(deleted);
        sb.append(", serialVersionUID=").append(serialVersionUID);
        sb.append("]");
        return sb.toString();
    }

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        ZpRoleResource other = (ZpRoleResource) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getRoleId() == null ? other.getRoleId() == null : this.getRoleId().equals(other.getRoleId()))
                && (this.getResourceId() == null ? other.getResourceId() == null : this.getResourceId().equals(other.getResourceId()))
                && (this.getCanRead() == null ? other.getCanRead() == null : this.getCanRead().equals(other.getCanRead()))
                && (this.getCanWrite() == null ? other.getCanWrite() == null : this.getCanWrite().equals(other.getCanWrite()))
                && (this.getCanContact() == null ? other.getCanContact() == null : this.getCanContact().equals(other.getCanContact()))
                && (this.getReadRange() == null ? other.getReadRange() == null : this.getReadRange().equals(other.getReadRange()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getRoleId() == null) ? 0 : getRoleId().hashCode());
        result = prime * result + ((getResourceId() == null) ? 0 : getResourceId().hashCode());
        result = prime * result + ((getCanRead() == null) ? 0 : getCanRead().hashCode());
        result = prime * result + ((getCanWrite() == null) ? 0 : getCanWrite().hashCode());
        result = prime * result + ((getCanContact() == null) ? 0 : getCanContact().hashCode());
        result = prime * result + ((getReadRange() == null) ? 0 : getReadRange().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }


}
