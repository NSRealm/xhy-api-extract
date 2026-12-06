package com.shy.db.dto;

import java.io.Serializable;

/**
 * 按分支机构统计数量
 */
public class BranchCountDto implements Serializable {
    private Integer branchId;
    private Integer count;

    public BranchCountDto() {
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public Integer getCount() {
        return this.count;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setCount(final Integer count) {
        this.count = count;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BranchCountDto)) return false;
        final BranchCountDto other = (BranchCountDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$count = this.getCount();
        final Object other$count = other.getCount();
        if (this$count == null ? other$count != null : !this$count.equals(other$count)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BranchCountDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $count = this.getCount();
        result = result * PRIME + ($count == null ? 43 : $count.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BranchCountDto(branchId=" + this.getBranchId() + ", count=" + this.getCount() + ")";
    }
}
