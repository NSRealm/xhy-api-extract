package com.shy.superAdmin.xinchacha.dto;

import java.util.List;

public class XinChaChaPageData<T> {
    private Integer pageNum;
    private Integer pageSize;
    private Integer total;
    private Integer totalPages;
    private Boolean hasNext;
    private Boolean hasPrevious;
    private List<T> records;

    public XinChaChaPageData() {
    }

    public Integer getPageNum() {
        return this.pageNum;
    }

    public Integer getPageSize() {
        return this.pageSize;
    }

    public Integer getTotal() {
        return this.total;
    }

    public Integer getTotalPages() {
        return this.totalPages;
    }

    public Boolean getHasNext() {
        return this.hasNext;
    }

    public Boolean getHasPrevious() {
        return this.hasPrevious;
    }

    public List<T> getRecords() {
        return this.records;
    }

    public void setPageNum(final Integer pageNum) {
        this.pageNum = pageNum;
    }

    public void setPageSize(final Integer pageSize) {
        this.pageSize = pageSize;
    }

    public void setTotal(final Integer total) {
        this.total = total;
    }

    public void setTotalPages(final Integer totalPages) {
        this.totalPages = totalPages;
    }

    public void setHasNext(final Boolean hasNext) {
        this.hasNext = hasNext;
    }

    public void setHasPrevious(final Boolean hasPrevious) {
        this.hasPrevious = hasPrevious;
    }

    public void setRecords(final List<T> records) {
        this.records = records;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XinChaChaPageData)) return false;
        final XinChaChaPageData<?> other = (XinChaChaPageData<?>) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$pageNum = this.getPageNum();
        final Object other$pageNum = other.getPageNum();
        if (this$pageNum == null ? other$pageNum != null : !this$pageNum.equals(other$pageNum)) return false;
        final Object this$pageSize = this.getPageSize();
        final Object other$pageSize = other.getPageSize();
        if (this$pageSize == null ? other$pageSize != null : !this$pageSize.equals(other$pageSize)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$totalPages = this.getTotalPages();
        final Object other$totalPages = other.getTotalPages();
        if (this$totalPages == null ? other$totalPages != null : !this$totalPages.equals(other$totalPages)) return false;
        final Object this$hasNext = this.getHasNext();
        final Object other$hasNext = other.getHasNext();
        if (this$hasNext == null ? other$hasNext != null : !this$hasNext.equals(other$hasNext)) return false;
        final Object this$hasPrevious = this.getHasPrevious();
        final Object other$hasPrevious = other.getHasPrevious();
        if (this$hasPrevious == null ? other$hasPrevious != null : !this$hasPrevious.equals(other$hasPrevious)) return false;
        final Object this$records = this.getRecords();
        final Object other$records = other.getRecords();
        if (this$records == null ? other$records != null : !this$records.equals(other$records)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XinChaChaPageData;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $pageNum = this.getPageNum();
        result = result * PRIME + ($pageNum == null ? 43 : $pageNum.hashCode());
        final Object $pageSize = this.getPageSize();
        result = result * PRIME + ($pageSize == null ? 43 : $pageSize.hashCode());
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $totalPages = this.getTotalPages();
        result = result * PRIME + ($totalPages == null ? 43 : $totalPages.hashCode());
        final Object $hasNext = this.getHasNext();
        result = result * PRIME + ($hasNext == null ? 43 : $hasNext.hashCode());
        final Object $hasPrevious = this.getHasPrevious();
        result = result * PRIME + ($hasPrevious == null ? 43 : $hasPrevious.hashCode());
        final Object $records = this.getRecords();
        result = result * PRIME + ($records == null ? 43 : $records.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XinChaChaPageData(pageNum=" + this.getPageNum() + ", pageSize=" + this.getPageSize() + ", total=" + this.getTotal() + ", totalPages=" + this.getTotalPages() + ", hasNext=" + this.getHasNext() + ", hasPrevious=" + this.getHasPrevious() + ", records=" + this.getRecords() + ")";
    }
}
