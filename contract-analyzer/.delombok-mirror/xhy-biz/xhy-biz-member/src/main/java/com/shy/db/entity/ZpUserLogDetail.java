package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_user_log_detail`")
public class ZpUserLogDetail implements Serializable {
    /**
     * 主键id
     */
    @Id
    @Column(name = "`id`")
    private Long id;

    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 修改日志表的主键id
     */
    @Column(name = "`log_id`")
    private Long logId;

    /**
     * 被修改的字段
     */
    @Column(name = "`field_name`")
    private String fieldName;

    /**
     * 修改之前的值
     */
    @Column(name = "`old_value`")
    private String oldValue;

    /**
     * 修改之后的值
     */
    @Column(name = "`new_value`")
    private String newValue;

    /**
     * 1-不显示
     */
    @Column(name = "`deleted`")
    private Integer deleted;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "`create_time`")
    private Date createTime;

    /**
     * 修改人
     */
    @Column(name = "`create_user`")
    private String createUser;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`update_user`")
    private String updateUser;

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
     * 获取商会id
     *
     * @return sh_id - 商会id
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * 设置商会id
     *
     * @param shId 商会id
     */
    public void setShId(Integer shId) {
        this.shId = shId;
    }

    /**
     * 获取修改日志表的主键id
     *
     * @return log_id - 修改日志表的主键id
     */
    public Long getLogId() {
        return logId;
    }

    /**
     * 设置修改日志表的主键id
     *
     * @param logId 修改日志表的主键id
     */
    public void setLogId(Long logId) {
        this.logId = logId;
    }

    /**
     * 获取被修改的字段
     *
     * @return field_name - 被修改的字段
     */
    public String getFieldName() {
        return fieldName;
    }

    /**
     * 设置被修改的字段
     *
     * @param fieldName 被修改的字段
     */
    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    /**
     * 获取修改之前的值
     *
     * @return old_value - 修改之前的值
     */
    public String getOldValue() {
        return oldValue;
    }

    /**
     * 设置修改之前的值
     *
     * @param oldValue 修改之前的值
     */
    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    /**
     * 获取修改之后的值
     *
     * @return new_value - 修改之后的值
     */
    public String getNewValue() {
        return newValue;
    }

    /**
     * 设置修改之后的值
     *
     * @param newValue 修改之后的值
     */
    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    /**
     * 获取1-不显示
     *
     * @return deleted - 1-不显示
     */
    public Integer getDeleted() {
        return deleted;
    }

    /**
     * 设置1-不显示
     *
     * @param deleted 1-不显示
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
     * 获取修改人
     *
     * @return create_user - 修改人
     */
    public String getCreateUser() {
        return createUser;
    }

    /**
     * 设置修改人
     *
     * @param createUser 修改人
     */
    public void setCreateUser(String createUser) {
        this.createUser = createUser;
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
     * @return update_user
     */
    public String getUpdateUser() {
        return updateUser;
    }

    /**
     * @param updateUser
     */
    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", logId=").append(logId);
        sb.append(", fieldName=").append(fieldName);
        sb.append(", oldValue=").append(oldValue);
        sb.append(", newValue=").append(newValue);
        sb.append(", deleted=").append(deleted);
        sb.append(", createTime=").append(createTime);
        sb.append(", createUser=").append(createUser);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", updateUser=").append(updateUser);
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
        ZpUserLogDetail other = (ZpUserLogDetail) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getLogId() == null ? other.getLogId() == null : this.getLogId().equals(other.getLogId()))
                && (this.getFieldName() == null ? other.getFieldName() == null : this.getFieldName().equals(other.getFieldName()))
                && (this.getOldValue() == null ? other.getOldValue() == null : this.getOldValue().equals(other.getOldValue()))
                && (this.getNewValue() == null ? other.getNewValue() == null : this.getNewValue().equals(other.getNewValue()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getCreateUser() == null ? other.getCreateUser() == null : this.getCreateUser().equals(other.getCreateUser()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getUpdateUser() == null ? other.getUpdateUser() == null : this.getUpdateUser().equals(other.getUpdateUser()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getLogId() == null) ? 0 : getLogId().hashCode());
        result = prime * result + ((getFieldName() == null) ? 0 : getFieldName().hashCode());
        result = prime * result + ((getOldValue() == null) ? 0 : getOldValue().hashCode());
        result = prime * result + ((getNewValue() == null) ? 0 : getNewValue().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getCreateUser() == null) ? 0 : getCreateUser().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getUpdateUser() == null) ? 0 : getUpdateUser().hashCode());
        return result;
    }
}