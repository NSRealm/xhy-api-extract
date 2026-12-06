package com.shy.db.bo;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 任务配置整单保存入参（POST /admin/stage/save 的 stages[].tasks 元素）：
 * id 为空 = 新增任务（后端自动创建一张专属空表单并回填 formId）；id 非空 = 改名/改必填/改份数/排序。
 * 所属阶段由它在 stages[] 中的位置决定，故本 BO 不再带 stageId。
 */
public class StageTaskBo implements Serializable {
    /**
     * 任务定义id；为空表示新增任务
     */
    private Long id;
    /**
     * 任务名称（必填，同时作为新建表单的标题）
     */
    @NotBlank(message = "任务名称不能为空！")
    private String taskName;
    /**
     * 流程模板id：本期只预留，前端不传（传了即视为流程任务，提交时会被拦截）
     */
    private Long processTemplateId;
    /**
     * 是否必填（默认必填）
     */
    private Boolean required;
    /**
     * 是否可提交多份
     */
    private Boolean multiAble;
    /**
     * 排序号；为空时按入参顺序补全
     */
    private Integer sort;
    private static final long serialVersionUID = 1L;

    public StageTaskBo() {
    }

    /**
     * 任务定义id；为空表示新增任务
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 任务名称（必填，同时作为新建表单的标题）
     */
    public String getTaskName() {
        return this.taskName;
    }

    /**
     * 流程模板id：本期只预留，前端不传（传了即视为流程任务，提交时会被拦截）
     */
    public Long getProcessTemplateId() {
        return this.processTemplateId;
    }

    /**
     * 是否必填（默认必填）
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
     * 排序号；为空时按入参顺序补全
     */
    public Integer getSort() {
        return this.sort;
    }

    /**
     * 任务定义id；为空表示新增任务
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 任务名称（必填，同时作为新建表单的标题）
     */
    public void setTaskName(final String taskName) {
        this.taskName = taskName;
    }

    /**
     * 流程模板id：本期只预留，前端不传（传了即视为流程任务，提交时会被拦截）
     */
    public void setProcessTemplateId(final Long processTemplateId) {
        this.processTemplateId = processTemplateId;
    }

    /**
     * 是否必填（默认必填）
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
     * 排序号；为空时按入参顺序补全
     */
    public void setSort(final Integer sort) {
        this.sort = sort;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageTaskBo)) return false;
        final StageTaskBo other = (StageTaskBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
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
        final Object this$taskName = this.getTaskName();
        final Object other$taskName = other.getTaskName();
        if (this$taskName == null ? other$taskName != null : !this$taskName.equals(other$taskName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageTaskBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $processTemplateId = this.getProcessTemplateId();
        result = result * PRIME + ($processTemplateId == null ? 43 : $processTemplateId.hashCode());
        final Object $required = this.getRequired();
        result = result * PRIME + ($required == null ? 43 : $required.hashCode());
        final Object $multiAble = this.getMultiAble();
        result = result * PRIME + ($multiAble == null ? 43 : $multiAble.hashCode());
        final Object $sort = this.getSort();
        result = result * PRIME + ($sort == null ? 43 : $sort.hashCode());
        final Object $taskName = this.getTaskName();
        result = result * PRIME + ($taskName == null ? 43 : $taskName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageTaskBo(id=" + this.getId() + ", taskName=" + this.getTaskName() + ", processTemplateId=" + this.getProcessTemplateId() + ", required=" + this.getRequired() + ", multiAble=" + this.getMultiAble() + ", sort=" + this.getSort() + ")";
    }
}
