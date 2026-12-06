package com.shy.pcWeb.dto;

/**
 * @author lxl
 * @Description
 * @createTime 2023年08月21日 11:36:00
 */
public class ModuleSetting14 {
    // {"title": "风采", "hasMore": 1, "moreTag": "风采more", "categorySn": [[12]], "showPrimary": 1, "primaryFixed": 1}
    private String title;
    private Integer hasMore;
    private String moreTag;
    private Integer showPrimary;
    private Integer primaryFixed;
    private String categorySn;

    public ModuleSetting14() {
    }

    public String getTitle() {
        return this.title;
    }

    public Integer getHasMore() {
        return this.hasMore;
    }

    public String getMoreTag() {
        return this.moreTag;
    }

    public Integer getShowPrimary() {
        return this.showPrimary;
    }

    public Integer getPrimaryFixed() {
        return this.primaryFixed;
    }

    public String getCategorySn() {
        return this.categorySn;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setHasMore(final Integer hasMore) {
        this.hasMore = hasMore;
    }

    public void setMoreTag(final String moreTag) {
        this.moreTag = moreTag;
    }

    public void setShowPrimary(final Integer showPrimary) {
        this.showPrimary = showPrimary;
    }

    public void setPrimaryFixed(final Integer primaryFixed) {
        this.primaryFixed = primaryFixed;
    }

    public void setCategorySn(final String categorySn) {
        this.categorySn = categorySn;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ModuleSetting14)) return false;
        final ModuleSetting14 other = (ModuleSetting14) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$hasMore = this.getHasMore();
        final Object other$hasMore = other.getHasMore();
        if (this$hasMore == null ? other$hasMore != null : !this$hasMore.equals(other$hasMore)) return false;
        final Object this$showPrimary = this.getShowPrimary();
        final Object other$showPrimary = other.getShowPrimary();
        if (this$showPrimary == null ? other$showPrimary != null : !this$showPrimary.equals(other$showPrimary)) return false;
        final Object this$primaryFixed = this.getPrimaryFixed();
        final Object other$primaryFixed = other.getPrimaryFixed();
        if (this$primaryFixed == null ? other$primaryFixed != null : !this$primaryFixed.equals(other$primaryFixed)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$moreTag = this.getMoreTag();
        final Object other$moreTag = other.getMoreTag();
        if (this$moreTag == null ? other$moreTag != null : !this$moreTag.equals(other$moreTag)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ModuleSetting14;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $hasMore = this.getHasMore();
        result = result * PRIME + ($hasMore == null ? 43 : $hasMore.hashCode());
        final Object $showPrimary = this.getShowPrimary();
        result = result * PRIME + ($showPrimary == null ? 43 : $showPrimary.hashCode());
        final Object $primaryFixed = this.getPrimaryFixed();
        result = result * PRIME + ($primaryFixed == null ? 43 : $primaryFixed.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $moreTag = this.getMoreTag();
        result = result * PRIME + ($moreTag == null ? 43 : $moreTag.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ModuleSetting14(title=" + this.getTitle() + ", hasMore=" + this.getHasMore() + ", moreTag=" + this.getMoreTag() + ", showPrimary=" + this.getShowPrimary() + ", primaryFixed=" + this.getPrimaryFixed() + ", categorySn=" + this.getCategorySn() + ")";
    }
}
