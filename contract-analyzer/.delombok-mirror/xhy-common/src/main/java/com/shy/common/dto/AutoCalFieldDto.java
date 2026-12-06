package com.shy.common.dto;

import com.shy.common.bo.FormFieldBo;
import java.util.List;

/**
 */
public class AutoCalFieldDto {
    /**
     * 协会id
     */
    private Integer shId;
    /**
     * 业务表单提交记录id
     */
    private Long recordId;
    private Long calForm;
    /**
     * 需要自动计算的字段
     */
    private List<FormFieldBo> fields;

    /**
     * 协会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 业务表单提交记录id
     */
    public Long getRecordId() {
        return this.recordId;
    }

    public Long getCalForm() {
        return this.calForm;
    }

    /**
     * 需要自动计算的字段
     */
    public List<FormFieldBo> getFields() {
        return this.fields;
    }

    /**
     * 协会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 业务表单提交记录id
     */
    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setCalForm(final Long calForm) {
        this.calForm = calForm;
    }

    /**
     * 需要自动计算的字段
     */
    public void setFields(final List<FormFieldBo> fields) {
        this.fields = fields;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AutoCalFieldDto)) return false;
        final AutoCalFieldDto other = (AutoCalFieldDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$calForm = this.getCalForm();
        final Object other$calForm = other.getCalForm();
        if (this$calForm == null ? other$calForm != null : !this$calForm.equals(other$calForm)) return false;
        final Object this$fields = this.getFields();
        final Object other$fields = other.getFields();
        if (this$fields == null ? other$fields != null : !this$fields.equals(other$fields)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AutoCalFieldDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $calForm = this.getCalForm();
        result = result * PRIME + ($calForm == null ? 43 : $calForm.hashCode());
        final Object $fields = this.getFields();
        result = result * PRIME + ($fields == null ? 43 : $fields.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AutoCalFieldDto(shId=" + this.getShId() + ", recordId=" + this.getRecordId() + ", calForm=" + this.getCalForm() + ", fields=" + this.getFields() + ")";
    }

    public AutoCalFieldDto() {
    }

    public AutoCalFieldDto(final Integer shId, final Long recordId, final Long calForm, final List<FormFieldBo> fields) {
        this.shId = shId;
        this.recordId = recordId;
        this.calForm = calForm;
        this.fields = fields;
    }
}
