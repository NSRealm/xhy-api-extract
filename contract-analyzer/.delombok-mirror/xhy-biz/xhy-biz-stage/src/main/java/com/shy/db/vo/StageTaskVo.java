package com.shy.db.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 通用阶段任务-任务 VO，两处复用（字段名与接口契约一致）：
 * ① 配置页 GET /admin/stage/list：阶段下的任务清单，此时 records 为空、applyTask 标记"申请表单"；
 * ② 执行页 GET /admin/stage/instance/stageTaskList：实例任务 + 各次提交记录（records）。
 */
public class StageTaskVo implements Serializable {
    /**
     * 任务定义id（xhy_stage_task.id）或实例任务id（xhy_stage_instance_task_snapshot.id），按所处接口区分
     */
    private Long id;
    /**
     * 任务名称（即表单标题）
     */
    private String taskName;
    /**
     * 任务专属表单id（xhy_form.id）：前端「配置字段」跳 /form/setFormField?formId= 用
     */
    private Long formId;
    /**
     * 流程模板id：非空=流程任务（本期预留，不提供提交入口）
     */
    private Long processTemplateId;
    /**
     * 是否必填
     */
    private Boolean required;
    /**
     * 是否可提交多份
     */
    private Boolean multiAble;
    /**
     * 已提交份数（配置页无此概念时为 0）
     */
    private Integer submitCount;
    /**
     * 任务状态（StageTaskStatusEnum），配置页为空。
     */
    private Integer status;
    /**
     * 排序号
     */
    private Integer sort;
    /**
     * 溯源的任务定义id（xhy_stage_task.id，实例任务清单接口填充；配置页为空）。
     * <p>
     * **为空 = 实例级补充材料**（设计说明书 §12.2 的唯一判据）：这类行由分支机构自建、不进配置模板，
     * 前端据此打「补充材料」标签、显示「配置字段 / 删除」入口，并在「要求」列显示"份数不限"；
     * 非空 = 来自阶段配置的任务快照。直接用数据库同名字段而不是再造一个 boolean 标记，是为了让
     * 判据在所有层（表 → 实体 → VO）保持同一个词，不会出现两套说法。
     */
    private Long refTaskId;
    /**
     * 是否为「申请表单」= 第一个阶段的第一张任务（仅配置页使用）
     */
    private Boolean applyTask = false;
    /**
     * 该任务表单是否已配置字段（false 时前端给出"字段未配置"弱提示）
     */
    private Boolean fieldConfigured;
    /**
     * 历次提交记录（仅实例任务清单接口填充；不含草稿）
     */
    private List<StageTaskSubmitVo> records = new ArrayList<>();
    /**
     * 草稿（仅实例任务清单接口填充）：每个实例任务最多一份，为空表示没有草稿。
     * 草稿不占份、不进 records，前端据此显示「继续填写」与「草稿 · 保存时间」。
     */
    private StageTaskDraftVo draft;


    /**
     * 任务提交记录 VO：一份提交 = 一条记录（表 xhy_stage_task_submit）。
     */
    public static class StageTaskSubmitVo implements Serializable {
        /**
         * 提交记录id（xhy_stage_task_submit.id，也是表单答案的 recordId）
         */
        private Long id;
        /**
         * 第几份，从1开始
         */
        private Integer seq;
        /**
         * 提交说明
         */
        private String remark;
        /**
         * 提交人姓名快照
         */
        private String submitUserName;
        /**
         * 提交时间
         */
        private Date submitTime;
        /**
         * 提交状态（StageTaskStatusEnum）：1待确认 2已确认 3已退回
         */
        private Integer status;
        /**
         * 确认/退回操作人姓名快照
         */
        private String confirmUserName;
        /**
         * 确认/退回时间
         */
        private Date confirmTime;
        /**
         * 确认意见 / 退回原因
         */
        private String confirmRemark;
        private static final long serialVersionUID = 1L;

        public StageTaskSubmitVo() {
        }

