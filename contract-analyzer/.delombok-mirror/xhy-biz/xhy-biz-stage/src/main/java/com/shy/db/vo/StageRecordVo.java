package com.shy.db.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 阶段任务提交记录（活动总览「表单记录 / 申请汇总」出参，bug8102 意见二）。
 * <p>
 * 一行 = 某实例下的一份提交记录，连同所属**阶段与任务的快照名**（实例内发生时的名字，
 * 配置后来改名也不影响历史记录的显示）与提交/确认信息。
 * 前端两个 tab 共用这一份有序数据：表单记录 = 逐份平铺；申请汇总 = 按阶段+任务聚合（份数、确认状态）。
 */
public class StageRecordVo implements Serializable {
    /**
     * 提交记录id（xhy_stage_task_submit.id；字段名与 stage/*TaskList 里的 records[].id 一致，前端弹窗直接复用）
     */
    private Long id;
    /**
     * 实例任务id（xhy_stage_instance_task_snapshot.id，前端按任务聚合申请汇总用）
     */
    private Long instanceTaskId;
    /**
     * 阶段名快照
     */
    private String stageName;
    /**
     * 阶段顺序（排序用）
     */
    private Integer stageSort;
    /**
     * 任务名快照（业务侧即"表单名称"）
     */
    private String taskName;
    /**
     * 任务对应的表单id（前端「查看」某一份答案时按它取表单结构）
     */
    private Long formId;
    /**
     * 任务顺序（同阶段内排序用）
     */
    private Integer taskSort;
    /**
     * 是否可多份（前端展示「可多份 · N 份」）
     */
    private Boolean multiAble;
    /**
     * 第几份（同一任务下的提交序号，从 1 开始）
     */
    private Integer seq;
    /**
     * 提交说明
     */
    private String remark;
    /**
     * 提交人姓名
     */
    private String submitUserName;
    /**
     * 提交时间
     */
    private Date submitTime;
    /**
     * 确认状态（StageTaskStatusEnum）：1待确认 2已确认 3已退回
     */
    private Integer status;
    /**
     * 确认人姓名（待确认时为空）
     */
    private String confirmUserName;
    /**
     * 确认时间（待确认时为空）
     */
    private Date confirmTime;
    /**
     * 确认/退回意见
     */
    private String confirmRemark;
    private static final long serialVersionUID = 1L;

    public StageRecordVo() {
    }

    /**
     * 提交记录id（xhy_stage_task_submit.id；字段名与 stage/*TaskList 里的 records[].id 一致，前端弹窗直接复用）
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 实例任务id（xhy_stage_instance_task_snapshot.id，前端按任务聚合申请汇总用）
     */
    public Long getInstanceTaskId() {
        return this.instanceTaskId;
    }

    /**
     * 阶段名快照
     */
    public String getStageName() {
        return this.stageName;
    }

    /**
     * 阶段顺序（排序用）
     */
    public Integer getStageSort() {
        return this.stageSort;
    }

    /**
     * 任务名快照（业务侧即"表单名称"）
     */
    public String getTaskName() {
        return this.taskName;
    }

    /**
     * 任务对应的表单id（前端「查看」某一份答案时按它取表单结构）
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 任务顺序（同阶段内排序用）
     */
    public Integer getTaskSort() {
        return this.taskSort;
    }

    /**
     * 是否可多份（前端展示「可多份 · N 份」）
     */
    public Boolean getMultiAble() {
        return this.multiAble;
    }

    /**
     * 第几份（同一任务下的提交序号，从 1 开始）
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
     * 提交人姓名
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
     * 确认状态（StageTaskStatusEnum）：1待确认 2已确认 3已退回
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 确认人姓名（待确认时为空）
     */
    public String getConfirmUserName() {
        return this.confirmUserName;
    }

    /**
     * 确认时间（待确认时为空）
     */
    public Date getConfirmTime() {
        return this.confirmTime;
    }

    /**
     * 确认/退回意见
     */
    public String getConfirmRemark() {
        return this.confirmRemark;
    }

    /**
     * 提交记录id（xhy_stage_task_submit.id；字段名与 stage/*TaskList 里的 records[].id 一致，前端弹窗直接复用）
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 实例任务id（xhy_stage_instance_task_snapshot.id，前端按任务聚合申请汇总用）
     */
    public void setInstanceTaskId(final Long instanceTaskId) {
        this.instanceTaskId = instanceTaskId;
    }

    /**
     * 阶段名快照
     */
    public void setStageName(final String stageName) {
        this.stageName = stageName;
    }

