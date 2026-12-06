package com.shy.common.dto.export;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 申报按类型分页的导出上下文。
 * <p>
 * 类型分页下答案存在子页字段id上，而列结构由父页字段决定，故导出需要两部分信息：
 * 一是「父页字段id -> 申报类型id -> 子页字段id」的取数映射，二是父页没有、只存在于
 * 子页的独有字段（需要补成额外列，否则永远导不出）。
 *
 * @author
 * @since 2026-02
 */
public class TypePageExportContextBo {
    /**
     * 原页字段id -> (申报类型id -> 子页字段id)
     */
    private Map<Long, Map<Long, Long>> typePageFieldIdMap = Collections.emptyMap();
    /**
     * 父页id -> 该父页下各类型子页的独有字段（列追加在父页现有列之后，不参与上方映射）
     */
    private Map<Long, List<TypePageExtraFieldDto>> typePageExtraFields = Collections.emptyMap();

    public TypePageExportContextBo() {
    }

    /**
     * 原页字段id -> (申报类型id -> 子页字段id)
     */
    public Map<Long, Map<Long, Long>> getTypePageFieldIdMap() {
        return this.typePageFieldIdMap;
    }

    /**
     * 父页id -> 该父页下各类型子页的独有字段（列追加在父页现有列之后，不参与上方映射）
     */
    public Map<Long, List<TypePageExtraFieldDto>> getTypePageExtraFields() {
        return this.typePageExtraFields;
    }

    /**
     * 原页字段id -> (申报类型id -> 子页字段id)
     */
    public void setTypePageFieldIdMap(final Map<Long, Map<Long, Long>> typePageFieldIdMap) {
        this.typePageFieldIdMap = typePageFieldIdMap;
    }

    /**
     * 父页id -> 该父页下各类型子页的独有字段（列追加在父页现有列之后，不参与上方映射）
     */
    public void setTypePageExtraFields(final Map<Long, List<TypePageExtraFieldDto>> typePageExtraFields) {
        this.typePageExtraFields = typePageExtraFields;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TypePageExportContextBo)) return false;
        final TypePageExportContextBo other = (TypePageExportContextBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$typePageFieldIdMap = this.getTypePageFieldIdMap();
        final Object other$typePageFieldIdMap = other.getTypePageFieldIdMap();
        if (this$typePageFieldIdMap == null ? other$typePageFieldIdMap != null : !this$typePageFieldIdMap.equals(other$typePageFieldIdMap)) return false;
        final Object this$typePageExtraFields = this.getTypePageExtraFields();
        final Object other$typePageExtraFields = other.getTypePageExtraFields();
        if (this$typePageExtraFields == null ? other$typePageExtraFields != null : !this$typePageExtraFields.equals(other$typePageExtraFields)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TypePageExportContextBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $typePageFieldIdMap = this.getTypePageFieldIdMap();
        result = result * PRIME + ($typePageFieldIdMap == null ? 43 : $typePageFieldIdMap.hashCode());
        final Object $typePageExtraFields = this.getTypePageExtraFields();
        result = result * PRIME + ($typePageExtraFields == null ? 43 : $typePageExtraFields.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TypePageExportContextBo(typePageFieldIdMap=" + this.getTypePageFieldIdMap() + ", typePageExtraFields=" + this.getTypePageExtraFields() + ")";
    }
}
