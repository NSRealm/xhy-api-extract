package com.shy.common.vo;

import java.util.List;

public class EsInfoSetResultVo {
    private List<Long> ids;
    private Long totalCount;

    public EsInfoSetResultVo() {
    }

    public List<Long> getIds() {
        return this.ids;
    }

    public Long getTotalCount() {
        return this.totalCount;
    }

    public void setIds(final List<Long> ids) {
        this.ids = ids;
    }

    public void setTotalCount(final Long totalCount) {
        this.totalCount = totalCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof EsInfoSetResultVo)) return false;
        final EsInfoSetResultVo other = (EsInfoSetResultVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$totalCount = this.getTotalCount();
        final Object other$totalCount = other.getTotalCount();
        if (this$totalCount == null ? other$totalCount != null : !this$totalCount.equals(other$totalCount)) return false;
        final Object this$ids = this.getIds();
        final Object other$ids = other.getIds();
        if (this$ids == null ? other$ids != null : !this$ids.equals(other$ids)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof EsInfoSetResultVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $totalCount = this.getTotalCount();
        result = result * PRIME + ($totalCount == null ? 43 : $totalCount.hashCode());
        final Object $ids = this.getIds();
        result = result * PRIME + ($ids == null ? 43 : $ids.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "EsInfoSetResultVo(ids=" + this.getIds() + ", totalCount=" + this.getTotalCount() + ")";
    }
}
