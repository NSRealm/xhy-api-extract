package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_user_archives`")
public class TkUserArchives implements Serializable {
    /**
     * 主键id
     */
    @Id
    @Column(name = "`id`")
    private Long id;

    /**
     * 商会id,0-默认的标签，不能删除
     */
    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 用户uid
     */
    @Column(name = "`member_id`")
    private Long memberId;

    /**
     * 内容描述
     */
    @Column(name = "`content`")
    private String content;

    /**
     * 发生的时间
     */
    @Column(name = "`event_time`")
    private Date eventTime;

    /**
     * 1-删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    private static final long serialVersionUID = 1L;

    /**
     * 获取主键id
     *
     * @return id - 主键id
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置主键id
     *
     * @param id 主键id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取商会id,0-默认的标签，不能删除
     *
     * @return sh_id - 商会id,0-默认的标签，不能删除
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * 设置商会id,0-默认的标签，不能删除
     *
     * @param shId 商会id,0-默认的标签，不能删除
     */
    public void setShId(Integer shId) {
        this.shId = shId;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 获取内容描述
     *
     * @return content - 内容描述
     */
    public String getContent() {
        return content;
    }

    /**
     * 设置内容描述
     *
     * @param content 内容描述
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * 获取发生的时间
     *
     * @return event_time - 发生的时间
     */
    public Date getEventTime() {
        return eventTime;
    }

    /**
     * 设置发生的时间
     *
     * @param eventTime 发生的时间
     */
    public void setEventTime(Date eventTime) {
        this.eventTime = eventTime;
    }

    /**
     * 获取1-删除
     *
     * @return deleted - 1-删除
     */
    public Integer getDeleted() {
        return deleted;
    }

    /**
     * 设置1-删除
     *
     * @param deleted 1-删除
     */
    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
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

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", memberId=").append(memberId);
        sb.append(", content=").append(content);
        sb.append(", eventTime=").append(eventTime);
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
        TkUserArchives other = (TkUserArchives) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getMemberId() == null ? other.getMemberId() == null : this.getMemberId().equals(other.getMemberId()))
                && (this.getContent() == null ? other.getContent() == null : this.getContent().equals(other.getContent()))
                && (this.getEventTime() == null ? other.getEventTime() == null : this.getEventTime().equals(other.getEventTime()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getMemberId() == null) ? 0 : getMemberId().hashCode());
        result = prime * result + ((getContent() == null) ? 0 : getContent().hashCode());
        result = prime * result + ((getEventTime() == null) ? 0 : getEventTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        return result;
    }
}
