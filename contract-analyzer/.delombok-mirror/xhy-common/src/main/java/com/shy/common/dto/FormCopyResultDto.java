package com.shy.common.dto;

import java.io.Serializable;
import java.util.Map;

/**
 * 表单复制结果
 */
public class FormCopyResultDto implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 新表单id
     */
    private Long formId;
    /**
     * 旧表单页id -> 新表单页id
     */
    private Map<Long, Long> pageIdMap;
    /**
     * 旧字段占位符id -> 新字段id
     */
    private Map<Long, Long> fieldIdMap;

    public FormCopyResultDto() {
    }

    /**
     * 新表单id
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 旧表单页id -> 新表单页id
     */
    public Map<Long, Long> getPageIdMap() {
        return this.pageIdMap;
    }

    /**
     * 旧字段占位符id -> 新字段id
     */
    public Map<Long, Long> getFieldIdMap() {
        return this.fieldIdMap;
    }

    /**
     * 新表单id
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 旧表单页id -> 新表单页id
     */
    public void setPageIdMap(final Map<Long, Long> pageIdMap) {
        this.pageIdMap = pageIdMap;
    }

    /**
     * 旧字段占位符id -> 新字段id
     */
    public void setFieldIdMap(final Map<Long, Long> fieldIdMap) {
        this.fieldIdMap = fieldIdMap;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormCopyResultDto)) return false;
        final FormCopyResultDto other = (FormCopyResultDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$pageIdMap = this.getPageIdMap();
        final Object other$pageIdMap = other.getPageIdMap();
        if (this$pageIdMap == null ? other$pageIdMap != null : !this$pageIdMap.equals(other$pageIdMap)) return false;
        final Object this$fieldIdMap = this.getFieldIdMap();
        final Object other$fieldIdMap = other.getFieldIdMap();
        if (this$fieldIdMap == null ? other$fieldIdMap != null : !this$fieldIdMap.equals(other$fieldIdMap)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormCopyResultDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $pageIdMap = this.getPageIdMap();
        result = result * PRIME + ($pageIdMap == null ? 43 : $pageIdMap.hashCode());
        final Object $fieldIdMap = this.getFieldIdMap();
        result = result * PRIME + ($fieldIdMap == null ? 43 : $fieldIdMap.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormCopyResultDto(formId=" + this.getFormId() + ", pageIdMap=" + this.getPageIdMap() + ", fieldIdMap=" + this.getFieldIdMap() + ")";
    }
}
