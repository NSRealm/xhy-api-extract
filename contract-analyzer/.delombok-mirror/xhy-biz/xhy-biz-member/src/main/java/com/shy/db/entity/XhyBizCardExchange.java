package com.shy.db.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_biz_card_exchange`")
public class XhyBizCardExchange implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 申请人userId
     */
    @Column(name = "`user_id`")
    private Long userId;

    /**
     * 申请查看的名片的userId
     */
    @Column(name = "`target_id`")
    private Long targetId;

    /**
     * 消息通知id
     */
    @Column(name = "`message_id`")
    private Long messageId;

    /**
     * 通过后回复的消息id
     */
    @Column(name = "`reply_message_id`")
    private Long replyMessageId;

    /**
     * 申请记录审核状态 -1 忽略 0 待审核 1 通过
     */
    @Column(name = "`audit_status`")
    private Integer auditStatus;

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
     * 获取申请人userId
     *
     * @return user_id - 申请人userId
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置申请人userId
     *
     * @param userId 申请人userId
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取申请查看的名片的userId
     *
     * @return target_id - 申请查看的名片的userId
     */
    public Long getTargetId() {
        return targetId;
    }

    /**
     * 设置申请查看的名片的userId
     *
     * @param targetId 申请查看的名片的userId
     */
    public void setTargetId(Long targetId) {
        this.targetId = targetId;
    }

    /**
     * 获取消息通知id
     *
     * @return message_id - 消息通知id
     */
    public Long getMessageId() {
        return messageId;
    }

    /**
     * 设置消息通知id
     *
     * @param messageId 消息通知id
     */
    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }

    /**
     * 获取通过后回复的消息id
     *
     * @return reply_message_id - 通过后回复的消息id
     */
    public Long getReplyMessageId() {
        return replyMessageId;
    }

    /**
     * 设置通过后回复的消息id
     *
     * @param replyMessageId 通过后回复的消息id
     */
    public void setReplyMessageId(Long replyMessageId) {
        this.replyMessageId = replyMessageId;
    }

    /**
     * 获取申请记录审核状态 -1 忽略 0 待审核 1 通过
     *
     * @return audit_status - 申请记录审核状态 -1 忽略 0 待审核 1 通过
     */
    public Integer getAuditStatus() {
        return auditStatus;
    }

    /**
     * 设置申请记录审核状态 -1 忽略 0 待审核 1 通过
     *
     * @param auditStatus 申请记录审核状态 -1 忽略 0 待审核 1 通过
     */
    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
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
        sb.append(", userId=").append(userId);
        sb.append(", targetId=").append(targetId);
        sb.append(", messageId=").append(messageId);
        sb.append(", replyMessageId=").append(replyMessageId);
        sb.append(", auditStatus=").append(auditStatus);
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
        XhyBizCardExchange other = (XhyBizCardExchange) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
            && (this.getUserId() == null ? other.getUserId() == null : this.getUserId().equals(other.getUserId()))
            && (this.getTargetId() == null ? other.getTargetId() == null : this.getTargetId().equals(other.getTargetId()))
            && (this.getMessageId() == null ? other.getMessageId() == null : this.getMessageId().equals(other.getMessageId()))
            && (this.getReplyMessageId() == null ? other.getReplyMessageId() == null : this.getReplyMessageId().equals(other.getReplyMessageId()))
            && (this.getAuditStatus() == null ? other.getAuditStatus() == null : this.getAuditStatus().equals(other.getAuditStatus()))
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
        result = prime * result + ((getUserId() == null) ? 0 : getUserId().hashCode());
        result = prime * result + ((getTargetId() == null) ? 0 : getTargetId().hashCode());
        result = prime * result + ((getMessageId() == null) ? 0 : getMessageId().hashCode());
        result = prime * result + ((getReplyMessageId() == null) ? 0 : getReplyMessageId().hashCode());
        result = prime * result + ((getAuditStatus() == null) ? 0 : getAuditStatus().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}