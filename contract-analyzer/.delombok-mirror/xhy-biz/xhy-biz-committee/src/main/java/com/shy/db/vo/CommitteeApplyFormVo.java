package com.shy.db.vo;

import com.shy.common.bo.FormPageBo;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 申请表单出参（GET /admin/committeeActivity/applyForm）：
 * 申请表单 = 当前配置里「第一个阶段（sort 最小）的第一张任务（sort 最小）」，由服务端判定，前端不传 taskId。
 * pages 与 /form/pageWithAnswer 的 data 同构，直接交给前端 formList 渲染。
 */
public class CommitteeApplyFormVo implements Serializable {
    /**
     * 申请表单任务id（xhy_stage_task.id）
     */
    private Long taskId;
    /**
     * 申请表单任务名称（表单标题）
     */
    private String taskName;
    /**
     * 申请表单id（xhy_form.id）
     */
    private Long formId;
    /**
     * 表单页结构（含字段定义；有未提交申请时带草稿答案）
     */
    private List<FormPageBo> pages = new ArrayList<>();
    /**
     * 未提交申请的台账 id（xhy_committee_activity.id）；没有草稿时为空
     */
    private Long activityId;
    /**
     * 未提交申请的申请说明；没有草稿时为空
     */
    private String remark;
    private static final long serialVersionUID = 1L;

    public CommitteeApplyFormVo() {
    }

    /**
     * 申请表单任务id（xhy_stage_task.id）
     */
    public Long getTaskId() {
        return this.taskId;
    }

    /**
     * 申请表单任务名称（表单标题）
     */
    public String getTaskName() {
        return this.taskName;
    }

    /**
     * 申请表单id（xhy_form.id）
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 表单页结构（含字段定义；有未提交申请时带草稿答案）
     */
    public List<FormPageBo> getPages() {
        return this.pages;
    }

    /**
     * 未提交申请的台账 id（xhy_committee_activity.id）；没有草稿时为空
     */
    public Long getActivityId() {
        return this.activityId;
    }

    /**
     * 未提交申请的申请说明；没有草稿时为空
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 申请表单任务id（xhy_stage_task.id）
     */
    public void setTaskId(final Long taskId) {
        this.taskId = taskId;
    }

    /**
     * 申请表单任务名称（表单标题）
     */
    public void setTaskName(final String taskName) {
        this.taskName = taskName;
    }

    /**
     * 申请表单id（xhy_form.id）
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 表单页结构（含字段定义；有未提交申请时带草稿答案）
     */
    public void setPages(final List<FormPageBo> pages) {
        this.pages = pages;
    }

    /**
     * 未提交申请的台账 id（xhy_committee_activity.id）；没有草稿时为空
     */
    public void setActivityId(final Long activityId) {
        this.activityId = activityId;
    }

    /**
     * 未提交申请的申请说明；没有草稿时为空
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommitteeApplyFormVo)) return false;
        final CommitteeApplyFormVo other = (CommitteeApplyFormVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$taskId = this.getTaskId();
        final Object other$taskId = other.getTaskId();
        if (this$taskId == null ? other$taskId != null : !this$taskId.equals(other$taskId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$taskName = this.getTaskName();
        final Object other$taskName = other.getTaskName();
        if (this$taskName == null ? other$taskName != null : !this$taskName.equals(other$taskName)) return false;
        final Object this$pages = this.getPages();
        final Object other$pages = other.getPages();
        if (this$pages == null ? other$pages != null : !this$pages.equals(other$pages)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommitteeApplyFormVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $taskId = this.getTaskId();
        result = result * PRIME + ($taskId == null ? 43 : $taskId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $taskName = this.getTaskName();
        result = result * PRIME + ($taskName == null ? 43 : $taskName.hashCode());
        final Object $pages = this.getPages();
        result = result * PRIME + ($pages == null ? 43 : $pages.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommitteeApplyFormVo(taskId=" + this.getTaskId() + ", taskName=" + this.getTaskName() + ", formId=" + this.getFormId() + ", pages=" + this.getPages() + ", activityId=" + this.getActivityId() + ", remark=" + this.getRemark() + ")";
    }
}
