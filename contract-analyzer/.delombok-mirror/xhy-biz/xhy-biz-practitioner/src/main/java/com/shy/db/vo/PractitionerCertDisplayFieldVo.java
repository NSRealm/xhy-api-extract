package com.shy.db.vo;

/**
 * 从业资格证书展示字段。
 */
public class PractitionerCertDisplayFieldVo {
    private Long id;
    private String fieldName;
    private String answer;
    /**
     * 字段类型，用于前端区分图片、子表单等展示方式。
     */
    private String paramType;

    public PractitionerCertDisplayFieldVo() {
    }

    public Long getId() {
        return this.id;
    }

    public String getFieldName() {
        return this.fieldName;
    }

    public String getAnswer() {
        return this.answer;
    }

    /**
     * 字段类型，用于前端区分图片、子表单等展示方式。
     */
    public String getParamType() {
        return this.paramType;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    public void setAnswer(final String answer) {
        this.answer = answer;
    }

    /**
     * 字段类型，用于前端区分图片、子表单等展示方式。
     */
    public void setParamType(final String paramType) {
        this.paramType = paramType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PractitionerCertDisplayFieldVo)) return false;
        final PractitionerCertDisplayFieldVo other = (PractitionerCertDisplayFieldVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$fieldName = this.getFieldName();
        final Object other$fieldName = other.getFieldName();
        if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        final Object this$paramType = this.getParamType();
        final Object other$paramType = other.getParamType();
        if (this$paramType == null ? other$paramType != null : !this$paramType.equals(other$paramType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PractitionerCertDisplayFieldVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $fieldName = this.getFieldName();
        result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        final Object $paramType = this.getParamType();
        result = result * PRIME + ($paramType == null ? 43 : $paramType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PractitionerCertDisplayFieldVo(id=" + this.getId() + ", fieldName=" + this.getFieldName() + ", answer=" + this.getAnswer() + ", paramType=" + this.getParamType() + ")";
    }
}
