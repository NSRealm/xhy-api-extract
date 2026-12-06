package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_task_executor`")
public class XhyTaskExecutor implements Serializable {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 任务id
     */
    @Column(name = "`task_id`")
    private Long taskId;
    /**
     * 接收任务的主体id(userId/memberId/offerId)
     */
    @Column(name = "`subject_id`")
    private Long subjectId;
    /**
     * 主体类型 1会员 2任职 3用户
     */
    @Column(name = "`subject_type`")
    private Integer subjectType;
    /**
     * 任务完成人userId
     */
    @Column(name = "`execute_user`")
    private Long executeUser;
    /**
     * 关联的处理结果id
     */
    @Column(name = "`result_id`")
    private Long resultId;
    /**
     * 任务执行状态 -1 已失效 0 未完成  1 已完成
     */
    @Column(name = "`execute_status`")
    private Integer executeStatus;
    /**
     * 任务完成时间
     */
    @Column(name = "`finish_time`")
    private Date finishTime;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyTaskExecutor() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 任务id
     */
    public Long getTaskId() {
        return this.taskId;
    }

    /**
     * 接收任务的主体id(userId/memberId/offerId)
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 主体类型 1会员 2任职 3用户
     */
    public Integer getSubjectType() {
        return this.subjectType;
    }

    /**
     * 任务完成人userId
     */
    public Long getExecuteUser() {
        return this.executeUser;
    }

    /**
     * 关联的处理结果id
     */
    public Long getResultId() {
        return this.resultId;
    }

    /**
     * 任务执行状态 -1 已失效 0 未完成  1 已完成
     */
    public Integer getExecuteStatus() {
        return this.executeStatus;
    }

    /**
     * 任务完成时间
     */
    public Date getFinishTime() {
        return this.finishTime;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 任务id
     */
    public void setTaskId(final Long taskId) {
        this.taskId = taskId;
    }

    /**
     * 接收任务的主体id(userId/memberId/offerId)
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 主体类型 1会员 2任职 3用户
     */
    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    /**
     * 任务完成人userId
     */
    public void setExecuteUser(final Long executeUser) {
        this.executeUser = executeUser;
    }

    /**
     * 关联的处理结果id
     */
    public void setResultId(final Long resultId) {
        this.resultId = resultId;
    }

    /**
     * 任务执行状态 -1 已失效 0 未完成  1 已完成
     */
    public void setExecuteStatus(final Integer executeStatus) {
        this.executeStatus = executeStatus;
    }

    /**
     * 任务完成时间
     */
    public void setFinishTime(final Date finishTime) {
        this.finishTime = finishTime;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyTaskExecutor)) return false;
        final XhyTaskExecutor other = (XhyTaskExecutor) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$taskId = this.getTaskId();
        final Object other$taskId = other.getTaskId();
        if (this$taskId == null ? other$taskId != null : !this$taskId.equals(other$taskId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$executeUser = this.getExecuteUser();
        final Object other$executeUser = other.getExecuteUser();
        if (this$executeUser == null ? other$executeUser != null : !this$executeUser.equals(other$executeUser)) return false;
        final Object this$resultId = this.getResultId();
        final Object other$resultId = other.getResultId();
        if (this$resultId == null ? other$resultId != null : !this$resultId.equals(other$resultId)) return false;
        final Object this$executeStatus = this.getExecuteStatus();
        final Object other$executeStatus = other.getExecuteStatus();
        if (this$executeStatus == null ? other$executeStatus != null : !this$executeStatus.equals(other$executeStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$finishTime = this.getFinishTime();
        final Object other$finishTime = other.getFinishTime();
        if (this$finishTime == null ? other$finishTime != null : !this$finishTime.equals(other$finishTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyTaskExecutor;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $taskId = this.getTaskId();
        result = result * PRIME + ($taskId == null ? 43 : $taskId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $executeUser = this.getExecuteUser();
        result = result * PRIME + ($executeUser == null ? 43 : $executeUser.hashCode());
        final Object $resultId = this.getResultId();
        result = result * PRIME + ($resultId == null ? 43 : $resultId.hashCode());
        final Object $executeStatus = this.getExecuteStatus();
        result = result * PRIME + ($executeStatus == null ? 43 : $executeStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $finishTime = this.getFinishTime();
        result = result * PRIME + ($finishTime == null ? 43 : $finishTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyTaskExecutor(id=" + this.getId() + ", shId=" + this.getShId() + ", taskId=" + this.getTaskId() + ", subjectId=" + this.getSubjectId() + ", subjectType=" + this.getSubjectType() + ", executeUser=" + this.getExecuteUser() + ", resultId=" + this.getResultId() + ", executeStatus=" + this.getExecuteStatus() + ", finishTime=" + this.getFinishTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
