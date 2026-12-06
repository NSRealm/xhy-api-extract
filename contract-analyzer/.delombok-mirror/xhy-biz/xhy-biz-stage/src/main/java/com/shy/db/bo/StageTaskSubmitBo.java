package com.shy.db.bo;

import com.shy.common.bo.FormPageBo;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 提交任务入参（POST /admin/stage/instance/task/submit）。
 * pages 直接复用表单模块的 {@link FormPageBo}（前端渲染链路与既有表单一致），
 * 后端把各页字段答案汇总后按"任务表单 formId + 提交记录 recordId"落 xhy_form_answer。
 */
public class StageTaskSubmitBo implements Serializable {
    /**
     * 实例任务id（xhy_stage_instance_task_snapshot.id）
     */
    @NotNull(message = "instanceTaskId不能为空！")
    private Long instanceTaskId;
    /**
     * 重提的提交记录 id（可选）：传值 = 重提该份（复用原记录，seq 与份数都不变，仅"已退回"的份可重提）；
     * 为空 = 新增一份（多份任务分多次提交）。
     */
    private Long recordId;
    /**
     * 提交说明（选填）：为空按 NULL 落库，列表处显示空值样式
     */
    private String remark;
    /**
     * 表单各页答案
     */
    @NotNull(message = "表单答案不能为空！")
    private List<FormPageBo> pages;
    private static final long serialVersionUID = 1L;

    public StageTaskSubmitBo() {
    }

    /**
     * 实例任务id（xhy_stage_instance_task_snapshot.id）
     */
    public Long getInstanceTaskId() {
        return this.instanceTaskId;
    }

    /**
     * 重提的提交记录 id（可选）：传值 = 重提该份（复用原记录，seq 与份数都不变，仅"已退回"的份可重提）；
     * 为空 = 新增一份（多份任务分多次提交）。
     */
    public Long getRecordId() {
        return this.recordId;
    }

    /**
     * 提交说明（选填）：为空按 NULL 落库，列表处显示空值样式
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 表单各页答案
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
     * 重提的提交记录 id（可选）：传值 = 重提该份（复用原记录，seq 与份数都不变，仅"已退回"的份可重提）；
     * 为空 = 新增一份（多份任务分多次提交）。
     */
    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    /**
     * 提交说明（选填）：为空按 NULL 落库，列表处显示空值样式
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    /**
     * 表单各页答案
     */
    public void setPages(final List<FormPageBo> pages) {
        this.pages = pages;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageTaskSubmitBo)) return false;
        final StageTaskSubmitBo other = (StageTaskSubmitBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$instanceTaskId = this.getInstanceTaskId();
        final Object other$instanceTaskId = other.getInstanceTaskId();
        if (this$instanceTaskId == null ? other$instanceTaskId != null : !this$instanceTaskId.equals(other$instanceTaskId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$pages = this.getPages();
        final Object other$pages = other.getPages();
        if (this$pages == null ? other$pages != null : !this$pages.equals(other$pages)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageTaskSubmitBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $instanceTaskId = this.getInstanceTaskId();
        result = result * PRIME + ($instanceTaskId == null ? 43 : $instanceTaskId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $pages = this.getPages();
        result = result * PRIME + ($pages == null ? 43 : $pages.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageTaskSubmitBo(instanceTaskId=" + this.getInstanceTaskId() + ", recordId=" + this.getRecordId() + ", remark=" + this.getRemark() + ", pages=" + this.getPages() + ")";
    }
}