        /**
         * 提交记录id（xhy_stage_task_submit.id，也是表单答案的 recordId）
         */
        public Long getId() {
            return this.id;
        }

        /**
         * 第几份，从1开始
         */
        public Integer getSeq() {
            return this.seq;
        }

        /**
         * 提交说明
         */
        public String getRemark() {
            return this.remark;
        }

        /**
         * 提交人姓名快照
         */
        public String getSubmitUserName() {
            return this.submitUserName;
        }

        /**
         * 提交时间
         */
        public Date getSubmitTime() {
            return this.submitTime;
        }

        /**
         * 提交状态（StageTaskStatusEnum）：1待确认 2已确认 3已退回
         */
        public Integer getStatus() {
            return this.status;
        }

        /**
         * 确认/退回操作人姓名快照
         */
        public String getConfirmUserName() {
            return this.confirmUserName;
        }

        /**
         * 确认/退回时间
         */
        public Date getConfirmTime() {
            return this.confirmTime;
        }

        /**
         * 确认意见 / 退回原因
         */
        public String getConfirmRemark() {
            return this.confirmRemark;
        }

        /**
         * 提交记录id（xhy_stage_task_submit.id，也是表单答案的 recordId）
         */
        public void setId(final Long id) {
            this.id = id;
        }

        /**
         * 第几份，从1开始
         */
        public void setSeq(final Integer seq) {
            this.seq = seq;
        }

        /**
         * 提交说明
         */
        public void setRemark(final String remark) {
            this.remark = remark;
        }

        /**
         * 提交人姓名快照
         */
        public void setSubmitUserName(final String submitUserName) {
            this.submitUserName = submitUserName;
        }

        /**
         * 提交时间
         */
        public void setSubmitTime(final Date submitTime) {
            this.submitTime = submitTime;
        }

        /**
         * 提交状态（StageTaskStatusEnum）：1待确认 2已确认 3已退回
         */
        public void setStatus(final Integer status) {
            this.status = status;
        }

        /**
         * 确认/退回操作人姓名快照
         */
        public void setConfirmUserName(final String confirmUserName) {
            this.confirmUserName = confirmUserName;
        }

        /**
         * 确认/退回时间
         */
        public void setConfirmTime(final Date confirmTime) {
            this.confirmTime = confirmTime;
        }

