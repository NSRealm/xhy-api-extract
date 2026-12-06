package com.shy.pcWeb.dto;

/**
 * @author lxl
 * @Description
 * @createTime 2023年08月21日 11:36:00
 */
public class ModuleSetting15 {
    // {"title": "分支机构", "hasMore": 1, "moreTag": "123", "moduleWidth": "75%"}
    private String title;
    private Integer hasMore;
    private String moreTag;
    private String moduleWidth;

    public ModuleSetting15() {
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

    public String getModuleWidth() {
        return this.moduleWidth;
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

    public void setModuleWidth(final String moduleWidth) {
        this.moduleWidth = moduleWidth;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ModuleSetting15)) return false;
        final ModuleSetting15 other = (ModuleSetting15) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$hasMore = this.getHasMore();
        final Object other$hasMore = other.getHasMore();
        if (this$hasMore == null ? other$hasMore != null : !this$hasMore.equals(other$hasMore)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$moreTag = this.getMoreTag();
        final Object other$moreTag = other.getMoreTag();
        if (this$moreTag == null ? other$moreTag != null : !this$moreTag.equals(other$moreTag)) return false;
        final Object this$moduleWidth = this.getModuleWidth();
        final Object other$moduleWidth = other.getModuleWidth();
        if (this$moduleWidth == null ? other$moduleWidth != null : !this$moduleWidth.equals(other$moduleWidth)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ModuleSetting15;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $hasMore = this.getHasMore();
        result = result * PRIME + ($hasMore == null ? 43 : $hasMore.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $moreTag = this.getMoreTag();
        result = result * PRIME + ($moreTag == null ? 43 : $moreTag.hashCode());
        final Object $moduleWidth = this.getModuleWidth();
        result = result * PRIME + ($moduleWidth == null ? 43 : $moduleWidth.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ModuleSetting15(title=" + this.getTitle() + ", hasMore=" + this.getHasMore() + ", moreTag=" + this.getMoreTag() + ", moduleWidth=" + this.getModuleWidth() + ")";
    }
}
