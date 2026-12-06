package com.shy.common.vo;

/**
 * @author lxl
 * @Description 表单答案通用jsonVO
 * @createTime 2023年11月28日 09:45:00
 */
public class AnswerVo {
    private Long fieldId;
    /**
     * 字段类型
     */
    private Integer fieldType;
    private String answer;

    public AnswerVo() {
    }

    public Long getFieldId() {
        return this.fieldId;
    }

    /**
     * 字段类型
     */
    public Integer getFieldType() {
        return this.fieldType;
    }

    public String getAnswer() {
        return this.answer;
    }

    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    /**
     * 字段类型
     */
    public void setFieldType(final Integer fieldType) {
        this.fieldType = fieldType;
    }

    public void setAnswer(final String answer) {
        this.answer = answer;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AnswerVo)) return false;
        final AnswerVo other = (AnswerVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$fieldType = this.getFieldType();
        final Object other$fieldType = other.getFieldType();
        if (this$fieldType == null ? other$fieldType != null : !this$fieldType.equals(other$fieldType)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AnswerVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $fieldType = this.getFieldType();
        result = result * PRIME + ($fieldType == null ? 43 : $fieldType.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AnswerVo(fieldId=" + this.getFieldId() + ", fieldType=" + this.getFieldType() + ", answer=" + this.getAnswer() + ")";
    }
}
