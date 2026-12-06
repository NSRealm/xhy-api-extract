package com.shy.common.vo;

/**
 * 服务端计算后的字段答案（统计字段等）。
 */
public class CalculatedFieldVo {
    private Long fieldId;
    private String answer;

    public Long getFieldId() {
        return this.fieldId;
    }

    public String getAnswer() {
        return this.answer;
    }

    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    public void setAnswer(final String answer) {
        this.answer = answer;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CalculatedFieldVo)) return false;
        final CalculatedFieldVo other = (CalculatedFieldVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CalculatedFieldVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CalculatedFieldVo(fieldId=" + this.getFieldId() + ", answer=" + this.getAnswer() + ")";
    }

    public CalculatedFieldVo() {
    }

    public CalculatedFieldVo(final Long fieldId, final String answer) {
        this.fieldId = fieldId;
        this.answer = answer;
    }
}
