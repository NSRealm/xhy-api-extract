package com.shy.db.dto;

import java.io.Serializable;

/**
 * 任务完成状态DTO
 * @author ：ZhaoYuhao
 * @date   ：2025/8/19 11:37
 */
public class TaskStatDto implements Serializable {
    /**
     * 任务id
     */
    private Long taskId;
    /**
     * 完成任务人数
     */
    private Integer finishCount;
    /**
     * 未完成任务人数
     */
    private Integer notFinishCount;

    public TaskStatDto() {
    }

    /**
     * 任务id
     */
    public Long getTaskId() {
        return this.taskId;
    }

    /**
     * 完成任务人数
     */
    public Integer getFinishCount() {
        return this.finishCount;
    }

    /**
     * 未完成任务人数
     */
    public Integer getNotFinishCount() {
        return this.notFinishCount;
    }

    /**
     * 任务id
     */
    public void setTaskId(final Long taskId) {
        this.taskId = taskId;
    }

    /**
     * 完成任务人数
     */
    public void setFinishCount(final Integer finishCount) {
        this.finishCount = finishCount;
    }

    /**
     * 未完成任务人数
     */
    public void setNotFinishCount(final Integer notFinishCount) {
        this.notFinishCount = notFinishCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TaskStatDto)) return false;
        final TaskStatDto other = (TaskStatDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$taskId = this.getTaskId();
        final Object other$taskId = other.getTaskId();
        if (this$taskId == null ? other$taskId != null : !this$taskId.equals(other$taskId)) return false;
        final Object this$finishCount = this.getFinishCount();
        final Object other$finishCount = other.getFinishCount();
        if (this$finishCount == null ? other$finishCount != null : !this$finishCount.equals(other$finishCount)) return false;
        final Object this$notFinishCount = this.getNotFinishCount();
        final Object other$notFinishCount = other.getNotFinishCount();
        if (this$notFinishCount == null ? other$notFinishCount != null : !this$notFinishCount.equals(other$notFinishCount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TaskStatDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $taskId = this.getTaskId();
        result = result * PRIME + ($taskId == null ? 43 : $taskId.hashCode());
        final Object $finishCount = this.getFinishCount();
        result = result * PRIME + ($finishCount == null ? 43 : $finishCount.hashCode());
        final Object $notFinishCount = this.getNotFinishCount();
        result = result * PRIME + ($notFinishCount == null ? 43 : $notFinishCount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TaskStatDto(taskId=" + this.getTaskId() + ", finishCount=" + this.getFinishCount() + ", notFinishCount=" + this.getNotFinishCount() + ")";
    }
}
