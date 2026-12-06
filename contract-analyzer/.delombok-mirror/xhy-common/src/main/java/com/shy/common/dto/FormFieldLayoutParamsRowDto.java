package com.shy.common.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 表单字段排版扁平一行：与 Console 全表保存时的 paramsList 单项一致，字段 id 用字符串避免 JS 大整数精度丢失。
 */
public class FormFieldLayoutParamsRowDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "formId不能为空")
    private Long formId;
    @NotNull(message = "pageId不能为空")
    private Long pageId;
    @NotBlank(message = "id不能为空")
    private String id;
    @NotNull(message = "sortOrder不能为空")
    @Min(value = 1, message = "sortOrder须大于等于1")
    private Integer sortOrder;
    /**
     * 写入 {@code xhy_form_field.width}：3–100 为排版百分比；1、2 为库内历史约定。
     */
    @NotNull(message = "width不能为空")
    private Integer width;

    public FormFieldLayoutParamsRowDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public Long getPageId() {
        return this.pageId;
    }

    public String getId() {
        return this.id;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 写入 {@code xhy_form_field.width}：3–100 为排版百分比；1、2 为库内历史约定。
     */
    public Integer getWidth() {
        return this.width;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setPageId(final Long pageId) {
        this.pageId = pageId;
    }

    public void setId(final String id) {
        this.id = id;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 写入 {@code xhy_form_field.width}：3–100 为排版百分比；1、2 为库内历史约定。
     */
    public void setWidth(final Integer width) {
        this.width = width;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormFieldLayoutParamsRowDto)) return false;
        final FormFieldLayoutParamsRowDto other = (FormFieldLayoutParamsRowDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$pageId = this.getPageId();
        final Object other$pageId = other.getPageId();
        if (this$pageId == null ? other$pageId != null : !this$pageId.equals(other$pageId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$width = this.getWidth();
        final Object other$width = other.getWidth();
        if (this$width == null ? other$width != null : !this$width.equals(other$width)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormFieldLayoutParamsRowDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $pageId = this.getPageId();
        result = result * PRIME + ($pageId == null ? 43 : $pageId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $width = this.getWidth();
        result = result * PRIME + ($width == null ? 43 : $width.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormFieldLayoutParamsRowDto(shId=" + this.getShId() + ", formId=" + this.getFormId() + ", pageId=" + this.getPageId() + ", id=" + this.getId() + ", sortOrder=" + this.getSortOrder() + ", width=" + this.getWidth() + ")";
    }
}
