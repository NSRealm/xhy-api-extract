package com.shy.pcWeb.dto;

import java.util.List;

/**
 * @author lxl
 * @Description 图片超链接
 * @createTime 2023年08月21日 11:36:00
 */
public class ModuleSetting7 {
    //   {"title": "123123", "hasMore": 0, "moreTag": "", "imgWidth": "", "linkList": [{"url": "", "logo": "https://dep.xiehuiyi.com/shy/261/pc/09f4e1da4f50419db84bf9819ddbe8de_home.png", "text": ""}], "linkType": 2, "imgHeight": "", "moduleWidth": "100%"}
    private String title;
    private Integer hasMore;
    private String moreTag;
    private String imgWidth;
    // todo
    private Integer linkType;
    private String imgHeight;
    private String moduleWidth;
    private List<LinkItem> linkList;

    public ModuleSetting7() {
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

    public String getImgWidth() {
        return this.imgWidth;
    }

    public Integer getLinkType() {
        return this.linkType;
    }

    public String getImgHeight() {
        return this.imgHeight;
    }

    public String getModuleWidth() {
        return this.moduleWidth;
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

    public void setImgWidth(final String imgWidth) {
        this.imgWidth = imgWidth;
    }

    public void setLinkType(final Integer linkType) {
        this.linkType = linkType;
    }

    public void setImgHeight(final String imgHeight) {
        this.imgHeight = imgHeight;
    }

    public void setModuleWidth(final String moduleWidth) {
        this.moduleWidth = moduleWidth;
    }

    public void setLinkList(final List<LinkItem> linkList) {
        this.linkList = linkList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ModuleSetting7)) return false;
        final ModuleSetting7 other = (ModuleSetting7) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$hasMore = this.getHasMore();
        final Object other$hasMore = other.getHasMore();
        if (this$hasMore == null ? other$hasMore != null : !this$hasMore.equals(other$hasMore)) return false;
        final Object this$linkType = this.getLinkType();
        final Object other$linkType = other.getLinkType();
        if (this$linkType == null ? other$linkType != null : !this$linkType.equals(other$linkType)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$moreTag = this.getMoreTag();
        final Object other$moreTag = other.getMoreTag();
        if (this$moreTag == null ? other$moreTag != null : !this$moreTag.equals(other$moreTag)) return false;
        final Object this$imgWidth = this.getImgWidth();
        final Object other$imgWidth = other.getImgWidth();
        if (this$imgWidth == null ? other$imgWidth != null : !this$imgWidth.equals(other$imgWidth)) return false;
        final Object this$imgHeight = this.getImgHeight();
        final Object other$imgHeight = other.getImgHeight();
        if (this$imgHeight == null ? other$imgHeight != null : !this$imgHeight.equals(other$imgHeight)) return false;
        final Object this$moduleWidth = this.getModuleWidth();
        final Object other$moduleWidth = other.getModuleWidth();
        if (this$moduleWidth == null ? other$moduleWidth != null : !this$moduleWidth.equals(other$moduleWidth)) return false;
        final Object this$linkList = this.getLinkList();
        final Object other$linkList = other.getLinkList();
        if (this$linkList == null ? other$linkList != null : !this$linkList.equals(other$linkList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ModuleSetting7;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $hasMore = this.getHasMore();
        result = result * PRIME + ($hasMore == null ? 43 : $hasMore.hashCode());
        final Object $linkType = this.getLinkType();
        result = result * PRIME + ($linkType == null ? 43 : $linkType.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $moreTag = this.getMoreTag();
        result = result * PRIME + ($moreTag == null ? 43 : $moreTag.hashCode());
        final Object $imgWidth = this.getImgWidth();
        result = result * PRIME + ($imgWidth == null ? 43 : $imgWidth.hashCode());
        final Object $imgHeight = this.getImgHeight();
        result = result * PRIME + ($imgHeight == null ? 43 : $imgHeight.hashCode());
        final Object $moduleWidth = this.getModuleWidth();
        result = result * PRIME + ($moduleWidth == null ? 43 : $moduleWidth.hashCode());
        final Object $linkList = this.getLinkList();
        result = result * PRIME + ($linkList == null ? 43 : $linkList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ModuleSetting7(title=" + this.getTitle() + ", hasMore=" + this.getHasMore() + ", moreTag=" + this.getMoreTag() + ", imgWidth=" + this.getImgWidth() + ", linkType=" + this.getLinkType() + ", imgHeight=" + this.getImgHeight() + ", moduleWidth=" + this.getModuleWidth() + ", linkList=" + this.getLinkList() + ")";
    }
}
