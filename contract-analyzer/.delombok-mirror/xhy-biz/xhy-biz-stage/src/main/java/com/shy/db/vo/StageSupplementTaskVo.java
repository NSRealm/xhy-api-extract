package com.shy.db.vo;

import java.io.Serializable;

/**
 * 通用阶段任务-补充材料新增出参 VO（POST /admin/stage/instance/supplement/add 出参，见设计说明书 §6.1 / §12）：
 * {@code {taskId, formId}}。
 * <p>
 * 为什么把 formId 一起回给前端：补充材料是**两步交互** —— 先建任务（后端同时建一张空表单），
 * 前端拿到 formId 后再跳现有字段配置页 /form/setFormField?formId=xx&columns=required 配字段；
 * 若无 formId，前端还得再查一次任务清单才知道新任务挂在哪个表单上。
 */
public class StageSupplementTaskVo implements Serializable {
    /**
     * 新建的实例任务快照id（xhy_stage_instance_task_snapshot.id）：后续提交/删除都按它定位
     */
    private Long taskId;
    /**
     * 随任务自动创建的空表单id（xhy_form.id）：前端「配置字段」跳转用（该表单无页，字段由客户自配）
     */
    private Long formId;
    private static final long serialVersionUID = 1L;

    public StageSupplementTaskVo() {
    }

    /**
     * 新建的实例任务快照id（xhy_stage_instance_task_snapshot.id）：后续提交/删除都按它定位
     */
    public Long getTaskId() {
        return this.taskId;
    }

    /**
     * 随任务自动创建的空表单id（xhy_form.id）：前端「配置字段」跳转用（该表单无页，字段由客户自配）
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 新建的实例任务快照id（xhy_stage_instance_task_snapshot.id）：后续提交/删除都按它定位
     */
    public void setTaskId(final Long taskId) {
        this.taskId = taskId;
    }

    /**
     * 随任务自动创建的空表单id（xhy_form.id）：前端「配置字段」跳转用（该表单无页，字段由客户自配）
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageSupplementTaskVo)) return false;
        final StageSupplementTaskVo other = (StageSupplementTaskVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$taskId = this.getTaskId();
        final Object other$taskId = other.getTaskId();
        if (this$taskId == null ? other$taskId != null : !this$taskId.equals(other$taskId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageSupplementTaskVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $taskId = this.getTaskId();
        result = result * PRIME + ($taskId == null ? 43 : $taskId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageSupplementTaskVo(taskId=" + this.getTaskId() + ", formId=" + this.getFormId() + ")";
    }
}
