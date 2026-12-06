package com.shy.pcWeb.dto;

/**
 * @author lxl
 * @Description
 * @createTime 2023年08月21日 11:36:00
 */
public class ModuleSetting10 {
    //    {"title": "热点新闻", "videoIds": "16291,16294", "articleIds": "1600565,1525308,1525307", "moduleWidth": "25%"}
    private String title;
    private String videoIds;
    private String articleIds;
    private String moduleWidth;

    public ModuleSetting10() {
    }

    public String getTitle() {
        return this.title;
    }

    public String getVideoIds() {
        return this.videoIds;
    }

    public String getArticleIds() {
        return this.articleIds;
    }

    public String getModuleWidth() {
        return this.moduleWidth;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setVideoIds(final String videoIds) {
        this.videoIds = videoIds;
    }

    public void setArticleIds(final String articleIds) {
        this.articleIds = articleIds;
    }

    public void setModuleWidth(final String moduleWidth) {
        this.moduleWidth = moduleWidth;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ModuleSetting10)) return false;
        final ModuleSetting10 other = (ModuleSetting10) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$videoIds = this.getVideoIds();
        final Object other$videoIds = other.getVideoIds();
        if (this$videoIds == null ? other$videoIds != null : !this$videoIds.equals(other$videoIds)) return false;
        final Object this$articleIds = this.getArticleIds();
        final Object other$articleIds = other.getArticleIds();
        if (this$articleIds == null ? other$articleIds != null : !this$articleIds.equals(other$articleIds)) return false;
        final Object this$moduleWidth = this.getModuleWidth();
        final Object other$moduleWidth = other.getModuleWidth();
        if (this$moduleWidth == null ? other$moduleWidth != null : !this$moduleWidth.equals(other$moduleWidth)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ModuleSetting10;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $videoIds = this.getVideoIds();
        result = result * PRIME + ($videoIds == null ? 43 : $videoIds.hashCode());
        final Object $articleIds = this.getArticleIds();
        result = result * PRIME + ($articleIds == null ? 43 : $articleIds.hashCode());
        final Object $moduleWidth = this.getModuleWidth();
        result = result * PRIME + ($moduleWidth == null ? 43 : $moduleWidth.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ModuleSetting10(title=" + this.getTitle() + ", videoIds=" + this.getVideoIds() + ", articleIds=" + this.getArticleIds() + ", moduleWidth=" + this.getModuleWidth() + ")";
    }
}
