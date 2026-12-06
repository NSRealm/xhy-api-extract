package com.shy.db.bo;

import com.shy.common.bo.FormPageBo;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 保存阶段任务草稿入参（POST /admin/stage/instance/task/draft/save）。
 * <p>
 * 与提交入参同构：pages 直接复用表单模块的 {@link FormPageBo}，草稿答案同样按
 * "任务表单 formId + 记录 id" 落 xhy_form_answer，因此**不需要另造一套答案 JSON 与合并逻辑**。
 * 与提交的差别只有两点：① 不带 recordId（草稿由后端按"实例任务"定位并覆盖）；
 * ② 不做必填/数值范围校验（允许只填一半就存）。
 */
public class StageTaskDraftBo implements Serializable {
    /**
     * 实例任务id（xhy_stage_instance_task_snapshot.id）
     */
    @NotNull(message = "instanceTaskId不能为空！")
    private Long instanceTaskId;
    /**
     * 提交说明（选填）：随草稿一起暂存，提交时可原样沿用，避免用户重填
     */
    private String remark;
    /**
     * 表单各页答案（允许未填完）
     */
    @NotNull(message = "表单答案不能为空！")
    private List<FormPageBo> pages;
    private static final long serialVersionUID = 1L;

    public StageTaskDraftBo() {
    }

    /**
     * 实例任务id（xhy_stage_instance_task_snapshot.id）
     */
    public Long getInstanceTaskId() {
        return this.instanceTaskId;
    }

    /**
     * 提交说明（选填）：随草稿一起暂存，提交时可原样沿用，避免用户重填
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 表单各页答案（允许未填完）
     */
    public List<FormPageBo> getPages() {
        return this.pages;
    }

    /**
     * 实例任务id（xhy_stage_instance_task_snapshot.id）
     */
    public void setInstanceTaskId(final Long instanceTaskId) {
        this.instanceTaskId = instanceTaskId;
    }

    /**
     * 提交说明（选填）：随草稿一起暂存，提交时可原样沿用，避免用户重填
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    /**
     * 表单各页答案（允许未填完）
     */
    public void setPages(final List<FormPageBo> pages) {
        this.pages = pages;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageTaskDraftBo)) return false;
        final StageTaskDraftBo other = (StageTaskDraftBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$instanceTaskId = this.getInstanceTaskId();
        final Object other$instanceTaskId = other.getInstanceTaskId();
        if (this$instanceTaskId == null ? other$instanceTaskId != null : !this$instanceTaskId.equals(other$instanceTaskId)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$pages = this.getPages();
        final Object other$pages = other.getPages();
        if (this$pages == null ? other$pages != null : !this$pages.equals(other$pages)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageTaskDraftBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $instanceTaskId = this.getInstanceTaskId();
        result = result * PRIME + ($instanceTaskId == null ? 43 : $instanceTaskId.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $pages = this.getPages();
        result = result * PRIME + ($pages == null ? 43 : $pages.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageTaskDraftBo(instanceTaskId=" + this.getInstanceTaskId() + ", remark=" + this.getRemark() + ", pages=" + this.getPages() + ")";
    }
}
