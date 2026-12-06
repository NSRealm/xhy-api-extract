package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_member_user_relation`")
public class ZpMemberUserRelation implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 关系id
     */
    @Column(name = "`relation_id`")
    private Integer relationId;

    /**
     * 关系A的userId
     */
    @Column(name = "`r1`")
    private Long r1;

    /**
     * 关系B的userId
     */
    @Column(name = "`r2`")
    private Long r2;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`deleted`")
    private Boolean deleted;

    @Transient
    private String relationName;
    @Transient
    private String r1Name;
    @Transient
    private String r2Name;
    @Transient
    private String r1Job;
    @Transient
    private String r2Job;
    @Transient
    private String r1User;
    @Transient
    private String r2User;
    @Transient
    private String ownerAvatar;
    @Transient
    private String gender;

    private static final long serialVersionUID = 1L;

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getOwnerAvatar() {
        return ownerAvatar;
    }

    public void setOwnerAvatar(String ownerAvatar) {
        this.ownerAvatar = ownerAvatar;
    }

    public String getR1User() {
        return r1User;
    }

    public void setR1User(String r1User) {
        this.r1User = r1User;
    }

    public String getR2User() {
        return r2User;
    }

    public void setR2User(String r2User) {
        this.r2User = r2User;
    }

    public String getRelationName() {
        return relationName;
    }

    public void setRelationName(String relationName) {
        this.relationName = relationName;
    }

    public String getR1Name() {
        return r1Name;
    }

    public void setR1Name(String r1Name) {
        this.r1Name = r1Name;
    }

    public String getR2Name() {
        return r2Name;
    }

    public void setR2Name(String r2Name) {
        this.r2Name = r2Name;
    }

    public String getR1Job() {
        return r1Job;
    }

    public void setR1Job(String r1Job) {
        this.r1Job = r1Job;
    }

    public String getR2Job() {
        return r2Job;
    }

    public void setR2Job(String r2Job) {
        this.r2Job = r2Job;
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
     * 获取关系id
     *
     * @return relation_id - 关系id
     */
    public Integer getRelationId() {
        return relationId;
    }

    /**
     * 设置关系id
     *
     * @param relationId 关系id
     */
    public void setRelationId(Integer relationId) {
        this.relationId = relationId;
    }

    /**
     * 获取关系A的userId
     *
     * @return r1 - 关系A的userId
     */
    public Long getR1() {
        return r1;
    }

    /**
     * 设置关系A的userId
     *
     * @param r1 关系A的userId
     */
    public void setR1(Long r1) {
        this.r1 = r1;
    }

    /**
     * 获取关系B的userId
     *
     * @return r2 - 关系B的userId
     */
    public Long getR2() {
        return r2;
    }

    /**
     * 设置关系B的userId
     *
     * @param r2 关系B的userId
     */
    public void setR2(Long r2) {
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
        sb.append(", relationId=").append(relationId);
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
        ZpMemberUserRelation other = (ZpMemberUserRelation) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getRelationId() == null ? other.getRelationId() == null : this.getRelationId().equals(other.getRelationId()))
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
        result = prime * result + ((getRelationId() == null) ? 0 : getRelationId().hashCode());
        result = prime * result + ((getR1() == null) ? 0 : getR1().hashCode());
        result = prime * result + ((getR2() == null) ? 0 : getR2().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}
