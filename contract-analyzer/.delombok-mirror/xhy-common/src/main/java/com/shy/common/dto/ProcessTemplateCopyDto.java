package com.shy.common.dto;

import java.util.HashMap;
import java.util.Map;

/**
 * 复制流程时，关联业务表单已经生成的新字段/页映射。
 */
public class ProcessTemplateCopyDto {
    private Integer shId;
    private Integer templateId;
    private Map<Long, Long> fieldIdMap = new HashMap<>();
    private Map<Long, Long> pageIdMap = new HashMap<>();

    public ProcessTemplateCopyDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getTemplateId() {
        return this.templateId;
    }

    public Map<Long, Long> getFieldIdMap() {
        return this.fieldIdMap;
    }

    public Map<Long, Long> getPageIdMap() {
        return this.pageIdMap;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setTemplateId(final Integer templateId) {
        this.templateId = templateId;
    }

    public void setFieldIdMap(final Map<Long, Long> fieldIdMap) {
        this.fieldIdMap = fieldIdMap;
    }

    public void setPageIdMap(final Map<Long, Long> pageIdMap) {
        this.pageIdMap = pageIdMap;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessTemplateCopyDto)) return false;
        final ProcessTemplateCopyDto other = (ProcessTemplateCopyDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$templateId = this.getTemplateId();
        final Object other$templateId = other.getTemplateId();
        if (this$templateId == null ? other$templateId != null : !this$templateId.equals(other$templateId)) return false;
        final Object this$fieldIdMap = this.getFieldIdMap();
        final Object other$fieldIdMap = other.getFieldIdMap();
        if (this$fieldIdMap == null ? other$fieldIdMap != null : !this$fieldIdMap.equals(other$fieldIdMap)) return false;
        final Object this$pageIdMap = this.getPageIdMap();
        final Object other$pageIdMap = other.getPageIdMap();
        if (this$pageIdMap == null ? other$pageIdMap != null : !this$pageIdMap.equals(other$pageIdMap)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessTemplateCopyDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $templateId = this.getTemplateId();
        result = result * PRIME + ($templateId == null ? 43 : $templateId.hashCode());
        final Object $fieldIdMap = this.getFieldIdMap();
        result = result * PRIME + ($fieldIdMap == null ? 43 : $fieldIdMap.hashCode());
        final Object $pageIdMap = this.getPageIdMap();
        result = result * PRIME + ($pageIdMap == null ? 43 : $pageIdMap.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessTemplateCopyDto(shId=" + this.getShId() + ", templateId=" + this.getTemplateId() + ", fieldIdMap=" + this.getFieldIdMap() + ", pageIdMap=" + this.getPageIdMap() + ")";
    }
}
