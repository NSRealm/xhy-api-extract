package com.shy.common.dto;

/**
 * 自动计算字段（{@code paramType=autoCalc}）引用其它表单字段的一项配置。
 * 与统计字段不同：统计仅汇总本子表单内数字框；自动计算依赖跨表单字段，具体运算由服务端实现。
 */
public class AutoCalcRefItem {
    /**
     * 被引用的表单 ID
     */
    private Long formId;
    /**
     * 被引用的字段 ID
     */
    private Long fieldId;
    /**
     * 计算公式
     */
    private String formula;

    /**
     * 被引用的表单 ID
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 被引用的字段 ID
     */
    public Long getFieldId() {
        return this.fieldId;
    }

    /**
     * 计算公式
     */
    public String getFormula() {
        return this.formula;
    }

    /**
     * 被引用的表单 ID
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 被引用的字段 ID
     */
    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    /**
     * 计算公式
     */
    public void setFormula(final String formula) {
        this.formula = formula;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AutoCalcRefItem)) return false;
        final AutoCalcRefItem other = (AutoCalcRefItem) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$formula = this.getFormula();
        final Object other$formula = other.getFormula();
        if (this$formula == null ? other$formula != null : !this$formula.equals(other$formula)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AutoCalcRefItem;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $formula = this.getFormula();
        result = result * PRIME + ($formula == null ? 43 : $formula.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AutoCalcRefItem(formId=" + this.getFormId() + ", fieldId=" + this.getFieldId() + ", formula=" + this.getFormula() + ")";
    }

    public AutoCalcRefItem() {
    }

    public AutoCalcRefItem(final Long formId, final Long fieldId, final String formula) {
        this.formId = formId;
        this.fieldId = fieldId;
        this.formula = formula;
    }
}
