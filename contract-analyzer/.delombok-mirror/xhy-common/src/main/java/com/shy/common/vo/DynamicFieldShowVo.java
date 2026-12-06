package com.shy.common.vo;

import java.io.Serializable;

/**
 * 动态字段显示配置返回项，包含字段完整元数据，供前端直接渲染，
 * 避免前端再根据 fieldId 回查 form_field 或虚拟字段元数据。
 *
 * @author auto-gen
 */
public class DynamicFieldShowVo implements Serializable {
    /**
     * xhy_dynamic_field_show 记录 id，前端排序、删除、标记脱敏时使用
     */
    private Integer id;
    /**
     * 字段 id；若为表单字段则为 xhy_form_field.id，若为虚拟字段则为 StaticFieldPool 中的预留 id
     */
    private Long fieldId;
    /**
     * 字段名称，前端 tag 回显使用
     */
    private String fieldName;
    /**
     * 字段英文属性名
     */
    private String fieldProperty;
    /**
     * 字段参数类型，与 FormFieldTypeEnum.code 对应，如 imgUpload
     */
    private String paramType;
    /**
     * 排序值
     */
    private Integer sort;
    /**
     * 是否需要脱敏
     */
    private Boolean needCover;
    /**
     * 名录列表日期字段是否标识已过期
     */
    private Boolean markExpired;
    /**
     * 名录列表列宽(px)，空则前端按标题长度默认
     */
    private String columnWidth;
    /**
     * 是否系统内置虚拟字段（不在 xhy_form_field 表里），true 表示来自 StaticFieldPool
     */
    private Boolean fixed;
    private static final long serialVersionUID = 1L;

    public DynamicFieldShowVo() {
    }

    /**
     * xhy_dynamic_field_show 记录 id，前端排序、删除、标记脱敏时使用
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 字段 id；若为表单字段则为 xhy_form_field.id，若为虚拟字段则为 StaticFieldPool 中的预留 id
     */
    public Long getFieldId() {
        return this.fieldId;
    }

    /**
     * 字段名称，前端 tag 回显使用
     */
    public String getFieldName() {
        return this.fieldName;
    }

    /**
     * 字段英文属性名
     */
    public String getFieldProperty() {
        return this.fieldProperty;
    }

    /**
     * 字段参数类型，与 FormFieldTypeEnum.code 对应，如 imgUpload
     */
    public String getParamType() {
        return this.paramType;
    }

    /**
     * 排序值
     */
    public Integer getSort() {
        return this.sort;
    }

    /**
     * 是否需要脱敏
     */
    public Boolean getNeedCover() {
        return this.needCover;
    }

    /**
     * 名录列表日期字段是否标识已过期
     */
    public Boolean getMarkExpired() {
        return this.markExpired;
    }

    /**
     * 名录列表列宽(px)，空则前端按标题长度默认
     */
    public String getColumnWidth() {
        return this.columnWidth;
    }

    /**
     * 是否系统内置虚拟字段（不在 xhy_form_field 表里），true 表示来自 StaticFieldPool
     */
    public Boolean getFixed() {
        return this.fixed;
    }

    /**
     * xhy_dynamic_field_show 记录 id，前端排序、删除、标记脱敏时使用
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 字段 id；若为表单字段则为 xhy_form_field.id，若为虚拟字段则为 StaticFieldPool 中的预留 id
     */
    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    /**
     * 字段名称，前端 tag 回显使用
     */
    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    /**
     * 字段英文属性名
     */
    public void setFieldProperty(final String fieldProperty) {
        this.fieldProperty = fieldProperty;
    }

    /**
     * 字段参数类型，与 FormFieldTypeEnum.code 对应，如 imgUpload
     */
    public void setParamType(final String paramType) {
        this.paramType = paramType;
    }

    /**
     * 排序值
     */
    public void setSort(final Integer sort) {
        this.sort = sort;
    }

