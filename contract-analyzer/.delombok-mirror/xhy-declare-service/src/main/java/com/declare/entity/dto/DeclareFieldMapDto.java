package com.declare.entity.dto;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 申报表单字段映射
 */
public class DeclareFieldMapDto implements Serializable {
    @NotNull(message = "fieldId不能为空")
    private Long fieldId;
    /**
     * 业务属性，空字符串表示清除
     */
    private String fieldProperty;
    /**
     * 字段池字段 id，-1 或不传表示不绑定字段池
     */
    private Long refId;

    public DeclareFieldMapDto() {
    }

    public Long getFieldId() {
        return this.fieldId;
    }

    /**
     * 业务属性，空字符串表示清除
     */
    public String getFieldProperty() {
        return this.fieldProperty;
    }

    /**
     * 字段池字段 id，-1 或不传表示不绑定字段池
     */
    public Long getRefId() {
        return this.refId;
    }

    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    /**
     * 业务属性，空字符串表示清除
     */
    public void setFieldProperty(final String fieldProperty) {
        this.fieldProperty = fieldProperty;
    }

    /**
     * 字段池字段 id，-1 或不传表示不绑定字段池
     */
    public void setRefId(final Long refId) {
        this.refId = refId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareFieldMapDto)) return false;
        final DeclareFieldMapDto other = (DeclareFieldMapDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$refId = this.getRefId();
        final Object other$refId = other.getRefId();
        if (this$refId == null ? other$refId != null : !this$refId.equals(other$refId)) return false;
        final Object this$fieldProperty = this.getFieldProperty();
        final Object other$fieldProperty = other.getFieldProperty();
        if (this$fieldProperty == null ? other$fieldProperty != null : !this$fieldProperty.equals(other$fieldProperty)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareFieldMapDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $refId = this.getRefId();
        result = result * PRIME + ($refId == null ? 43 : $refId.hashCode());
        final Object $fieldProperty = this.getFieldProperty();
        result = result * PRIME + ($fieldProperty == null ? 43 : $fieldProperty.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareFieldMapDto(fieldId=" + this.getFieldId() + ", fieldProperty=" + this.getFieldProperty() + ", refId=" + this.getRefId() + ")";
    }
}
