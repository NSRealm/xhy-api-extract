package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 通用阶段任务-实例任务快照（xhy_stage_instance_task_snapshot）：创建实例时从任务定义 xhy_stage_task 复制
 * （**快照**：活动发起那一刻从任务定义复制，配置后续改动不影响在途活动，除非显式「同步未走到阶段」）。
 * <p>
 * status 由 xhy_stage_task_submit 派生（每次提交/确认/退回后同事务重算落库），submit_count 为已提交份数冗余；
 * ref_task_id 是同步动作的唯一对齐依据（不做名字匹配）。
 */
@Table(name = "`xhy_stage_instance_task_snapshot`")
public class XhyStageInstanceTaskSnapshot implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * 协会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 阶段流实例id
     */
    @Column(name = "`instance_id`")
    private Long instanceId;
    /**
     * 实例阶段id（xhy_stage_instance_stage_snapshot.id）
     */
    @Column(name = "`instance_stage_id`")
    private Long instanceStageId;
    /**
     * 溯源：对应的任务定义id（xhy_stage_task.id）；"同步未走到阶段"按它对配置
     */
    @Column(name = "`ref_task_id`")
    private Long refTaskId;
    /**
     * 任务名称快照
     */
    @Column(name = "`task_name`")
    private String taskName;
    /**
     * 任务表单id快照（该任务专属表单，xhy_form.id）
     */
    @Column(name = "`form_id`")
    private Long formId;
    /**
     * 流程模板id快照：非空=流程任务（本期预留）
     */
    @Column(name = "`process_template_id`")
    private Long processTemplateId;
    /**
     * 是否必填快照
     */
    @Column(name = "`required`")
    private Boolean required;
    /**
     * 是否可多份快照
     */
    @Column(name = "`multi_able`")
    private Boolean multiAble;
    /**
     * 已提交份数（冗余 = 提交记录数）
     */
    @Column(name = "`submit_count`")
    private Integer submitCount;
    /**
     * 任务状态：0未提交 1待确认 2已确认 3已退回（StageTaskStatusEnum，由提交记录派生）
     */
    @Column(name = "`status`")
    private Integer status;
    /**
     * 排序号快照
     */
    @Column(name = "`sort`")
    private Integer sort;
    /**
     * 逻辑删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    private static final long serialVersionUID = 1L;

    public XhyStageInstanceTaskSnapshot() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 协会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 阶段流实例id
     */
    public Long getInstanceId() {
        return this.instanceId;
    }

    /**
     * 实例阶段id（xhy_stage_instance_stage_snapshot.id）
     */
    public Long getInstanceStageId() {
        return this.instanceStageId;
    }

    /**
     * 溯源：对应的任务定义id（xhy_stage_task.id）；"同步未走到阶段"按它对配置
     */
    public Long getRefTaskId() {
        return this.refTaskId;
    }

    /**
     * 任务名称快照
     */
    public String getTaskName() {
        return this.taskName;
    }

    /**
     * 任务表单id快照（该任务专属表单，xhy_form.id）
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 流程模板id快照：非空=流程任务（本期预留）
     */
    public Long getProcessTemplateId() {
        return this.processTemplateId;
    }

    /**
     * 是否必填快照
     */
    public Boolean getRequired() {
        return this.required;
    }

    /**
     * 是否可多份快照
     */
    public Boolean getMultiAble() {
        return this.multiAble;
    }

    /**
     * 已提交份数（冗余 = 提交记录数）
     */
    public Integer getSubmitCount() {
        return this.submitCount;
    }

    /**
     * 任务状态：0未提交 1待确认 2已确认 3已退回（StageTaskStatusEnum，由提交记录派生）
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 排序号快照
     */
    public Integer getSort() {
        return this.sort;
    }

    /**
     * 逻辑删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 协会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 阶段流实例id
     */
    public void setInstanceId(final Long instanceId) {
        this.instanceId = instanceId;
    }

    /**
     * 实例阶段id（xhy_stage_instance_stage_snapshot.id）
     */
    public void setInstanceStageId(final Long instanceStageId) {
        this.instanceStageId = instanceStageId;
    }

    /**
     * 溯源：对应的任务定义id（xhy_stage_task.id）；"同步未走到阶段"按它对配置
     */
    public void setRefTaskId(final Long refTaskId) {
        this.refTaskId = refTaskId;
    }

    /**
     * 任务名称快照
     */
    public void setTaskName(final String taskName) {
        this.taskName = taskName;
    }

    /**
     * 任务表单id快照（该任务专属表单，xhy_form.id）
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 流程模板id快照：非空=流程任务（本期预留）
     */
    public void setProcessTemplateId(final Long processTemplateId) {
        this.processTemplateId = processTemplateId;
    }

    /**
     * 是否必填快照
     */
    public void setRequired(final Boolean required) {
        this.required = required;
    }

    /**
     * 是否可多份快照
     */
    public void setMultiAble(final Boolean multiAble) {
        this.multiAble = multiAble;
    }

    /**
     * 已提交份数（冗余 = 提交记录数）
     */
    public void setSubmitCount(final Integer submitCount) {
        this.submitCount = submitCount;
    }

    /**
     * 任务状态：0未提交 1待确认 2已确认 3已退回（StageTaskStatusEnum，由提交记录派生）
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * 排序号快照
     */
    public void setSort(final Integer sort) {
        this.sort = sort;
    }

    /**
     * 逻辑删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyStageInstanceTaskSnapshot)) return false;
        final XhyStageInstanceTaskSnapshot other = (XhyStageInstanceTaskSnapshot) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$instanceId = this.getInstanceId();
        final Object other$instanceId = other.getInstanceId();
        if (this$instanceId == null ? other$instanceId != null : !this$instanceId.equals(other$instanceId)) return false;
        final Object this$instanceStageId = this.getInstanceStageId();
        final Object other$instanceStageId = other.getInstanceStageId();
        if (this$instanceStageId == null ? other$instanceStageId != null : !this$instanceStageId.equals(other$instanceStageId)) return false;
        final Object this$refTaskId = this.getRefTaskId();
        final Object other$refTaskId = other.getRefTaskId();
        if (this$refTaskId == null ? other$refTaskId != null : !this$refTaskId.equals(other$refTaskId)) return false;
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
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$taskName = this.getTaskName();
        final Object other$taskName = other.getTaskName();
        if (this$taskName == null ? other$taskName != null : !this$taskName.equals(other$taskName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyStageInstanceTaskSnapshot;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $instanceId = this.getInstanceId();
        result = result * PRIME + ($instanceId == null ? 43 : $instanceId.hashCode());
        final Object $instanceStageId = this.getInstanceStageId();
        result = result * PRIME + ($instanceStageId == null ? 43 : $instanceStageId.hashCode());
        final Object $refTaskId = this.getRefTaskId();
        result = result * PRIME + ($refTaskId == null ? 43 : $refTaskId.hashCode());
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
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $taskName = this.getTaskName();
        result = result * PRIME + ($taskName == null ? 43 : $taskName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyStageInstanceTaskSnapshot(id=" + this.getId() + ", shId=" + this.getShId() + ", instanceId=" + this.getInstanceId() + ", instanceStageId=" + this.getInstanceStageId() + ", refTaskId=" + this.getRefTaskId() + ", taskName=" + this.getTaskName() + ", formId=" + this.getFormId() + ", processTemplateId=" + this.getProcessTemplateId() + ", required=" + this.getRequired() + ", multiAble=" + this.getMultiAble() + ", submitCount=" + this.getSubmitCount() + ", status=" + this.getStatus() + ", sort=" + this.getSort() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
