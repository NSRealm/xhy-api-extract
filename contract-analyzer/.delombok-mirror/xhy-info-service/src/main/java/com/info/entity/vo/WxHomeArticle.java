package com.info.entity.vo;

import com.info.entity.bo.XhyArticleBo;
import com.info.entity.bo.XhyHomeHeadlineBo;
import com.info.entity.bo.XhyHomeSlideBo;
import java.util.List;

public class WxHomeArticle {
    private XhyArticleBo chamberGuide;
    private List<XhyHomeSlideBo> homeSlide;
    private List<XhyHomeHeadlineBo> headlineList;

    public WxHomeArticle() {
    }

    public XhyArticleBo getChamberGuide() {
        return this.chamberGuide;
    }

    public List<XhyHomeSlideBo> getHomeSlide() {
        return this.homeSlide;
    }

    public List<XhyHomeHeadlineBo> getHeadlineList() {
        return this.headlineList;
    }

    public void setChamberGuide(final XhyArticleBo chamberGuide) {
        this.chamberGuide = chamberGuide;
    }

    public void setHomeSlide(final List<XhyHomeSlideBo> homeSlide) {
        this.homeSlide = homeSlide;
    }

    public void setHeadlineList(final List<XhyHomeHeadlineBo> headlineList) {
        this.headlineList = headlineList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof WxHomeArticle)) return false;
        final WxHomeArticle other = (WxHomeArticle) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$chamberGuide = this.getChamberGuide();
        final Object other$chamberGuide = other.getChamberGuide();
        if (this$chamberGuide == null ? other$chamberGuide != null : !this$chamberGuide.equals(other$chamberGuide)) return false;
        final Object this$homeSlide = this.getHomeSlide();
        final Object other$homeSlide = other.getHomeSlide();
        if (this$homeSlide == null ? other$homeSlide != null : !this$homeSlide.equals(other$homeSlide)) return false;
        final Object this$headlineList = this.getHeadlineList();
        final Object other$headlineList = other.getHeadlineList();
        if (this$headlineList == null ? other$headlineList != null : !this$headlineList.equals(other$headlineList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof WxHomeArticle;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $chamberGuide = this.getChamberGuide();
        result = result * PRIME + ($chamberGuide == null ? 43 : $chamberGuide.hashCode());
        final Object $homeSlide = this.getHomeSlide();
        result = result * PRIME + ($homeSlide == null ? 43 : $homeSlide.hashCode());
        final Object $headlineList = this.getHeadlineList();
        result = result * PRIME + ($headlineList == null ? 43 : $headlineList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "WxHomeArticle(chamberGuide=" + this.getChamberGuide() + ", homeSlide=" + this.getHomeSlide() + ", headlineList=" + this.getHeadlineList() + ")";
    }
}
