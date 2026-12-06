package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_relation`")
public class ZpRelation implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can't be null!")
    private Integer id;

    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 关系名
     */
    @Column(name = "`relation_name`")
    @NotBlank(message = "relationName can't be null!")
    private String relationName;

    /**
     * 关系A
     */
    @Column(name = "`r1`")
    private String r1;

    /**
     * 关系B
     */
    @Column(name = "`r2`")
    private String r2;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`deleted`")
    private Boolean deleted;

    private static final long serialVersionUID = 1L;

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
     * 获取关系名
     *
     * @return relation_name - 关系名
     */
    public String getRelationName() {
        return relationName;
    }

    /**
     * 设置关系名
     *
     * @param relationName 关系名
     */
    public void setRelationName(String relationName) {
        this.relationName = relationName;
    }

    /**
     * 获取关系A
     *
     * @return r1 - 关系A
     */
    public String getR1() {
        return r1;
    }

    /**
     * 设置关系A
     *
     * @param r1 关系A
     */
    public void setR1(String r1) {
        this.r1 = r1;
    }

    /**
     * 获取关系B
     *
     * @return r2 - 关系B
     */
    public String getR2() {
        return r2;
    }

    /**
     * 设置关系B
     *
     * @param r2 关系B
     */
    public void setR2(String r2) {
        this.r2 = r2;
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
        sb.append(", relationName=").append(relationName);
        sb.append(", r1=").append(r1);
        sb.append(", r2=").append(r2);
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
        ZpRelation other = (ZpRelation) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getRelationName() == null ? other.getRelationName() == null : this.getRelationName().equals(other.getRelationName()))
                && (this.getR1() == null ? other.getR1() == null : this.getR1().equals(other.getR1()))
                && (this.getR2() == null ? other.getR2() == null : this.getR2().equals(other.getR2()))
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
        result = prime * result + ((getRelationName() == null) ? 0 : getRelationName().hashCode());
        result = prime * result + ((getR1() == null) ? 0 : getR1().hashCode());
        result = prime * result + ((getR2() == null) ? 0 : getR2().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}