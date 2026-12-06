package com.shy.common.dto;

import java.util.List;

/**
 * @author lxl
 * @Description 传输大量id
 * @createTime 2025年05月14日 19:40:00
 */
public class BigIdsDto {
    private List<Long> fieldIds;

    public List<Long> getFieldIds() {
        return this.fieldIds;
    }

    public void setFieldIds(final List<Long> fieldIds) {
        this.fieldIds = fieldIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BigIdsDto)) return false;
        final BigIdsDto other = (BigIdsDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$fieldIds = this.getFieldIds();
        final Object other$fieldIds = other.getFieldIds();
        if (this$fieldIds == null ? other$fieldIds != null : !this$fieldIds.equals(other$fieldIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BigIdsDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $fieldIds = this.getFieldIds();
        result = result * PRIME + ($fieldIds == null ? 43 : $fieldIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BigIdsDto(fieldIds=" + this.getFieldIds() + ")";
    }

    public BigIdsDto() {
    }

    public BigIdsDto(final List<Long> fieldIds) {
        this.fieldIds = fieldIds;
    }
}
