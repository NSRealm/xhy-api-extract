package com.shy.common.dto.export;

import com.shy.common.bo.FormFieldBo;
import java.io.Serializable;

/**
 * 申报按类型分页导出的「子页独有字段」列。
 * <p>
 * 独有字段只存在于某个申报类型的子页里（父页没有同 uniqueKey 的字段），无法通过
 * 「父页字段id -> 子页字段id」映射导出，需要作为额外列追加到其父页现有列之后。
 * 该类经 FormExportDto 跨服务（xhy-declare-service -> xhy-api）传输，故放在 xhy-common。
 *
 * @author
 * @since 2026-02
 */
public class TypePageExtraFieldDto implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 所属的原表单页id：新增列追加到该父页现有列之后
     */
    private Long originPageId;
    /**
     * 归属的申报类型id：仅该类型的申报记录在本列取值，其他类型留空
     */
    private Long typeId;
    /**
     * 子页字段信息（字段id、字段名、字段类型等，供导出表头与取值复用）
     */
    private FormFieldBo field;

    public TypePageExtraFieldDto() {
    }

    /**
     * 所属的原表单页id：新增列追加到该父页现有列之后
     */
    public Long getOriginPageId() {
        return this.originPageId;
    }

    /**
     * 归属的申报类型id：仅该类型的申报记录在本列取值，其他类型留空
     */
    public Long getTypeId() {
        return this.typeId;
    }

    /**
     * 子页字段信息（字段id、字段名、字段类型等，供导出表头与取值复用）
     */
    public FormFieldBo getField() {
        return this.field;
    }

    /**
     * 所属的原表单页id：新增列追加到该父页现有列之后
     */
    public void setOriginPageId(final Long originPageId) {
        this.originPageId = originPageId;
    }

    /**
     * 归属的申报类型id：仅该类型的申报记录在本列取值，其他类型留空
     */
    public void setTypeId(final Long typeId) {
        this.typeId = typeId;
    }

    /**
     * 子页字段信息（字段id、字段名、字段类型等，供导出表头与取值复用）
     */
    public void setField(final FormFieldBo field) {
        this.field = field;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TypePageExtraFieldDto)) return false;
        final TypePageExtraFieldDto other = (TypePageExtraFieldDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$originPageId = this.getOriginPageId();
        final Object other$originPageId = other.getOriginPageId();
        if (this$originPageId == null ? other$originPageId != null : !this$originPageId.equals(other$originPageId)) return false;
        final Object this$typeId = this.getTypeId();
        final Object other$typeId = other.getTypeId();
        if (this$typeId == null ? other$typeId != null : !this$typeId.equals(other$typeId)) return false;
        final Object this$field = this.getField();
        final Object other$field = other.getField();
        if (this$field == null ? other$field != null : !this$field.equals(other$field)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TypePageExtraFieldDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $originPageId = this.getOriginPageId();
        result = result * PRIME + ($originPageId == null ? 43 : $originPageId.hashCode());
        final Object $typeId = this.getTypeId();
        result = result * PRIME + ($typeId == null ? 43 : $typeId.hashCode());
        final Object $field = this.getField();
        result = result * PRIME + ($field == null ? 43 : $field.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TypePageExtraFieldDto(originPageId=" + this.getOriginPageId() + ", typeId=" + this.getTypeId() + ", field=" + this.getField() + ")";
    }
}
