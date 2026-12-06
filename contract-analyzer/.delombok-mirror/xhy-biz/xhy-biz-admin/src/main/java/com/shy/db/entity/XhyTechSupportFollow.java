package com.shy.db.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_tech_support_follow`")
public class XhyTechSupportFollow implements Serializable {
    /**
     * 主键ID
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 技术支持用户ID，关联xhy_user表
     */
    @Column(name = "`user_id`")
    private Long userId;

    /**
     * 技术支持用户姓名
     */
    @Column(name = "`user_name`")
    private String userName;

    /**
     * 协会ID，关联zp_chamber表
     */
    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 创建时间
     */
    @Column(name = "`create_time`")
    private Date createTime;

    /**
     * 更新时间
     */
    @Column(name = "`update_time`")
    private Date updateTime;

    /**
     * 软删除 0否 1是
     */
    @Column(name = "`deleted`")
    private Boolean deleted;

    /**
     * 跟进内容
     */
    @Column(name = "`content`")
    private String content;

    /**
     * 0跟进记录 1企微待办
     */
    @Column(name = "`record_type`")
    private Integer recordType;

    /**
     * 企微待办ID，仅待办有值
     */
    @Column(name = "`todo_id`")
    private String todoId;

    /**
     * 处理人用户ID，逗号分隔
     */
    @Column(name = "`handler_ids`")
    private String handlerIds;

    /**
     * 处理人姓名，逗号分隔
     */
    @Column(name = "`handler_names`")
    private String handlerNames;

    /**
     * 附件 JSON：[{url,name}]
     */
    @Column(name = "`attachments`")
    private String attachments;

    /**
     * 待办状态 0进行中 1已完成
     */
    @Column(name = "`todo_status`")
    private Integer todoStatus;

    private static final long serialVersionUID = 1L;

    /**
     * 获取主键ID
     *
     * @return id - 主键ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置主键ID
     *
     * @param id 主键ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取技术支持用户ID，关联xhy_user表
     *
     * @return user_id - 技术支持用户ID，关联xhy_user表
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置技术支持用户ID，关联xhy_user表
     *
     * @param userId 技术支持用户ID，关联xhy_user表
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取技术支持用户姓名
     *
     * @return user_name - 技术支持用户姓名
     */
    public String getUserName() {
        return userName;
    }

    /**
     * 设置技术支持用户姓名
     *
     * @param userName 技术支持用户姓名
     */
    public void setUserName(String userName) {
        this.userName = userName;
    }

    /**
     * 获取协会ID，关联zp_chamber表
     *
     * @return sh_id - 协会ID，关联zp_chamber表
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * 设置协会ID，关联zp_chamber表
     *
     * @param shId 协会ID，关联zp_chamber表
     */
    public void setShId(Integer shId) {
        this.shId = shId;
    }

    /**
     * 获取创建时间
     *
     * @return create_time - 创建时间
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * 设置创建时间
     *
     * @param createTime 创建时间
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 获取更新时间
     *
     * @return update_time - 更新时间
     */
    public Date getUpdateTime() {
        return updateTime;
    }

    /**
     * 设置更新时间
     *
     * @param updateTime 更新时间
     */
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 获取软删除 0否 1是
     *
     * @return deleted - 软删除 0否 1是
     */
    public Boolean getDeleted() {
        return deleted;
    }

    /**
     * 设置软删除 0否 1是
     *
     * @param deleted 软删除 0否 1是
     */
    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 获取跟进内容
     *
     * @return content - 跟进内容
     */
    public String getContent() {
        return content;
    }

    /**
     * 设置跟进内容
     *
     * @param content 跟进内容
     */
    public void setContent(String content) {
        this.content = content;
    }

    public Integer getRecordType() {
        return recordType;
    }

    public void setRecordType(Integer recordType) {
        this.recordType = recordType;
    }

    public String getTodoId() {
        return todoId;
    }

    public void setTodoId(String todoId) {
        this.todoId = todoId;
    }

    public String getHandlerIds() {
        return handlerIds;
    }

    public void setHandlerIds(String handlerIds) {
        this.handlerIds = handlerIds;
    }

    public String getHandlerNames() {
        return handlerNames;
    }

    public void setHandlerNames(String handlerNames) {
        this.handlerNames = handlerNames;
    }

    public String getAttachments() {
        return attachments;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public Integer getTodoStatus() {
        return todoStatus;
    }

    public void setTodoStatus(Integer todoStatus) {
        this.todoStatus = todoStatus;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", userId=").append(userId);
        sb.append(", userName=").append(userName);
        sb.append(", shId=").append(shId);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", deleted=").append(deleted);
        sb.append(", content=").append(content);
        sb.append(", recordType=").append(recordType);
        sb.append(", todoId=").append(todoId);
        sb.append(", handlerIds=").append(handlerIds);
        sb.append(", handlerNames=").append(handlerNames);
        sb.append(", attachments=").append(attachments);
        sb.append(", todoStatus=").append(todoStatus);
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
        XhyTechSupportFollow other = (XhyTechSupportFollow) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getUserId() == null ? other.getUserId() == null : this.getUserId().equals(other.getUserId()))
            && (this.getUserName() == null ? other.getUserName() == null : this.getUserName().equals(other.getUserName()))
            && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
            && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
            && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()))
            && (this.getContent() == null ? other.getContent() == null : this.getContent().equals(other.getContent()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getUserId() == null) ? 0 : getUserId().hashCode());
        result = prime * result + ((getUserName() == null) ? 0 : getUserName().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        result = prime * result + ((getContent() == null) ? 0 : getContent().hashCode());
        return result;
    }
}