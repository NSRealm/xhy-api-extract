package com.shy.common.dto;

import java.util.List;

/**
 * @author lxl
 * @Description 字段分析dto
 * @createTime 2024年09月11日 17:20:00
 */
public class FieldStatDto {
    private Integer shId;
    private Long fieldId;
    private List<Long> recordIds;
    private Long formId;

    public FieldStatDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getFieldId() {
        return this.fieldId;
    }

    public List<Long> getRecordIds() {
        return this.recordIds;
    }

    public Long getFormId() {
        return this.formId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    public void setRecordIds(final List<Long> recordIds) {
        this.recordIds = recordIds;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FieldStatDto)) return false;
        final FieldStatDto other = (FieldStatDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$recordIds = this.getRecordIds();
        final Object other$recordIds = other.getRecordIds();
        if (this$recordIds == null ? other$recordIds != null : !this$recordIds.equals(other$recordIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FieldStatDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $recordIds = this.getRecordIds();
        result = result * PRIME + ($recordIds == null ? 43 : $recordIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FieldStatDto(shId=" + this.getShId() + ", fieldId=" + this.getFieldId() + ", recordIds=" + this.getRecordIds() + ", formId=" + this.getFormId() + ")";
    }
}
