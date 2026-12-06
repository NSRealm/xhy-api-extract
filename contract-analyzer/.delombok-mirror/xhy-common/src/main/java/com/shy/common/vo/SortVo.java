package com.shy.common.vo;

/**
 * @Description 统计类型
 */
public class SortVo {
    private String fieldId;
    private String orderBy;

    public SortVo() {
    }

    public String getFieldId() {
        return this.fieldId;
    }

    public String getOrderBy() {
        return this.orderBy;
    }

    public void setFieldId(final String fieldId) {
        this.fieldId = fieldId;
    }

    public void setOrderBy(final String orderBy) {
        this.orderBy = orderBy;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SortVo)) return false;
        final SortVo other = (SortVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$orderBy = this.getOrderBy();
        final Object other$orderBy = other.getOrderBy();
        if (this$orderBy == null ? other$orderBy != null : !this$orderBy.equals(other$orderBy)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SortVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $orderBy = this.getOrderBy();
        result = result * PRIME + ($orderBy == null ? 43 : $orderBy.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SortVo(fieldId=" + this.getFieldId() + ", orderBy=" + this.getOrderBy() + ")";
    }
}
