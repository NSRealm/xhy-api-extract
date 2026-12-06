package com.shy.pcWeb.dto;

import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2023年08月21日 11:36:00
 */
public class ModuleSetting6 {
    //   {"title": "文字链接", "hasMore": 1, "moreTag": "阿萨德", "linkList": [{"url": "", "logo": "", "text": "阿萨德"}, {"url": "http://www.jskx.org.cn/", "logo": "", "text": "水电费水电费"}, {"url": "", "logo": "", "text": "123123"}, {"url": "", "logo": "", "text": "123123"}, {"url": "", "logo": "", "text": "ewer"}], "fixedWidth": "200", "moduleWidth": "100%", "articleGroupStyle": 1}
    private String title;
    private Integer hasMore;
    private String moreTag;
    private String fixedWidth;
    private String moduleWidth;
    private Integer articleGroupStyle;
    private List<LinkItem> linkList;

    public ModuleSetting6() {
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

    public String getFixedWidth() {
        return this.fixedWidth;
    }

    public String getModuleWidth() {
        return this.moduleWidth;
    }

    public Integer getArticleGroupStyle() {
        return this.articleGroupStyle;
    }

    public List<LinkItem> getLinkList() {
        return this.linkList;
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

    public void setFixedWidth(final String fixedWidth) {
        this.fixedWidth = fixedWidth;
    }

    public void setModuleWidth(final String moduleWidth) {
        this.moduleWidth = moduleWidth;
    }

    public void setArticleGroupStyle(final Integer articleGroupStyle) {
        this.articleGroupStyle = articleGroupStyle;
    }

    public void setLinkList(final List<LinkItem> linkList) {
        this.linkList = linkList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ModuleSetting6)) return false;
        final ModuleSetting6 other = (ModuleSetting6) o;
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
        final Object this$fixedWidth = this.getFixedWidth();
        final Object other$fixedWidth = other.getFixedWidth();
        if (this$fixedWidth == null ? other$fixedWidth != null : !this$fixedWidth.equals(other$fixedWidth)) return false;
        final Object this$moduleWidth = this.getModuleWidth();
        final Object other$moduleWidth = other.getModuleWidth();
        if (this$moduleWidth == null ? other$moduleWidth != null : !this$moduleWidth.equals(other$moduleWidth)) return false;
        final Object this$linkList = this.getLinkList();
        final Object other$linkList = other.getLinkList();
        if (this$linkList == null ? other$linkList != null : !this$linkList.equals(other$linkList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ModuleSetting6;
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
        final Object $fixedWidth = this.getFixedWidth();
        result = result * PRIME + ($fixedWidth == null ? 43 : $fixedWidth.hashCode());
        final Object $moduleWidth = this.getModuleWidth();
        result = result * PRIME + ($moduleWidth == null ? 43 : $moduleWidth.hashCode());
        final Object $linkList = this.getLinkList();
        result = result * PRIME + ($linkList == null ? 43 : $linkList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ModuleSetting6(title=" + this.getTitle() + ", hasMore=" + this.getHasMore() + ", moreTag=" + this.getMoreTag() + ", fixedWidth=" + this.getFixedWidth() + ", moduleWidth=" + this.getModuleWidth() + ", articleGroupStyle=" + this.getArticleGroupStyle() + ", linkList=" + this.getLinkList() + ")";
    }
}
