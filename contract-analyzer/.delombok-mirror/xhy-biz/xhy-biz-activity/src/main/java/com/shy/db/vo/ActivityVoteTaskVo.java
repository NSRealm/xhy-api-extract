package com.shy.db.vo;

import java.util.Date;

/**
 * 活动表决页列表行（任务列表的子集：只展示与活动表决相关的任务字段，状态由前端按时间算）。
 */
public class ActivityVoteTaskVo {
    /**
     * 任务 id（详情跳转用）
     */
    private Long taskId;
    /**
     * 表决分组 id（任务 link_id，点进去的表决页用）
     */
    private Long groupId;
    /**
     * 任务名称
     */
    private String title;
    /**
     * 任务/表决开始时间
     */
    private Date startTime;
    /**
     * 任务/表决结束时间
     */
    private Date endTime;

    public ActivityVoteTaskVo() {
    }

    /**
     * 任务 id（详情跳转用）
     */
    public Long getTaskId() {
        return this.taskId;
    }

    /**
     * 表决分组 id（任务 link_id，点进去的表决页用）
     */
    public Long getGroupId() {
        return this.groupId;
    }

    /**
     * 任务名称
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 任务/表决开始时间
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 任务/表决结束时间
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 任务 id（详情跳转用）
     */
    public void setTaskId(final Long taskId) {
        this.taskId = taskId;
    }

    /**
     * 表决分组 id（任务 link_id，点进去的表决页用）
     */
    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    /**
     * 任务名称
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 任务/表决开始时间
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 任务/表决结束时间
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityVoteTaskVo)) return false;
        final ActivityVoteTaskVo other = (ActivityVoteTaskVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$taskId = this.getTaskId();
        final Object other$taskId = other.getTaskId();
        if (this$taskId == null ? other$taskId != null : !this$taskId.equals(other$taskId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityVoteTaskVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $taskId = this.getTaskId();
        result = result * PRIME + ($taskId == null ? 43 : $taskId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityVoteTaskVo(taskId=" + this.getTaskId() + ", groupId=" + this.getGroupId() + ", title=" + this.getTitle() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ")";
    }
}