    /**
     * 阶段顺序（排序用）
     */
    public void setStageSort(final Integer stageSort) {
        this.stageSort = stageSort;
    }

    /**
     * 任务名快照（业务侧即"表单名称"）
     */
    public void setTaskName(final String taskName) {
        this.taskName = taskName;
    }

    /**
     * 任务对应的表单id（前端「查看」某一份答案时按它取表单结构）
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 任务顺序（同阶段内排序用）
     */
    public void setTaskSort(final Integer taskSort) {
        this.taskSort = taskSort;
    }

    /**
     * 是否可多份（前端展示「可多份 · N 份」）
     */
    public void setMultiAble(final Boolean multiAble) {
        this.multiAble = multiAble;
    }

    /**
     * 第几份（同一任务下的提交序号，从 1 开始）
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
     * 提交人姓名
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
     * 确认状态（StageTaskStatusEnum）：1待确认 2已确认 3已退回
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * 确认人姓名（待确认时为空）
     */
    public void setConfirmUserName(final String confirmUserName) {
        this.confirmUserName = confirmUserName;
    }

    /**
     * 确认时间（待确认时为空）
     */
    public void setConfirmTime(final Date confirmTime) {
        this.confirmTime = confirmTime;
    }

    /**
     * 确认/退回意见
     */
    public void setConfirmRemark(final String confirmRemark) {
        this.confirmRemark = confirmRemark;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageRecordVo)) return false;
        final StageRecordVo other = (StageRecordVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$instanceTaskId = this.getInstanceTaskId();
        final Object other$instanceTaskId = other.getInstanceTaskId();
        if (this$instanceTaskId == null ? other$instanceTaskId != null : !this$instanceTaskId.equals(other$instanceTaskId)) return false;
        final Object this$stageSort = this.getStageSort();
        final Object other$stageSort = other.getStageSort();
        if (this$stageSort == null ? other$stageSort != null : !this$stageSort.equals(other$stageSort)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$taskSort = this.getTaskSort();
        final Object other$taskSort = other.getTaskSort();
        if (this$taskSort == null ? other$taskSort != null : !this$taskSort.equals(other$taskSort)) return false;
        final Object this$multiAble = this.getMultiAble();
        final Object other$multiAble = other.getMultiAble();
        if (this$multiAble == null ? other$multiAble != null : !this$multiAble.equals(other$multiAble)) return false;
        final Object this$seq = this.getSeq();
        final Object other$seq = other.getSeq();
        if (this$seq == null ? other$seq != null : !this$seq.equals(other$seq)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$stageName = this.getStageName();
        final Object other$stageName = other.getStageName();
        if (this$stageName == null ? other$stageName != null : !this$stageName.equals(other$stageName)) return false;
        final Object this$taskName = this.getTaskName();
        final Object other$taskName = other.getTaskName();
        if (this$taskName == null ? other$taskName != null : !this$taskName.equals(other$taskName)) return false;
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
        return other instanceof StageRecordVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $instanceTaskId = this.getInstanceTaskId();
        result = result * PRIME + ($instanceTaskId == null ? 43 : $instanceTaskId.hashCode());
        final Object $stageSort = this.getStageSort();
        result = result * PRIME + ($stageSort == null ? 43 : $stageSort.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $taskSort = this.getTaskSort();
        result = result * PRIME + ($taskSort == null ? 43 : $taskSort.hashCode());
        final Object $multiAble = this.getMultiAble();
        result = result * PRIME + ($multiAble == null ? 43 : $multiAble.hashCode());
        final Object $seq = this.getSeq();
        result = result * PRIME + ($seq == null ? 43 : $seq.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $stageName = this.getStageName();
        result = result * PRIME + ($stageName == null ? 43 : $stageName.hashCode());
        final Object $taskName = this.getTaskName();
        result = result * PRIME + ($taskName == null ? 43 : $taskName.hashCode());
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
        return "StageRecordVo(id=" + this.getId() + ", instanceTaskId=" + this.getInstanceTaskId() + ", stageName=" + this.getStageName() + ", stageSort=" + this.getStageSort() + ", taskName=" + this.getTaskName() + ", formId=" + this.getFormId() + ", taskSort=" + this.getTaskSort() + ", multiAble=" + this.getMultiAble() + ", seq=" + this.getSeq() + ", remark=" + this.getRemark() + ", submitUserName=" + this.getSubmitUserName() + ", submitTime=" + this.getSubmitTime() + ", status=" + this.getStatus() + ", confirmUserName=" + this.getConfirmUserName() + ", confirmTime=" + this.getConfirmTime() + ", confirmRemark=" + this.getConfirmRemark() + ")";
    }
}