        /**
         * 确认意见 / 退回原因
         */
        public void setConfirmRemark(final String confirmRemark) {
            this.confirmRemark = confirmRemark;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof StageTaskVo.StageTaskSubmitVo)) return false;
            final StageTaskVo.StageTaskSubmitVo other = (StageTaskVo.StageTaskSubmitVo) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$id = this.getId();
            final Object other$id = other.getId();
            if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
            final Object this$seq = this.getSeq();
            final Object other$seq = other.getSeq();
            if (this$seq == null ? other$seq != null : !this$seq.equals(other$seq)) return false;
            final Object this$status = this.getStatus();
            final Object other$status = other.getStatus();
            if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
            final Object this$remark = this.getRemark();
            final Object other$remark = other.getRemark();
            if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
            final Object this$submitUserName = this.getSubmitUserName();
            final Object other$submitUserName = other.getSubmitUserName();
            if (this$submitUserName == null ? other$submitUserName != null : !this$submitUserName.equals(other$submitUserName)) return false;
            final Object this$submitTime = this.getSubmitTime();
            final Object other$submitTime = other.getSubmitTime();
            if (this$submitTime == null ? other$submitTime != null : !this$submitTime.equals(other$submitTime)) return false;
            final Object this$confirmUserName = this.getConfirmUserName();
            final Object other$confirmUserName = other.getConfirmUserName();
            if (this$confirmUserName == null ? other$confirmUserName != null : !this$confirmUserName.equals(other$confirmUserName)) return false;
            final Object this$confirmTime = this.getConfirmTime();
            final Object other$confirmTime = other.getConfirmTime();
            if (this$confirmTime == null ? other$confirmTime != null : !this$confirmTime.equals(other$confirmTime)) return false;
            final Object this$confirmRemark = this.getConfirmRemark();
            final Object other$confirmRemark = other.getConfirmRemark();
            if (this$confirmRemark == null ? other$confirmRemark != null : !this$confirmRemark.equals(other$confirmRemark)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof StageTaskVo.StageTaskSubmitVo;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $id = this.getId();
            result = result * PRIME + ($id == null ? 43 : $id.hashCode());
            final Object $seq = this.getSeq();
            result = result * PRIME + ($seq == null ? 43 : $seq.hashCode());
            final Object $status = this.getStatus();
            result = result * PRIME + ($status == null ? 43 : $status.hashCode());
            final Object $remark = this.getRemark();
            result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
            final Object $submitUserName = this.getSubmitUserName();
            result = result * PRIME + ($submitUserName == null ? 43 : $submitUserName.hashCode());
            final Object $submitTime = this.getSubmitTime();
            result = result * PRIME + ($submitTime == null ? 43 : $submitTime.hashCode());
            final Object $confirmUserName = this.getConfirmUserName();
            result = result * PRIME + ($confirmUserName == null ? 43 : $confirmUserName.hashCode());
            final Object $confirmTime = this.getConfirmTime();
            result = result * PRIME + ($confirmTime == null ? 43 : $confirmTime.hashCode());
            final Object $confirmRemark = this.getConfirmRemark();
            result = result * PRIME + ($confirmRemark == null ? 43 : $confirmRemark.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "StageTaskVo.StageTaskSubmitVo(id=" + this.getId() + ", seq=" + this.getSeq() + ", remark=" + this.getRemark() + ", submitUserName=" + this.getSubmitUserName() + ", submitTime=" + this.getSubmitTime() + ", status=" + this.getStatus() + ", confirmUserName=" + this.getConfirmUserName() + ", confirmTime=" + this.getConfirmTime() + ", confirmRemark=" + this.getConfirmRemark() + ")";
        }
    }

    private static final long serialVersionUID = 1L;

    public StageTaskVo() {
    }

    /**
     * 任务定义id（xhy_stage_task.id）或实例任务id（xhy_stage_instance_task_snapshot.id），按所处接口区分
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 任务名称（即表单标题）
     */
    public String getTaskName() {
        return this.taskName;
    }

    /**
     * 任务专属表单id（xhy_form.id）：前端「配置字段」跳 /form/setFormField?formId= 用
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 流程模板id：非空=流程任务（本期预留，不提供提交入口）
     */
    public Long getProcessTemplateId() {
        return this.processTemplateId;
    }

    /**
     * 是否必填
     */
    public Boolean getRequired() {
        return this.required;
    }

    /**
     * 是否可提交多份
     */
    public Boolean getMultiAble() {
        return this.multiAble;
    }

    /**
     * 已提交份数（配置页无此概念时为 0）
     */
    public Integer getSubmitCount() {
        return this.submitCount;
    }

    /**
     * 任务状态（StageTaskStatusEnum），配置页为空。
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 排序号
     */
    public Integer getSort() {
        return this.sort;
    }

    /**
     * 溯源的任务定义id（xhy_stage_task.id，实例任务清单接口填充；配置页为空）。
     * <p>
     * **为空 = 实例级补充材料**（设计说明书 §12.2 的唯一判据）：这类行由分支机构自建、不进配置模板，
     * 前端据此打「补充材料」标签、显示「配置字段 / 删除」入口，并在「要求」列显示"份数不限"；
     * 非空 = 来自阶段配置的任务快照。直接用数据库同名字段而不是再造一个 boolean 标记，是为了让
     * 判据在所有层（表 → 实体 → VO）保持同一个词，不会出现两套说法。
     */
    public Long getRefTaskId() {
        return this.refTaskId;
    }

    /**
     * 是否为「申请表单」= 第一个阶段的第一张任务（仅配置页使用）
     */
    public Boolean getApplyTask() {
        return this.applyTask;
    }

