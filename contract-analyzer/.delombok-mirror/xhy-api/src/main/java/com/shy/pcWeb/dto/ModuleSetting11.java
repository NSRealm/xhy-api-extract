package com.shy.pcWeb.dto;

import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2023年08月21日 11:36:00
 */
public class ModuleSetting11 {
    // {"title": "请问", "iconType": 3, "linkList": [{"url": "http:123123123", "logo": "https://dep.xiehuiyi.com/shy/261/pc/7c9c9ed7f0ec4882b8b5dc9a2b714e59_home.png", "text": "工具栏"}], "moduleWidth": "33.33%"}
    private String title;
    private Integer iconType = 1;
    private String moduleWidth;
    private List<LinkItem> linkList;

    public ModuleSetting11() {
    }

    public String getTitle() {
        return this.title;
    }

    public Integer getIconType() {
        return this.iconType;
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

    public void setIconType(final Integer iconType) {
        this.iconType = iconType;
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
        if (!(o instanceof ModuleSetting11)) return false;
        final ModuleSetting11 other = (ModuleSetting11) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$iconType = this.getIconType();
        final Object other$iconType = other.getIconType();
        if (this$iconType == null ? other$iconType != null : !this$iconType.equals(other$iconType)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$moduleWidth = this.getModuleWidth();
        final Object other$moduleWidth = other.getModuleWidth();
        if (this$moduleWidth == null ? other$moduleWidth != null : !this$moduleWidth.equals(other$moduleWidth)) return false;
        final Object this$linkList = this.getLinkList();
        final Object other$linkList = other.getLinkList();
        if (this$linkList == null ? other$linkList != null : !this$linkList.equals(other$linkList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ModuleSetting11;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $iconType = this.getIconType();
        result = result * PRIME + ($iconType == null ? 43 : $iconType.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $moduleWidth = this.getModuleWidth();
        result = result * PRIME + ($moduleWidth == null ? 43 : $moduleWidth.hashCode());
        final Object $linkList = this.getLinkList();
        result = result * PRIME + ($linkList == null ? 43 : $linkList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ModuleSetting11(title=" + this.getTitle() + ", iconType=" + this.getIconType() + ", moduleWidth=" + this.getModuleWidth() + ", linkList=" + this.getLinkList() + ")";
    }
}
