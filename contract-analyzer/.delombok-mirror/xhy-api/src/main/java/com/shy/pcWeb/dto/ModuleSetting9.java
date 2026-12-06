package com.shy.pcWeb.dto;

/**
 * @author lxl
 * @Description
 * @createTime 2023年08月21日 11:36:00
 */
public class ModuleSetting9 {
    //     {"title": "", "adLink": "https://fanyi.baidu.com/?aldtype=16047#zh/en/%E8%BD%AE%E6%92%AD", "adBanner": "https://dep.xiehuiyi.com/shy/261/pc/14c9734b94744c8281f3ca6b3822a6d0_home.png", "moduleWidth": "100%", "adModuleHeight": ""}
    private Integer hasMore;
    private String adLink;
    private String adBanner;
    private String moduleWidth = "100%";
    private String adModuleHeight;

    public ModuleSetting9() {
    }

    public Integer getHasMore() {
        return this.hasMore;
    }

    public String getAdLink() {
        return this.adLink;
    }

    public String getAdBanner() {
        return this.adBanner;
    }

    public String getModuleWidth() {
        return this.moduleWidth;
    }

    public String getAdModuleHeight() {
        return this.adModuleHeight;
    }

    public void setHasMore(final Integer hasMore) {
        this.hasMore = hasMore;
    }

    public void setAdLink(final String adLink) {
        this.adLink = adLink;
    }

    public void setAdBanner(final String adBanner) {
        this.adBanner = adBanner;
    }

    public void setModuleWidth(final String moduleWidth) {
        this.moduleWidth = moduleWidth;
    }

    public void setAdModuleHeight(final String adModuleHeight) {
        this.adModuleHeight = adModuleHeight;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ModuleSetting9)) return false;
        final ModuleSetting9 other = (ModuleSetting9) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$hasMore = this.getHasMore();
        final Object other$hasMore = other.getHasMore();
        if (this$hasMore == null ? other$hasMore != null : !this$hasMore.equals(other$hasMore)) return false;
        final Object this$adLink = this.getAdLink();
        final Object other$adLink = other.getAdLink();
        if (this$adLink == null ? other$adLink != null : !this$adLink.equals(other$adLink)) return false;
        final Object this$adBanner = this.getAdBanner();
        final Object other$adBanner = other.getAdBanner();
        if (this$adBanner == null ? other$adBanner != null : !this$adBanner.equals(other$adBanner)) return false;
        final Object this$moduleWidth = this.getModuleWidth();
        final Object other$moduleWidth = other.getModuleWidth();
        if (this$moduleWidth == null ? other$moduleWidth != null : !this$moduleWidth.equals(other$moduleWidth)) return false;
        final Object this$adModuleHeight = this.getAdModuleHeight();
        final Object other$adModuleHeight = other.getAdModuleHeight();
        if (this$adModuleHeight == null ? other$adModuleHeight != null : !this$adModuleHeight.equals(other$adModuleHeight)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ModuleSetting9;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $hasMore = this.getHasMore();
        result = result * PRIME + ($hasMore == null ? 43 : $hasMore.hashCode());
        final Object $adLink = this.getAdLink();
        result = result * PRIME + ($adLink == null ? 43 : $adLink.hashCode());
        final Object $adBanner = this.getAdBanner();
        result = result * PRIME + ($adBanner == null ? 43 : $adBanner.hashCode());
        final Object $moduleWidth = this.getModuleWidth();
        result = result * PRIME + ($moduleWidth == null ? 43 : $moduleWidth.hashCode());
        final Object $adModuleHeight = this.getAdModuleHeight();
        result = result * PRIME + ($adModuleHeight == null ? 43 : $adModuleHeight.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ModuleSetting9(hasMore=" + this.getHasMore() + ", adLink=" + this.getAdLink() + ", adBanner=" + this.getAdBanner() + ", moduleWidth=" + this.getModuleWidth() + ", adModuleHeight=" + this.getAdModuleHeight() + ")";
    }
}