    /**
     * 该任务表单是否已配置字段（false 时前端给出"字段未配置"弱提示）
     */
    public Boolean getFieldConfigured() {
        return this.fieldConfigured;
    }

    /**
     * 历次提交记录（仅实例任务清单接口填充；不含草稿）
     */
    public List<StageTaskSubmitVo> getRecords() {
        return this.records;
    }

    /**
     * 草稿（仅实例任务清单接口填充）：每个实例任务最多一份，为空表示没有草稿。
     * 草稿不占份、不进 records，前端据此显示「继续填写」与「草稿 · 保存时间」。
     */
    public StageTaskDraftVo getDraft() {
        return this.draft;
    }

    /**
     * 任务定义id（xhy_stage_task.id）或实例任务id（xhy_stage_instance_task_snapshot.id），按所处接口区分
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 任务名称（即表单标题）
     */
    public void setTaskName(final String taskName) {
        this.taskName = taskName;
    }

    /**
     * 任务专属表单id（xhy_form.id）：前端「配置字段」跳 /form/setFormField?formId= 用
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 流程模板id：非空=流程任务（本期预留，不提供提交入口）
     */
    public void setProcessTemplateId(final Long processTemplateId) {
        this.processTemplateId = processTemplateId;
    }

    /**
     * 是否必填
     */
    public void setRequired(final Boolean required) {
        this.required = required;
    }

    /**
     * 是否可提交多份
     */
    public void setMultiAble(final Boolean multiAble) {
        this.multiAble = multiAble;
    }

    /**
     * 已提交份数（配置页无此概念时为 0）
     */
    public void setSubmitCount(final Integer submitCount) {
        this.submitCount = submitCount;
    }

    /**
     * 任务状态（StageTaskStatusEnum），配置页为空。
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * 排序号
     */
    public void setSort(final Integer sort) {
        this.sort = sort;
    }

    /**
     * 溯源的任务定义id（xhy_stage_task.id，实例任务清单接口填充；配置页为空）。
     * <p>
     * **为空 = 实例级补充材料**（设计说明书 §12.2 的唯一判据）：这类行由分支机构自建、不进配置模板，
     * 前端据此打「补充材料」标签、显示「配置字段 / 删除」入口，并在「要求」列显示"份数不限"；
     * 非空 = 来自阶段配置的任务快照。直接用数据库同名字段而不是再造一个 boolean 标记，是为了让
     * 判据在所有层（表 → 实体 → VO）保持同一个词，不会出现两套说法。
     */
    public void setRefTaskId(final Long refTaskId) {
        this.refTaskId = refTaskId;
    }

    /**
     * 是否为「申请表单」= 第一个阶段的第一张任务（仅配置页使用）
     */
    public void setApplyTask(final Boolean applyTask) {
        this.applyTask = applyTask;
    }

    /**
     * 该任务表单是否已配置字段（false 时前端给出"字段未配置"弱提示）
     */
    public void setFieldConfigured(final Boolean fieldConfigured) {
        this.fieldConfigured = fieldConfigured;
    }

    /**
     * 历次提交记录（仅实例任务清单接口填充；不含草稿）
     */
    public void setRecords(final List<StageTaskSubmitVo> records) {
        this.records = records;
    }

