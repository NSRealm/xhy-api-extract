package com.shy.pcWeb.dto;

/**
 * @author lxl
 * @Description
 * @createTime 2023年08月21日 11:36:00
 */
public class ModuleSetting2 {
    //    {"title": "公告通知", "hasMore": 1, "moreTag": "more", "categorySn": [[13, 1302]], "moduleWidth": "38.2%", "articleGroupStyle": 2}
    private String title;
    private Integer hasMore;
    private String moreTag;
    private String categorySn;
    private String moduleWidth;
    private Integer articleGroupStyle = 1;

    public ModuleSetting2() {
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

    public String getCategorySn() {
        return this.categorySn;
    }

    public String getModuleWidth() {
        return this.moduleWidth;
    }

    public Integer getArticleGroupStyle() {
        return this.articleGroupStyle;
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

    public void setCategorySn(final String categorySn) {
        this.categorySn = categorySn;
    }

    public void setModuleWidth(final String moduleWidth) {
        this.moduleWidth = moduleWidth;
    }

    public void setArticleGroupStyle(final Integer articleGroupStyle) {
        this.articleGroupStyle = articleGroupStyle;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ModuleSetting2)) return false;
        final ModuleSetting2 other = (ModuleSetting2) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$hasMore = this.getHasMore();
        final Object other$hasMore = other.getHasMore();
        if (this$hasMore == null ? other$hasMore != null : !this$hasMore.equals(other$hasMore)) return false;
        final Object this$articleGroupStyle = this.getArticleGroupStyle();
        final Object other$articleGroupStyle = other.getArticleGroupStyle();
        if (this$articleGroupStyle == null ? other$articleGroupStyle != null : !this$articleGroupStyle.equals(other$articleGroupStyle)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$moreTag = this.getMoreTag();
        final Object other$moreTag = other.getMoreTag();
        if (this$moreTag == null ? other$moreTag != null : !this$moreTag.equals(other$moreTag)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$moduleWidth = this.getModuleWidth();
        final Object other$moduleWidth = other.getModuleWidth();
        if (this$moduleWidth == null ? other$moduleWidth != null : !this$moduleWidth.equals(other$moduleWidth)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ModuleSetting2;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $hasMore = this.getHasMore();
        result = result * PRIME + ($hasMore == null ? 43 : $hasMore.hashCode());
        final Object $articleGroupStyle = this.getArticleGroupStyle();
        result = result * PRIME + ($articleGroupStyle == null ? 43 : $articleGroupStyle.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $moreTag = this.getMoreTag();
        result = result * PRIME + ($moreTag == null ? 43 : $moreTag.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $moduleWidth = this.getModuleWidth();
        result = result * PRIME + ($moduleWidth == null ? 43 : $moduleWidth.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ModuleSetting2(title=" + this.getTitle() + ", hasMore=" + this.getHasMore() + ", moreTag=" + this.getMoreTag() + ", categorySn=" + this.getCategorySn() + ", moduleWidth=" + this.getModuleWidth() + ", articleGroupStyle=" + this.getArticleGroupStyle() + ")";
    }
}
