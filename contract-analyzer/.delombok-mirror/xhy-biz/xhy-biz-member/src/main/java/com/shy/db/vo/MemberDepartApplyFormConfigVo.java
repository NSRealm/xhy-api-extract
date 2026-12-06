package com.shy.db.vo;

/**
 * C 端退会申请表单配置。
 */
public class MemberDepartApplyFormConfigVo {
    private Integer memberType;
    private String typeName;
    private Long formId;
    private String docTemplate;
    private Boolean hasDocTemplate;

    public MemberDepartApplyFormConfigVo() {
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public String getTypeName() {
        return this.typeName;
    }

    public Long getFormId() {
        return this.formId;
    }

    public String getDocTemplate() {
        return this.docTemplate;
    }

    public Boolean getHasDocTemplate() {
        return this.hasDocTemplate;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setDocTemplate(final String docTemplate) {
        this.docTemplate = docTemplate;
    }

    public void setHasDocTemplate(final Boolean hasDocTemplate) {
        this.hasDocTemplate = hasDocTemplate;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberDepartApplyFormConfigVo)) return false;
        final MemberDepartApplyFormConfigVo other = (MemberDepartApplyFormConfigVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$hasDocTemplate = this.getHasDocTemplate();
        final Object other$hasDocTemplate = other.getHasDocTemplate();
        if (this$hasDocTemplate == null ? other$hasDocTemplate != null : !this$hasDocTemplate.equals(other$hasDocTemplate)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$docTemplate = this.getDocTemplate();
        final Object other$docTemplate = other.getDocTemplate();
        if (this$docTemplate == null ? other$docTemplate != null : !this$docTemplate.equals(other$docTemplate)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberDepartApplyFormConfigVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $hasDocTemplate = this.getHasDocTemplate();
        result = result * PRIME + ($hasDocTemplate == null ? 43 : $hasDocTemplate.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $docTemplate = this.getDocTemplate();
        result = result * PRIME + ($docTemplate == null ? 43 : $docTemplate.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberDepartApplyFormConfigVo(memberType=" + this.getMemberType() + ", typeName=" + this.getTypeName() + ", formId=" + this.getFormId() + ", docTemplate=" + this.getDocTemplate() + ", hasDocTemplate=" + this.getHasDocTemplate() + ")";
    }
}
