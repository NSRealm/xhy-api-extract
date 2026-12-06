package com.info.entity.vo;

/**
 * 新闻上轮播时，是否展示「同时上官网视图轮播」勾选项。
 */
public class ViewCarouselSyncEligibleVo {
    /**
     * 主站点存在已上线且选择类型为单篇文章的视图轮播时为 true
     */
    private Boolean eligible;

    /**
     * 主站点存在已上线且选择类型为单篇文章的视图轮播时为 true
     */
    public Boolean getEligible() {
        return this.eligible;
    }

    /**
     * 主站点存在已上线且选择类型为单篇文章的视图轮播时为 true
     */
    public void setEligible(final Boolean eligible) {
        this.eligible = eligible;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ViewCarouselSyncEligibleVo)) return false;
        final ViewCarouselSyncEligibleVo other = (ViewCarouselSyncEligibleVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$eligible = this.getEligible();
        final Object other$eligible = other.getEligible();
        if (this$eligible == null ? other$eligible != null : !this$eligible.equals(other$eligible)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ViewCarouselSyncEligibleVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $eligible = this.getEligible();
        result = result * PRIME + ($eligible == null ? 43 : $eligible.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ViewCarouselSyncEligibleVo(eligible=" + this.getEligible() + ")";
    }

    public ViewCarouselSyncEligibleVo() {
    }

    public ViewCarouselSyncEligibleVo(final Boolean eligible) {
        this.eligible = eligible;
    }
}
