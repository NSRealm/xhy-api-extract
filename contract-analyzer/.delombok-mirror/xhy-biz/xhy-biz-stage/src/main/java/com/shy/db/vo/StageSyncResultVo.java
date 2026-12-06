package com.shy.db.vo;

import java.io.Serializable;

/**
 * 通用阶段任务-「同步未走到阶段」执行结果 VO（POST /admin/stage/instance/sync 出参）：
 * 本次实际落地的变更条数；无差异时全部为 0（幂等：第二次调用必然全 0）。
 */
public class StageSyncResultVo implements Serializable {
    /**
     * 新增的阶段数（配置有、快照未来阶段里没有）
     */
    private Integer addedStages = 0;
    /**
     * 移除的阶段数（配置已删、未来快照里还有）
     */
    private Integer removedStages = 0;
    /**
     * 更新的阶段数（改名/排序）
     */
    private Integer updatedStages = 0;
    /**
     * 新增的任务数
     */
    private Integer addedTasks = 0;
    /**
     * 移除的任务数
     */
    private Integer removedTasks = 0;
    /**
     * 更新的任务数（改名/必填/份数/表单/排序）
     */
    private Integer updatedTasks = 0;
    /**
     * 跳过条数 = 预览出参 {@code skipped} 数组的长度（**按条计**：跳过的阶段 1 条 + 该阶段下被跳过的任务各 1 条）。
     * 这些对象因已有提交记录而整段不参与同步、不算变更，故可能六个变更计数全为 0 而此值 &gt; 0。
     */
    private Integer skippedCount = 0;
    private static final long serialVersionUID = 1L;

    public StageSyncResultVo() {
    }

    /**
     * 新增的阶段数（配置有、快照未来阶段里没有）
     */
    public Integer getAddedStages() {
        return this.addedStages;
    }

    /**
     * 移除的阶段数（配置已删、未来快照里还有）
     */
    public Integer getRemovedStages() {
        return this.removedStages;
    }

    /**
     * 更新的阶段数（改名/排序）
     */
    public Integer getUpdatedStages() {
        return this.updatedStages;
    }

    /**
     * 新增的任务数
     */
    public Integer getAddedTasks() {
        return this.addedTasks;
    }

    /**
     * 移除的任务数
     */
    public Integer getRemovedTasks() {
        return this.removedTasks;
    }

    /**
     * 更新的任务数（改名/必填/份数/表单/排序）
     */
    public Integer getUpdatedTasks() {
        return this.updatedTasks;
    }

    /**
     * 跳过条数 = 预览出参 {@code skipped} 数组的长度（**按条计**：跳过的阶段 1 条 + 该阶段下被跳过的任务各 1 条）。
     * 这些对象因已有提交记录而整段不参与同步、不算变更，故可能六个变更计数全为 0 而此值 &gt; 0。
     */
    public Integer getSkippedCount() {
        return this.skippedCount;
    }

    /**
     * 新增的阶段数（配置有、快照未来阶段里没有）
     */
    public void setAddedStages(final Integer addedStages) {
        this.addedStages = addedStages;
    }

    /**
     * 移除的阶段数（配置已删、未来快照里还有）
     */
    public void setRemovedStages(final Integer removedStages) {
        this.removedStages = removedStages;
    }

    /**
     * 更新的阶段数（改名/排序）
     */
    public void setUpdatedStages(final Integer updatedStages) {
        this.updatedStages = updatedStages;
    }

    /**
     * 新增的任务数
     */
    public void setAddedTasks(final Integer addedTasks) {
        this.addedTasks = addedTasks;
    }

    /**
     * 移除的任务数
     */
    public void setRemovedTasks(final Integer removedTasks) {
        this.removedTasks = removedTasks;
    }

    /**
     * 更新的任务数（改名/必填/份数/表单/排序）
     */
    public void setUpdatedTasks(final Integer updatedTasks) {
        this.updatedTasks = updatedTasks;
    }

    /**
     * 跳过条数 = 预览出参 {@code skipped} 数组的长度（**按条计**：跳过的阶段 1 条 + 该阶段下被跳过的任务各 1 条）。
     * 这些对象因已有提交记录而整段不参与同步、不算变更，故可能六个变更计数全为 0 而此值 &gt; 0。
     */
    public void setSkippedCount(final Integer skippedCount) {
        this.skippedCount = skippedCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageSyncResultVo)) return false;
        final StageSyncResultVo other = (StageSyncResultVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$addedStages = this.getAddedStages();
        final Object other$addedStages = other.getAddedStages();
        if (this$addedStages == null ? other$addedStages != null : !this$addedStages.equals(other$addedStages)) return false;
        final Object this$removedStages = this.getRemovedStages();
        final Object other$removedStages = other.getRemovedStages();
        if (this$removedStages == null ? other$removedStages != null : !this$removedStages.equals(other$removedStages)) return false;
        final Object this$updatedStages = this.getUpdatedStages();
        final Object other$updatedStages = other.getUpdatedStages();
        if (this$updatedStages == null ? other$updatedStages != null : !this$updatedStages.equals(other$updatedStages)) return false;
        final Object this$addedTasks = this.getAddedTasks();
        final Object other$addedTasks = other.getAddedTasks();
        if (this$addedTasks == null ? other$addedTasks != null : !this$addedTasks.equals(other$addedTasks)) return false;
        final Object this$removedTasks = this.getRemovedTasks();
        final Object other$removedTasks = other.getRemovedTasks();
        if (this$removedTasks == null ? other$removedTasks != null : !this$removedTasks.equals(other$removedTasks)) return false;
        final Object this$updatedTasks = this.getUpdatedTasks();
        final Object other$updatedTasks = other.getUpdatedTasks();
        if (this$updatedTasks == null ? other$updatedTasks != null : !this$updatedTasks.equals(other$updatedTasks)) return false;
        final Object this$skippedCount = this.getSkippedCount();
        final Object other$skippedCount = other.getSkippedCount();
        if (this$skippedCount == null ? other$skippedCount != null : !this$skippedCount.equals(other$skippedCount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageSyncResultVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $addedStages = this.getAddedStages();
        result = result * PRIME + ($addedStages == null ? 43 : $addedStages.hashCode());
        final Object $removedStages = this.getRemovedStages();
        result = result * PRIME + ($removedStages == null ? 43 : $removedStages.hashCode());
        final Object $updatedStages = this.getUpdatedStages();
        result = result * PRIME + ($updatedStages == null ? 43 : $updatedStages.hashCode());
        final Object $addedTasks = this.getAddedTasks();
        result = result * PRIME + ($addedTasks == null ? 43 : $addedTasks.hashCode());
        final Object $removedTasks = this.getRemovedTasks();
        result = result * PRIME + ($removedTasks == null ? 43 : $removedTasks.hashCode());
        final Object $updatedTasks = this.getUpdatedTasks();
        result = result * PRIME + ($updatedTasks == null ? 43 : $updatedTasks.hashCode());
        final Object $skippedCount = this.getSkippedCount();
        result = result * PRIME + ($skippedCount == null ? 43 : $skippedCount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageSyncResultVo(addedStages=" + this.getAddedStages() + ", removedStages=" + this.getRemovedStages() + ", updatedStages=" + this.getUpdatedStages() + ", addedTasks=" + this.getAddedTasks() + ", removedTasks=" + this.getRemovedTasks() + ", updatedTasks=" + this.getUpdatedTasks() + ", skippedCount=" + this.getSkippedCount() + ")";
    }
}
