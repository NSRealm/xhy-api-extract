package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_role`")
public class ZpRole implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 商会id，通用角色id为0
     */
    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 角色
     */
    @Column(name = "`role_name`")
    private String roleName;

    @Column(name = "`role_code`")
    private Integer roleCode;

    /**
     * 排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;

    /**
     * 是否是商会自己扩展的
     */
    @Column(name = "`is_extend`")
    private Boolean isExtend;

    /**
     * 会员模式 1固定期限 2动态会费 3 自然年模式
     */
    @Column(name = "`member_model`")
    private Integer memberModel;

    /**
     * 角色是否有手机号
     */
    @Column(name = "`has_phone`")
    private Boolean hasPhone;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`deleted`")
    private Boolean deleted;

    private static final long serialVersionUID = 1L;

    public Integer getMemberModel() {
        return memberModel;
    }

    public void setMemberModel(Integer memberModel) {
        this.memberModel = memberModel;
    }

    public Boolean getHasPhone() {
        return hasPhone;
    }

    public void setHasPhone(Boolean hasPhone) {
        this.hasPhone = hasPhone;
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
    public Integer getId() {
        return id;
    }

    /**
     * @param id
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * 获取商会id，通用角色id为0
     *
     * @return sh_id - 商会id，通用角色id为0
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * 设置商会id，通用角色id为0
     *
     * @param shId 商会id，通用角色id为0
     */
    public void setShId(Integer shId) {
        this.shId = shId;
    }

    /**
     * 获取角色
     *
     * @return role_name - 角色
     */
    public String getRoleName() {
        return roleName;
    }

    /**
     * 设置角色
     *
     * @param roleName 角色
     */
    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    /**
     * 获取排序号
     *
     * @return sort_order - 排序号
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * 设置排序号
     *
     * @param sortOrder 排序号
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 获取是否是商会自己扩展的
     *
     * @return is_extend - 是否是商会自己扩展的
     */
    public Boolean getIsExtend() {
        return isExtend;
    }

    /**
     * 设置是否是商会自己扩展的
     *
     * @param isExtend 是否是商会自己扩展的
     */
    public void setIsExtend(Boolean isExtend) {
        this.isExtend = isExtend;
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
        sb.append(", roleName=").append(roleName);
        sb.append(", sortOrder=").append(sortOrder);
        sb.append(", isExtend=").append(isExtend);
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
        ZpRole other = (ZpRole) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getRoleName() == null ? other.getRoleName() == null : this.getRoleName().equals(other.getRoleName()))
                && (this.getSortOrder() == null ? other.getSortOrder() == null : this.getSortOrder().equals(other.getSortOrder()))
                && (this.getIsExtend() == null ? other.getIsExtend() == null : this.getIsExtend().equals(other.getIsExtend()))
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
        result = prime * result + ((getRoleName() == null) ? 0 : getRoleName().hashCode());
        result = prime * result + ((getSortOrder() == null) ? 0 : getSortOrder().hashCode());
        result = prime * result + ((getIsExtend() == null) ? 0 : getIsExtend().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}
