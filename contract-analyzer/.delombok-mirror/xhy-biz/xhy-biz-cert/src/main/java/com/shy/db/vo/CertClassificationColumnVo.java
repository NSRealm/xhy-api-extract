package com.shy.db.vo;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 证书分类查询的列定义（官网渲染用）。
 * <p>
 * 列由「分类级字段配置」决定；分类下每个证书模板的字段 id 不同，
 * 所以把"该列在各模板里的字段 id"一起下发（fieldIds），前端按行所属的 certId 取对应字段 id 的值。
 */
public class CertClassificationColumnVo {
    /**
     * 三层键：pool:{池字段id} / prop:{静态字段属性} / name:{字段名}
     */
    private String key;
    /**
     * 表头文案
     */
    private String label;
    /**
     * 字段类型（input/select/date/imgUpload/fileUpload 等）
     */
    private String paramType;
    /**
     * 列宽(px)，空则前端按标题长度默认
     */
    private String columnWidth;
    /**
     * 是否脱敏（前端不再二次处理，保留标记供展示提示）
     */
    private Boolean needCover;
    /**
     * 日期字段是否标识"已过期"
     */
    private Boolean markExpired;
    /**
     * 证书模板 id → 该模板里此字段的字段 id；某模板没有该字段则不包含该 key
     */
    private Map<Integer, Long> fieldIds = new LinkedHashMap<>();

    public CertClassificationColumnVo() {
    }

    /**
     * 三层键：pool:{池字段id} / prop:{静态字段属性} / name:{字段名}
     */
    public String getKey() {
        return this.key;
    }

    /**
     * 表头文案
     */
    public String getLabel() {
        return this.label;
    }

    /**
     * 字段类型（input/select/date/imgUpload/fileUpload 等）
     */
    public String getParamType() {
        return this.paramType;
    }

    /**
     * 列宽(px)，空则前端按标题长度默认
     */
    public String getColumnWidth() {
        return this.columnWidth;
    }

    /**
     * 是否脱敏（前端不再二次处理，保留标记供展示提示）
     */
    public Boolean getNeedCover() {
        return this.needCover;
    }

    /**
     * 日期字段是否标识"已过期"
     */
    public Boolean getMarkExpired() {
        return this.markExpired;
    }

    /**
     * 证书模板 id → 该模板里此字段的字段 id；某模板没有该字段则不包含该 key
     */
    public Map<Integer, Long> getFieldIds() {
        return this.fieldIds;
    }

    /**
     * 三层键：pool:{池字段id} / prop:{静态字段属性} / name:{字段名}
     */
    public void setKey(final String key) {
        this.key = key;
    }

    /**
     * 表头文案
     */
    public void setLabel(final String label) {
        this.label = label;
    }

    /**
     * 字段类型（input/select/date/imgUpload/fileUpload 等）
     */
    public void setParamType(final String paramType) {
        this.paramType = paramType;
    }

    /**
     * 列宽(px)，空则前端按标题长度默认
     */
    public void setColumnWidth(final String columnWidth) {
        this.columnWidth = columnWidth;
    }

    /**
     * 是否脱敏（前端不再二次处理，保留标记供展示提示）
     */
    public void setNeedCover(final Boolean needCover) {
        this.needCover = needCover;
    }

    /**
     * 日期字段是否标识"已过期"
     */
    public void setMarkExpired(final Boolean markExpired) {
        this.markExpired = markExpired;
    }

    /**
     * 证书模板 id → 该模板里此字段的字段 id；某模板没有该字段则不包含该 key
     */
    public void setFieldIds(final Map<Integer, Long> fieldIds) {
        this.fieldIds = fieldIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertClassificationColumnVo)) return false;
        final CertClassificationColumnVo other = (CertClassificationColumnVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$needCover = this.getNeedCover();
        final Object other$needCover = other.getNeedCover();
        if (this$needCover == null ? other$needCover != null : !this$needCover.equals(other$needCover)) return false;
        final Object this$markExpired = this.getMarkExpired();
        final Object other$markExpired = other.getMarkExpired();
        if (this$markExpired == null ? other$markExpired != null : !this$markExpired.equals(other$markExpired)) return false;
        final Object this$key = this.getKey();
        final Object other$key = other.getKey();
        if (this$key == null ? other$key != null : !this$key.equals(other$key)) return false;
        final Object this$label = this.getLabel();
        final Object other$label = other.getLabel();
        if (this$label == null ? other$label != null : !this$label.equals(other$label)) return false;
        final Object this$paramType = this.getParamType();
        final Object other$paramType = other.getParamType();
        if (this$paramType == null ? other$paramType != null : !this$paramType.equals(other$paramType)) return false;
        final Object this$columnWidth = this.getColumnWidth();
        final Object other$columnWidth = other.getColumnWidth();
        if (this$columnWidth == null ? other$columnWidth != null : !this$columnWidth.equals(other$columnWidth)) return false;
        final Object this$fieldIds = this.getFieldIds();
        final Object other$fieldIds = other.getFieldIds();
        if (this$fieldIds == null ? other$fieldIds != null : !this$fieldIds.equals(other$fieldIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertClassificationColumnVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $needCover = this.getNeedCover();
        result = result * PRIME + ($needCover == null ? 43 : $needCover.hashCode());
        final Object $markExpired = this.getMarkExpired();
        result = result * PRIME + ($markExpired == null ? 43 : $markExpired.hashCode());
        final Object $key = this.getKey();
        result = result * PRIME + ($key == null ? 43 : $key.hashCode());
        final Object $label = this.getLabel();
        result = result * PRIME + ($label == null ? 43 : $label.hashCode());
        final Object $paramType = this.getParamType();
        result = result * PRIME + ($paramType == null ? 43 : $paramType.hashCode());
        final Object $columnWidth = this.getColumnWidth();
        result = result * PRIME + ($columnWidth == null ? 43 : $columnWidth.hashCode());
        final Object $fieldIds = this.getFieldIds();
        result = result * PRIME + ($fieldIds == null ? 43 : $fieldIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertClassificationColumnVo(key=" + this.getKey() + ", label=" + this.getLabel() + ", paramType=" + this.getParamType() + ", columnWidth=" + this.getColumnWidth() + ", needCover=" + this.getNeedCover() + ", markExpired=" + this.getMarkExpired() + ", fieldIds=" + this.getFieldIds() + ")";
    }
}
