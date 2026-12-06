package com.shy.db.vo;

/**
 * 会员视图「证书列表」详情里的一个展示字段（Task 4132）。
 * <p>
 * 只回传展示所需的字段名、类型与答案文案；裁剪与脱敏都已在服务端完成，前端零映射。
 */
public class MemberViewCertFieldVo {
    private String fieldName;
    private String paramType;
    private String answer;

    public MemberViewCertFieldVo() {
    }

    public String getFieldName() {
        return this.fieldName;
    }

    public String getParamType() {
        return this.paramType;
    }

    public String getAnswer() {
        return this.answer;
    }

    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    public void setParamType(final String paramType) {
        this.paramType = paramType;
    }

    public void setAnswer(final String answer) {
        this.answer = answer;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberViewCertFieldVo)) return false;
        final MemberViewCertFieldVo other = (MemberViewCertFieldVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$fieldName = this.getFieldName();
        final Object other$fieldName = other.getFieldName();
        if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
        final Object this$paramType = this.getParamType();
        final Object other$paramType = other.getParamType();
        if (this$paramType == null ? other$paramType != null : !this$paramType.equals(other$paramType)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberViewCertFieldVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $fieldName = this.getFieldName();
        result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
        final Object $paramType = this.getParamType();
        result = result * PRIME + ($paramType == null ? 43 : $paramType.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberViewCertFieldVo(fieldName=" + this.getFieldName() + ", paramType=" + this.getParamType() + ", answer=" + this.getAnswer() + ")";
    }
}