    /**
     * 是否需要脱敏
     */
    public void setNeedCover(final Boolean needCover) {
        this.needCover = needCover;
    }

    /**
     * 名录列表日期字段是否标识已过期
     */
    public void setMarkExpired(final Boolean markExpired) {
        this.markExpired = markExpired;
    }

    /**
     * 名录列表列宽(px)，空则前端按标题长度默认
     */
    public void setColumnWidth(final String columnWidth) {
        this.columnWidth = columnWidth;
    }

    /**
     * 是否系统内置虚拟字段（不在 xhy_form_field 表里），true 表示来自 StaticFieldPool
     */
    public void setFixed(final Boolean fixed) {
        this.fixed = fixed;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DynamicFieldShowVo)) return false;
        final DynamicFieldShowVo other = (DynamicFieldShowVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$sort = this.getSort();
        final Object other$sort = other.getSort();
        if (this$sort == null ? other$sort != null : !this$sort.equals(other$sort)) return false;
        final Object this$needCover = this.getNeedCover();
        final Object other$needCover = other.getNeedCover();
        if (this$needCover == null ? other$needCover != null : !this$needCover.equals(other$needCover)) return false;
        final Object this$markExpired = this.getMarkExpired();
        final Object other$markExpired = other.getMarkExpired();
        if (this$markExpired == null ? other$markExpired != null : !this$markExpired.equals(other$markExpired)) return false;
        final Object this$fixed = this.getFixed();
        final Object other$fixed = other.getFixed();
        if (this$fixed == null ? other$fixed != null : !this$fixed.equals(other$fixed)) return false;
        final Object this$fieldName = this.getFieldName();
        final Object other$fieldName = other.getFieldName();
        if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
        final Object this$fieldProperty = this.getFieldProperty();
        final Object other$fieldProperty = other.getFieldProperty();
        if (this$fieldProperty == null ? other$fieldProperty != null : !this$fieldProperty.equals(other$fieldProperty)) return false;
        final Object this$paramType = this.getParamType();
        final Object other$paramType = other.getParamType();
        if (this$paramType == null ? other$paramType != null : !this$paramType.equals(other$paramType)) return false;
        final Object this$columnWidth = this.getColumnWidth();
        final Object other$columnWidth = other.getColumnWidth();
        if (this$columnWidth == null ? other$columnWidth != null : !this$columnWidth.equals(other$columnWidth)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DynamicFieldShowVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $sort = this.getSort();
        result = result * PRIME + ($sort == null ? 43 : $sort.hashCode());
        final Object $needCover = this.getNeedCover();
        result = result * PRIME + ($needCover == null ? 43 : $needCover.hashCode());
        final Object $markExpired = this.getMarkExpired();
        result = result * PRIME + ($markExpired == null ? 43 : $markExpired.hashCode());
        final Object $fixed = this.getFixed();
        result = result * PRIME + ($fixed == null ? 43 : $fixed.hashCode());
        final Object $fieldName = this.getFieldName();
        result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
        final Object $fieldProperty = this.getFieldProperty();
        result = result * PRIME + ($fieldProperty == null ? 43 : $fieldProperty.hashCode());
        final Object $paramType = this.getParamType();
        result = result * PRIME + ($paramType == null ? 43 : $paramType.hashCode());
        final Object $columnWidth = this.getColumnWidth();
        result = result * PRIME + ($columnWidth == null ? 43 : $columnWidth.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DynamicFieldShowVo(id=" + this.getId() + ", fieldId=" + this.getFieldId() + ", fieldName=" + this.getFieldName() + ", fieldProperty=" + this.getFieldProperty() + ", paramType=" + this.getParamType() + ", sort=" + this.getSort() + ", needCover=" + this.getNeedCover() + ", markExpired=" + this.getMarkExpired() + ", columnWidth=" + this.getColumnWidth() + ", fixed=" + this.getFixed() + ")";
    }
}
