package com.shy.pcWeb.dto;

/**
 * @author lxl
 * @Description
 * @createTime 2023年08月21日 11:36:00
 */
public class ModuleSetting1 {
    //     {"bannerWidth": 1, "bannerHeight": "500", "showBannerTitle": 1}
    private Integer bannerWidth;
    private String bannerHeight;
    private Integer showBannerTitle;
    private Integer showTitlePosition = 1;

    public ModuleSetting1() {
    }

    public Integer getBannerWidth() {
        return this.bannerWidth;
    }

    public String getBannerHeight() {
        return this.bannerHeight;
    }

    public Integer getShowBannerTitle() {
        return this.showBannerTitle;
    }

    public Integer getShowTitlePosition() {
        return this.showTitlePosition;
    }

    public void setBannerWidth(final Integer bannerWidth) {
        this.bannerWidth = bannerWidth;
    }

    public void setBannerHeight(final String bannerHeight) {
        this.bannerHeight = bannerHeight;
    }

    public void setShowBannerTitle(final Integer showBannerTitle) {
        this.showBannerTitle = showBannerTitle;
    }

    public void setShowTitlePosition(final Integer showTitlePosition) {
        this.showTitlePosition = showTitlePosition;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ModuleSetting1)) return false;
        final ModuleSetting1 other = (ModuleSetting1) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$bannerWidth = this.getBannerWidth();
        final Object other$bannerWidth = other.getBannerWidth();
        if (this$bannerWidth == null ? other$bannerWidth != null : !this$bannerWidth.equals(other$bannerWidth)) return false;
        final Object this$showBannerTitle = this.getShowBannerTitle();
        final Object other$showBannerTitle = other.getShowBannerTitle();
        if (this$showBannerTitle == null ? other$showBannerTitle != null : !this$showBannerTitle.equals(other$showBannerTitle)) return false;
        final Object this$showTitlePosition = this.getShowTitlePosition();
        final Object other$showTitlePosition = other.getShowTitlePosition();
        if (this$showTitlePosition == null ? other$showTitlePosition != null : !this$showTitlePosition.equals(other$showTitlePosition)) return false;
        final Object this$bannerHeight = this.getBannerHeight();
        final Object other$bannerHeight = other.getBannerHeight();
        if (this$bannerHeight == null ? other$bannerHeight != null : !this$bannerHeight.equals(other$bannerHeight)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ModuleSetting1;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $bannerWidth = this.getBannerWidth();
        result = result * PRIME + ($bannerWidth == null ? 43 : $bannerWidth.hashCode());
        final Object $showBannerTitle = this.getShowBannerTitle();
        result = result * PRIME + ($showBannerTitle == null ? 43 : $showBannerTitle.hashCode());
        final Object $showTitlePosition = this.getShowTitlePosition();
        result = result * PRIME + ($showTitlePosition == null ? 43 : $showTitlePosition.hashCode());
        final Object $bannerHeight = this.getBannerHeight();
        result = result * PRIME + ($bannerHeight == null ? 43 : $bannerHeight.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ModuleSetting1(bannerWidth=" + this.getBannerWidth() + ", bannerHeight=" + this.getBannerHeight() + ", showBannerTitle=" + this.getShowBannerTitle() + ", showTitlePosition=" + this.getShowTitlePosition() + ")";
    }
}
