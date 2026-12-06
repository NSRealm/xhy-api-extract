package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 通用阶段任务-任务定义（xhy_stage_task）：一个阶段下多条任务。
 * form_id 指向该任务专属表单（xhy_form.use_to=1，随任务创建时自动生成、随任务删除一起软删）；
 * process_template_id 非空表示流程任务（本期只预留列，不实现提交），为空表示"提交表单"式无流程任务。
 */
@Table(name = "`xhy_stage_task`")
public class XhyStageTask implements Serializable {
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
     * 阶段id（xhy_stage.id）
     */
    @Column(name = "`stage_id`")
    private Long stageId;
    /**
     * 任务名称（即表单标题）
     */
    @Column(name = "`task_name`")
    private String taskName;
    /**
     * 任务表单id（xhy_form.id）：新建任务时自动创建的任务专属表单，use_to=1
     */
    @Column(name = "`form_id`")
    private Long formId;
    /**
     * 流程模板id：非空=流程任务（本期预留不实现），为空=无流程任务
     */
    @Column(name = "`process_template_id`")
    private Long processTemplateId;
    /**
     * 是否必填：1必填（未确认会阻断正常推进）0选填
     */
    @Column(name = "`required`")
    private Boolean required;
    /**
     * 是否可提交多份（同一任务分多次提交）
     */
    @Column(name = "`multi_able`")
    private Boolean multiAble;
    /**
     * 排序号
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

    public XhyStageTask() {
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
     * 阶段id（xhy_stage.id）
     */
    public Long getStageId() {
        return this.stageId;
    }

    /**
     * 任务名称（即表单标题）
     */
    public String getTaskName() {
        return this.taskName;
    }

    /**
     * 任务表单id（xhy_form.id）：新建任务时自动创建的任务专属表单，use_to=1
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 流程模板id：非空=流程任务（本期预留不实现），为空=无流程任务
     */
    public Long getProcessTemplateId() {
        return this.processTemplateId;
    }

    /**
     * 是否必填：1必填（未确认会阻断正常推进）0选填
     */
    public Boolean getRequired() {
        return this.required;
    }

    /**
     * 是否可提交多份（同一任务分多次提交）
     */
    public Boolean getMultiAble() {
        return this.multiAble;
    }

    /**
     * 排序号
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
     * 阶段id（xhy_stage.id）
     */
    public void setStageId(final Long stageId) {
        this.stageId = stageId;
    }

    /**
     * 任务名称（即表单标题）
     */
    public void setTaskName(final String taskName) {
        this.taskName = taskName;
    }

    /**
     * 任务表单id（xhy_form.id）：新建任务时自动创建的任务专属表单，use_to=1
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 流程模板id：非空=流程任务（本期预留不实现），为空=无流程任务
     */
    public void setProcessTemplateId(final Long processTemplateId) {
        this.processTemplateId = processTemplateId;
    }

    /**
     * 是否必填：1必填（未确认会阻断正常推进）0选填
     */
    public void setRequired(final Boolean required) {
        this.required = required;
    }

    /**
     * 是否可提交多份（同一任务分多次提交）
     */
    public void setMultiAble(final Boolean multiAble) {
        this.multiAble = multiAble;
    }

    /**
     * 排序号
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
        if (!(o instanceof XhyStageTask)) return false;
        final XhyStageTask other = (XhyStageTask) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$stageId = this.getStageId();
        final Object other$stageId = other.getStageId();
        if (this$stageId == null ? other$stageId != null : !this$stageId.equals(other$stageId)) return false;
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
        return other instanceof XhyStageTask;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $stageId = this.getStageId();
        result = result * PRIME + ($stageId == null ? 43 : $stageId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $processTemplateId = this.getProcessTemplateId();
        result = result * PRIME + ($processTemplateId == null ? 43 : $processTemplateId.hashCode());
        final Object $required = this.getRequired();
        result = result * PRIME + ($required == null ? 43 : $required.hashCode());
        final Object $multiAble = this.getMultiAble();
        result = result * PRIME + ($multiAble == null ? 43 : $multiAble.hashCode());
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
        return "XhyStageTask(id=" + this.getId() + ", shId=" + this.getShId() + ", stageId=" + this.getStageId() + ", taskName=" + this.getTaskName() + ", formId=" + this.getFormId() + ", processTemplateId=" + this.getProcessTemplateId() + ", required=" + this.getRequired() + ", multiAble=" + this.getMultiAble() + ", sort=" + this.getSort() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
