package com.shy.db.bo;

/**
 * @author lxl
 * @Description 活动身份排序
 * @createTime 2023年07月20日 17:02:00
 */
public class ActivityTagSort {
    private Long tagId;
    private String tagName;
    private Integer tagSort;
    private Integer count;
    private Integer minSort;
    private Integer maxSort;

    public ActivityTagSort() {
    }

    public Long getTagId() {
        return this.tagId;
    }

    public String getTagName() {
        return this.tagName;
    }

    public Integer getTagSort() {
        return this.tagSort;
    }

    public Integer getCount() {
        return this.count;
    }

    public Integer getMinSort() {
        return this.minSort;
    }

    public Integer getMaxSort() {
        return this.maxSort;
    }

    public void setTagId(final Long tagId) {
        this.tagId = tagId;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    public void setTagSort(final Integer tagSort) {
        this.tagSort = tagSort;
    }

    public void setCount(final Integer count) {
        this.count = count;
    }

    public void setMinSort(final Integer minSort) {
        this.minSort = minSort;
    }

    public void setMaxSort(final Integer maxSort) {
        this.maxSort = maxSort;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityTagSort)) return false;
        final ActivityTagSort other = (ActivityTagSort) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$tagSort = this.getTagSort();
        final Object other$tagSort = other.getTagSort();
        if (this$tagSort == null ? other$tagSort != null : !this$tagSort.equals(other$tagSort)) return false;
        final Object this$count = this.getCount();
        final Object other$count = other.getCount();
        if (this$count == null ? other$count != null : !this$count.equals(other$count)) return false;
        final Object this$minSort = this.getMinSort();
        final Object other$minSort = other.getMinSort();
        if (this$minSort == null ? other$minSort != null : !this$minSort.equals(other$minSort)) return false;
        final Object this$maxSort = this.getMaxSort();
        final Object other$maxSort = other.getMaxSort();
        if (this$maxSort == null ? other$maxSort != null : !this$maxSort.equals(other$maxSort)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityTagSort;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $tagSort = this.getTagSort();
        result = result * PRIME + ($tagSort == null ? 43 : $tagSort.hashCode());
        final Object $count = this.getCount();
        result = result * PRIME + ($count == null ? 43 : $count.hashCode());
        final Object $minSort = this.getMinSort();
        result = result * PRIME + ($minSort == null ? 43 : $minSort.hashCode());
        final Object $maxSort = this.getMaxSort();
        result = result * PRIME + ($maxSort == null ? 43 : $maxSort.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityTagSort(tagId=" + this.getTagId() + ", tagName=" + this.getTagName() + ", tagSort=" + this.getTagSort() + ", count=" + this.getCount() + ", minSort=" + this.getMinSort() + ", maxSort=" + this.getMaxSort() + ")";
    }
}