    /**
     * 草稿（仅实例任务清单接口填充）：每个实例任务最多一份，为空表示没有草稿。
     * 草稿不占份、不进 records，前端据此显示「继续填写」与「草稿 · 保存时间」。
     */
    public void setDraft(final StageTaskDraftVo draft) {
        this.draft = draft;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageTaskVo)) return false;
        final StageTaskVo other = (StageTaskVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$processTemplateId = this.getProcessTemplateId();
        final Object other$processTemplateId = other.getProcessTemplateId();
        if (this$processTemplateId == null ? other$processTemplateId != null : !this$processTemplateId.equals(other$processTemplateId)) return false;
        final Object this$required = this.getRequired();
        final Object other$required = other.getRequired();
        if (this$required == null ? other$required != null : !this$required.equals(other$required)) return false;
        final Object this$multiAble = this.getMultiAble();
        final Object other$multiAble = other.getMultiAble();
        if (this$multiAble == null ? other$multiAble != null : !this$multiAble.equals(other$multiAble)) return false;
        final Object this$submitCount = this.getSubmitCount();
        final Object other$submitCount = other.getSubmitCount();
        if (this$submitCount == null ? other$submitCount != null : !this$submitCount.equals(other$submitCount)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$sort = this.getSort();
        final Object other$sort = other.getSort();
        if (this$sort == null ? other$sort != null : !this$sort.equals(other$sort)) return false;
        final Object this$refTaskId = this.getRefTaskId();
        final Object other$refTaskId = other.getRefTaskId();
        if (this$refTaskId == null ? other$refTaskId != null : !this$refTaskId.equals(other$refTaskId)) return false;
        final Object this$applyTask = this.getApplyTask();
        final Object other$applyTask = other.getApplyTask();
        if (this$applyTask == null ? other$applyTask != null : !this$applyTask.equals(other$applyTask)) return false;
        final Object this$fieldConfigured = this.getFieldConfigured();
        final Object other$fieldConfigured = other.getFieldConfigured();
        if (this$fieldConfigured == null ? other$fieldConfigured != null : !this$fieldConfigured.equals(other$fieldConfigured)) return false;
        final Object this$taskName = this.getTaskName();
        final Object other$taskName = other.getTaskName();
        if (this$taskName == null ? other$taskName != null : !this$taskName.equals(other$taskName)) return false;
        final Object this$records = this.getRecords();
        final Object other$records = other.getRecords();
        if (this$records == null ? other$records != null : !this$records.equals(other$records)) return false;
        final Object this$draft = this.getDraft();
        final Object other$draft = other.getDraft();
        if (this$draft == null ? other$draft != null : !this$draft.equals(other$draft)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageTaskVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $processTemplateId = this.getProcessTemplateId();
        result = result * PRIME + ($processTemplateId == null ? 43 : $processTemplateId.hashCode());
        final Object $required = this.getRequired();
        result = result * PRIME + ($required == null ? 43 : $required.hashCode());
        final Object $multiAble = this.getMultiAble();
        result = result * PRIME + ($multiAble == null ? 43 : $multiAble.hashCode());
        final Object $submitCount = this.getSubmitCount();
        result = result * PRIME + ($submitCount == null ? 43 : $submitCount.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $sort = this.getSort();
        result = result * PRIME + ($sort == null ? 43 : $sort.hashCode());
        final Object $refTaskId = this.getRefTaskId();
        result = result * PRIME + ($refTaskId == null ? 43 : $refTaskId.hashCode());
        final Object $applyTask = this.getApplyTask();
        result = result * PRIME + ($applyTask == null ? 43 : $applyTask.hashCode());
        final Object $fieldConfigured = this.getFieldConfigured();
        result = result * PRIME + ($fieldConfigured == null ? 43 : $fieldConfigured.hashCode());
        final Object $taskName = this.getTaskName();
        result = result * PRIME + ($taskName == null ? 43 : $taskName.hashCode());
        final Object $records = this.getRecords();
        result = result * PRIME + ($records == null ? 43 : $records.hashCode());
        final Object $draft = this.getDraft();
        result = result * PRIME + ($draft == null ? 43 : $draft.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageTaskVo(id=" + this.getId() + ", taskName=" + this.getTaskName() + ", formId=" + this.getFormId() + ", processTemplateId=" + this.getProcessTemplateId() + ", required=" + this.getRequired() + ", multiAble=" + this.getMultiAble() + ", submitCount=" + this.getSubmitCount() + ", status=" + this.getStatus() + ", sort=" + this.getSort() + ", refTaskId=" + this.getRefTaskId() + ", applyTask=" + this.getApplyTask() + ", fieldConfigured=" + this.getFieldConfigured() + ", records=" + this.getRecords() + ", draft=" + this.getDraft() + ")";
    }
}
