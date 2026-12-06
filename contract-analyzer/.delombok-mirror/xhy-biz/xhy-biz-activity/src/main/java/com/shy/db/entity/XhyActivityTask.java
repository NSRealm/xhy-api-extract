package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 活动关联任务：活动维度发起的任务（目前是表决任务）落这条关联。
 * <p>任务与业务（如表决分组）的关联已由 {@code xhy_task.link_type + link_id} 承载，这里不冗余业务 id；
 * 任务类型靠 link_type 区分（51=议事表决），后续活动其它任务可复用本表。</p>
 */
@Table(name = "`xhy_activity_task`")
public class XhyActivityTask implements Serializable {
    /**
     * 主键（雪花 id，SequenceUtils.getLongSequence 生成）
     */
    @Id
    @Column(name = "`id`")
    private Long id;
    /**
     * 协会 id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 活动 id（xhy_activity.id）
     */
    @Column(name = "`activity_id`")
    private Integer activityId;
    /**
     * 任务 id（xhy_task.id）
     */
    @Column(name = "`task_id`")
    private Long taskId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyActivityTask() {
    }

    /**
     * 主键（雪花 id，SequenceUtils.getLongSequence 生成）
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 协会 id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 活动 id（xhy_activity.id）
     */
    public Integer getActivityId() {
        return this.activityId;
    }

    /**
     * 任务 id（xhy_task.id）
     */
    public Long getTaskId() {
        return this.taskId;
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

    /**
     * 主键（雪花 id，SequenceUtils.getLongSequence 生成）
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 协会 id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 活动 id（xhy_activity.id）
     */
    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 任务 id（xhy_task.id）
     */
    public void setTaskId(final Long taskId) {
        this.taskId = taskId;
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
        if (!(o instanceof XhyActivityTask)) return false;
        final XhyActivityTask other = (XhyActivityTask) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$taskId = this.getTaskId();
        final Object other$taskId = other.getTaskId();
        if (this$taskId == null ? other$taskId != null : !this$taskId.equals(other$taskId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyActivityTask;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $taskId = this.getTaskId();
        result = result * PRIME + ($taskId == null ? 43 : $taskId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyActivityTask(id=" + this.getId() + ", shId=" + this.getShId() + ", activityId=" + this.getActivityId() + ", taskId=" + this.getTaskId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
