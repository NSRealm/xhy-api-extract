package com.shy.common.process;

import com.shy.common.process.enums.ProcessUserTypeEnum;
import java.util.List;

public class CascaderBo {
    private String label;
    private String value;
    private String type;
    private Boolean isExpert;
    /**
     * 机构任职选项的职务 id（叶子节点才有；分支机构任职与理事会任职都走这个字段）。
     * 前端据此组装 approvers.id —— 后端把它存进 operate_user_id。
     */
    private Long jobId;
    /**
     * 是否禁止选中。级联开了 checkStrictly 后每层都能点，
     * 中间层（分支机构 / 任职）置 true，保证只能选到具体职务或管理员。
     */
    private Boolean disabled;
    private List<CascaderBo> children;

    public static CascaderBo createApplyUser() {
        CascaderBo applyUser = new CascaderBo();
        applyUser.setType(ProcessUserTypeEnum.APPLY_USER.getType());
        applyUser.setLabel(ProcessUserTypeEnum.APPLY_USER.getDesc());
        applyUser.setValue("0");
        return applyUser;
    }

    public CascaderBo() {
    }

    public String getLabel() {
        return this.label;
    }

    public String getValue() {
        return this.value;
    }

    public String getType() {
        return this.type;
    }

    public Boolean getIsExpert() {
        return this.isExpert;
    }

    /**
     * 机构任职选项的职务 id（叶子节点才有；分支机构任职与理事会任职都走这个字段）。
     * 前端据此组装 approvers.id —— 后端把它存进 operate_user_id。
     */
    public Long getJobId() {
        return this.jobId;
    }

    /**
     * 是否禁止选中。级联开了 checkStrictly 后每层都能点，
     * 中间层（分支机构 / 任职）置 true，保证只能选到具体职务或管理员。
     */
    public Boolean getDisabled() {
        return this.disabled;
    }

    public List<CascaderBo> getChildren() {
        return this.children;
    }

    public void setLabel(final String label) {
        this.label = label;
    }

    public void setValue(final String value) {
        this.value = value;
    }

    public void setType(final String type) {
        this.type = type;
    }

    public void setIsExpert(final Boolean isExpert) {
        this.isExpert = isExpert;
    }

    /**
     * 机构任职选项的职务 id（叶子节点才有；分支机构任职与理事会任职都走这个字段）。
     * 前端据此组装 approvers.id —— 后端把它存进 operate_user_id。
     */
    public void setJobId(final Long jobId) {
        this.jobId = jobId;
    }

    /**
     * 是否禁止选中。级联开了 checkStrictly 后每层都能点，
     * 中间层（分支机构 / 任职）置 true，保证只能选到具体职务或管理员。
     */
    public void setDisabled(final Boolean disabled) {
        this.disabled = disabled;
    }

    public void setChildren(final List<CascaderBo> children) {
        this.children = children;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CascaderBo)) return false;
        final CascaderBo other = (CascaderBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$isExpert = this.getIsExpert();
        final Object other$isExpert = other.getIsExpert();
        if (this$isExpert == null ? other$isExpert != null : !this$isExpert.equals(other$isExpert)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$disabled = this.getDisabled();
        final Object other$disabled = other.getDisabled();
        if (this$disabled == null ? other$disabled != null : !this$disabled.equals(other$disabled)) return false;
        final Object this$label = this.getLabel();
        final Object other$label = other.getLabel();
        if (this$label == null ? other$label != null : !this$label.equals(other$label)) return false;
        final Object this$value = this.getValue();
        final Object other$value = other.getValue();
        if (this$value == null ? other$value != null : !this$value.equals(other$value)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$children = this.getChildren();
        final Object other$children = other.getChildren();
        if (this$children == null ? other$children != null : !this$children.equals(other$children)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CascaderBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $isExpert = this.getIsExpert();
        result = result * PRIME + ($isExpert == null ? 43 : $isExpert.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $disabled = this.getDisabled();
        result = result * PRIME + ($disabled == null ? 43 : $disabled.hashCode());
        final Object $label = this.getLabel();
        result = result * PRIME + ($label == null ? 43 : $label.hashCode());
        final Object $value = this.getValue();
        result = result * PRIME + ($value == null ? 43 : $value.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $children = this.getChildren();
        result = result * PRIME + ($children == null ? 43 : $children.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CascaderBo(label=" + this.getLabel() + ", value=" + this.getValue() + ", type=" + this.getType() + ", isExpert=" + this.getIsExpert() + ", jobId=" + this.getJobId() + ", disabled=" + this.getDisabled() + ", children=" + this.getChildren() + ")";
    }
}
