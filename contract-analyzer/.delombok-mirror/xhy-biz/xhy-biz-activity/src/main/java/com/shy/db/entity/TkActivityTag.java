package com.shy.db.entity;

import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_activity_tag`")
public class TkActivityTag implements Serializable {
    /**
     * 主键id
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "SELECT LAST_INSERT_ID()")
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    /**
     * 协会id,0-默认的标签，不能删除；管理端写入时由登录租户覆盖
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 活动标签名字
     */
    @Column(name = "`tag_name`")
    @NotBlank(message = "tagName can\'t be null!")
    private String tagName;
    /**
     * 职务ID
     */
    @Column(name = "`job_id`")
    private Integer jobId;
    /**
     * 排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    /**
     * 标签类型  1活动类型标签 2活动身份标签
     */
    @Column(name = "`type`")
    @NotNull(groups = Valid.Create.class, message = "type can\'t be null!")
    private Integer type;
    /**
     * 1-删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 标签关联的活动数量
     */
    @Transient
    private Integer activityNum;
    private static final long serialVersionUID = 1L;

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", tagName=").append(tagName);
        sb.append(", deleted=").append(deleted);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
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
        TkActivityTag other = (TkActivityTag) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId())) && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId())) && (this.getTagName() == null ? other.getTagName() == null : this.getTagName().equals(other.getTagName())) && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted())) && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime())) && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getTagName() == null) ? 0 : getTagName().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        return result;
    }

    public TkActivityTag() {
    }

    /**
     * 主键id
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 协会id,0-默认的标签，不能删除；管理端写入时由登录租户覆盖
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 活动标签名字
     */
    public String getTagName() {
        return this.tagName;
    }

    /**
     * 职务ID
     */
    public Integer getJobId() {
        return this.jobId;
    }

    /**
     * 排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 标签类型  1活动类型标签 2活动身份标签
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 1-删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 标签关联的活动数量
     */
    public Integer getActivityNum() {
        return this.activityNum;
    }

    /**
     * 主键id
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 协会id,0-默认的标签，不能删除；管理端写入时由登录租户覆盖
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 活动标签名字
     */
    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    /**
     * 职务ID
     */
    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    /**
     * 排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 标签类型  1活动类型标签 2活动身份标签
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 1-删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 标签关联的活动数量
     */
    public void setActivityNum(final Integer activityNum) {
        this.activityNum = activityNum;
    }
}
