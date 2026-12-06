package com.shy.db.spi.form;

/**
 * 表单字段审核结果（跨域 SPI 传输）
 */
public class FormFieldAuditResult {
    private Long recordId;
    private Long fieldId;
    private Long answerId;
    private String newAnswerJson;
    /**
     * auditStatus == 1 时为 true
     */
    private boolean approved;

    public FormFieldAuditResult() {
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public Long getFieldId() {
        return this.fieldId;
    }

    public Long getAnswerId() {
        return this.answerId;
    }

    public String getNewAnswerJson() {
        return this.newAnswerJson;
    }

    /**
     * auditStatus == 1 时为 true
     */
    public boolean isApproved() {
        return this.approved;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    public void setAnswerId(final Long answerId) {
        this.answerId = answerId;
    }

    public void setNewAnswerJson(final String newAnswerJson) {
        this.newAnswerJson = newAnswerJson;
    }

    /**
     * auditStatus == 1 时为 true
     */
    public void setApproved(final boolean approved) {
        this.approved = approved;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormFieldAuditResult)) return false;
        final FormFieldAuditResult other = (FormFieldAuditResult) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isApproved() != other.isApproved()) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$answerId = this.getAnswerId();
        final Object other$answerId = other.getAnswerId();
        if (this$answerId == null ? other$answerId != null : !this$answerId.equals(other$answerId)) return false;
        final Object this$newAnswerJson = this.getNewAnswerJson();
        final Object other$newAnswerJson = other.getNewAnswerJson();
        if (this$newAnswerJson == null ? other$newAnswerJson != null : !this$newAnswerJson.equals(other$newAnswerJson)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormFieldAuditResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isApproved() ? 79 : 97);
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $answerId = this.getAnswerId();
        result = result * PRIME + ($answerId == null ? 43 : $answerId.hashCode());
        final Object $newAnswerJson = this.getNewAnswerJson();
        result = result * PRIME + ($newAnswerJson == null ? 43 : $newAnswerJson.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormFieldAuditResult(recordId=" + this.getRecordId() + ", fieldId=" + this.getFieldId() + ", answerId=" + this.getAnswerId() + ", newAnswerJson=" + this.getNewAnswerJson() + ", approved=" + this.isApproved() + ")";
    }
}
