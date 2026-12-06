package com.shy.db.vo;

import java.io.Serializable;

/**
 * 通用阶段任务-初始化默认配置结果 VO（POST /admin/stage/init 出参）：
 * 供前端提示"已生成 N 个阶段、M 个任务及其表单"。
 */
public class StageInitResultVo implements Serializable {
    /**
     * 生成的阶段数
     */
    private Integer stageCount = 0;
    /**
     * 生成的任务数
     */
    private Integer taskCount = 0;
    /**
     * 生成的表单数（与任务数一致，1 任务 1 张专属表单）
     */
    private Integer formCount = 0;
    /**
     * 预置的字段数（16 张表单的字段合计）
     */
    private Integer fieldCount = 0;
    private static final long serialVersionUID = 1L;

    public StageInitResultVo() {
    }

    /**
     * 生成的阶段数
     */
    public Integer getStageCount() {
        return this.stageCount;
    }

    /**
     * 生成的任务数
     */
    public Integer getTaskCount() {
        return this.taskCount;
    }

    /**
     * 生成的表单数（与任务数一致，1 任务 1 张专属表单）
     */
    public Integer getFormCount() {
        return this.formCount;
    }

    /**
     * 预置的字段数（16 张表单的字段合计）
     */
    public Integer getFieldCount() {
        return this.fieldCount;
    }

    /**
     * 生成的阶段数
     */
    public void setStageCount(final Integer stageCount) {
        this.stageCount = stageCount;
    }

    /**
     * 生成的任务数
     */
    public void setTaskCount(final Integer taskCount) {
        this.taskCount = taskCount;
    }

    /**
     * 生成的表单数（与任务数一致，1 任务 1 张专属表单）
     */
    public void setFormCount(final Integer formCount) {
        this.formCount = formCount;
    }

    /**
     * 预置的字段数（16 张表单的字段合计）
     */
    public void setFieldCount(final Integer fieldCount) {
        this.fieldCount = fieldCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageInitResultVo)) return false;
        final StageInitResultVo other = (StageInitResultVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$stageCount = this.getStageCount();
        final Object other$stageCount = other.getStageCount();
        if (this$stageCount == null ? other$stageCount != null : !this$stageCount.equals(other$stageCount)) return false;
        final Object this$taskCount = this.getTaskCount();
        final Object other$taskCount = other.getTaskCount();
        if (this$taskCount == null ? other$taskCount != null : !this$taskCount.equals(other$taskCount)) return false;
        final Object this$formCount = this.getFormCount();
        final Object other$formCount = other.getFormCount();
        if (this$formCount == null ? other$formCount != null : !this$formCount.equals(other$formCount)) return false;
        final Object this$fieldCount = this.getFieldCount();
        final Object other$fieldCount = other.getFieldCount();
        if (this$fieldCount == null ? other$fieldCount != null : !this$fieldCount.equals(other$fieldCount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageInitResultVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $stageCount = this.getStageCount();
        result = result * PRIME + ($stageCount == null ? 43 : $stageCount.hashCode());
        final Object $taskCount = this.getTaskCount();
        result = result * PRIME + ($taskCount == null ? 43 : $taskCount.hashCode());
        final Object $formCount = this.getFormCount();
        result = result * PRIME + ($formCount == null ? 43 : $formCount.hashCode());
        final Object $fieldCount = this.getFieldCount();
        result = result * PRIME + ($fieldCount == null ? 43 : $fieldCount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageInitResultVo(stageCount=" + this.getStageCount() + ", taskCount=" + this.getTaskCount() + ", formCount=" + this.getFormCount() + ", fieldCount=" + this.getFieldCount() + ")";
    }
}
