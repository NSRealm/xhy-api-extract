package com.info.bo;

/**
 * @author lxl
 * @Description
 * @createTime 2025年09月18日 10:51:00
 */
public class InfoSetVo {
    private String filedName;
    private Integer filedType;
    private String paramType;
    private Integer sortOrder;
    private String answer;
    private Long fieldId;

    public InfoSetVo() {
    }

    public String getFiledName() {
        return this.filedName;
    }

    public Integer getFiledType() {
        return this.filedType;
    }

    public String getParamType() {
        return this.paramType;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public String getAnswer() {
        return this.answer;
    }

    public Long getFieldId() {
        return this.fieldId;
    }

    public void setFiledName(final String filedName) {
        this.filedName = filedName;
    }

    public void setFiledType(final Integer filedType) {
        this.filedType = filedType;
    }

    public void setParamType(final String paramType) {
        this.paramType = paramType;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setAnswer(final String answer) {
        this.answer = answer;
    }

    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof InfoSetVo)) return false;
        final InfoSetVo other = (InfoSetVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$filedType = this.getFiledType();
        final Object other$filedType = other.getFiledType();
        if (this$filedType == null ? other$filedType != null : !this$filedType.equals(other$filedType)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$filedName = this.getFiledName();
        final Object other$filedName = other.getFiledName();
        if (this$filedName == null ? other$filedName != null : !this$filedName.equals(other$filedName)) return false;
        final Object this$paramType = this.getParamType();
        final Object other$paramType = other.getParamType();
        if (this$paramType == null ? other$paramType != null : !this$paramType.equals(other$paramType)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof InfoSetVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $filedType = this.getFiledType();
        result = result * PRIME + ($filedType == null ? 43 : $filedType.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $filedName = this.getFiledName();
        result = result * PRIME + ($filedName == null ? 43 : $filedName.hashCode());
        final Object $paramType = this.getParamType();
        result = result * PRIME + ($paramType == null ? 43 : $paramType.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "InfoSetVo(filedName=" + this.getFiledName() + ", filedType=" + this.getFiledType() + ", paramType=" + this.getParamType() + ", sortOrder=" + this.getSortOrder() + ", answer=" + this.getAnswer() + ", fieldId=" + this.getFieldId() + ")";
    }
}
