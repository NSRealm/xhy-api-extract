package com.shy.wx.entity;

import com.shy.common.bo.ArticleBo;
import com.shy.common.bo.HomeSlideBo;
import com.shy.db.entity.TkAlbumPhoto;
import com.shy.db.entity.XhyHomeIcon;
import java.util.List;

public class WxHome {
    private List<XhyHomeIcon> homeIconList;
    private Integer albumIsNew;
    private Integer unReadMessageCount;
    private String welcomeImg;
    public TkAlbumPhoto homeVideo;
    private List<HomeSlideBo> homeSlide;
    private ArticleBo chamberGuide;

    public WxHome() {
    }

    public List<XhyHomeIcon> getHomeIconList() {
        return this.homeIconList;
    }

    public Integer getAlbumIsNew() {
        return this.albumIsNew;
    }

    public Integer getUnReadMessageCount() {
        return this.unReadMessageCount;
    }

    public String getWelcomeImg() {
        return this.welcomeImg;
    }

    public TkAlbumPhoto getHomeVideo() {
        return this.homeVideo;
    }

    public List<HomeSlideBo> getHomeSlide() {
        return this.homeSlide;
    }

    public ArticleBo getChamberGuide() {
        return this.chamberGuide;
    }

    public void setHomeIconList(final List<XhyHomeIcon> homeIconList) {
        this.homeIconList = homeIconList;
    }

    public void setAlbumIsNew(final Integer albumIsNew) {
        this.albumIsNew = albumIsNew;
    }

    public void setUnReadMessageCount(final Integer unReadMessageCount) {
        this.unReadMessageCount = unReadMessageCount;
    }

    public void setWelcomeImg(final String welcomeImg) {
        this.welcomeImg = welcomeImg;
    }

    public void setHomeVideo(final TkAlbumPhoto homeVideo) {
        this.homeVideo = homeVideo;
    }

    public void setHomeSlide(final List<HomeSlideBo> homeSlide) {
        this.homeSlide = homeSlide;
    }

    public void setChamberGuide(final ArticleBo chamberGuide) {
        this.chamberGuide = chamberGuide;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof WxHome)) return false;
        final WxHome other = (WxHome) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$albumIsNew = this.getAlbumIsNew();
        final Object other$albumIsNew = other.getAlbumIsNew();
        if (this$albumIsNew == null ? other$albumIsNew != null : !this$albumIsNew.equals(other$albumIsNew)) return false;
        final Object this$unReadMessageCount = this.getUnReadMessageCount();
        final Object other$unReadMessageCount = other.getUnReadMessageCount();
        if (this$unReadMessageCount == null ? other$unReadMessageCount != null : !this$unReadMessageCount.equals(other$unReadMessageCount)) return false;
        final Object this$homeIconList = this.getHomeIconList();
        final Object other$homeIconList = other.getHomeIconList();
        if (this$homeIconList == null ? other$homeIconList != null : !this$homeIconList.equals(other$homeIconList)) return false;
        final Object this$welcomeImg = this.getWelcomeImg();
        final Object other$welcomeImg = other.getWelcomeImg();
        if (this$welcomeImg == null ? other$welcomeImg != null : !this$welcomeImg.equals(other$welcomeImg)) return false;
        final Object this$homeVideo = this.getHomeVideo();
        final Object other$homeVideo = other.getHomeVideo();
        if (this$homeVideo == null ? other$homeVideo != null : !this$homeVideo.equals(other$homeVideo)) return false;
        final Object this$homeSlide = this.getHomeSlide();
        final Object other$homeSlide = other.getHomeSlide();
        if (this$homeSlide == null ? other$homeSlide != null : !this$homeSlide.equals(other$homeSlide)) return false;
        final Object this$chamberGuide = this.getChamberGuide();
        final Object other$chamberGuide = other.getChamberGuide();
        if (this$chamberGuide == null ? other$chamberGuide != null : !this$chamberGuide.equals(other$chamberGuide)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof WxHome;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $albumIsNew = this.getAlbumIsNew();
        result = result * PRIME + ($albumIsNew == null ? 43 : $albumIsNew.hashCode());
        final Object $unReadMessageCount = this.getUnReadMessageCount();
        result = result * PRIME + ($unReadMessageCount == null ? 43 : $unReadMessageCount.hashCode());
        final Object $homeIconList = this.getHomeIconList();
        result = result * PRIME + ($homeIconList == null ? 43 : $homeIconList.hashCode());
        final Object $welcomeImg = this.getWelcomeImg();
        result = result * PRIME + ($welcomeImg == null ? 43 : $welcomeImg.hashCode());
        final Object $homeVideo = this.getHomeVideo();
        result = result * PRIME + ($homeVideo == null ? 43 : $homeVideo.hashCode());
        final Object $homeSlide = this.getHomeSlide();
        result = result * PRIME + ($homeSlide == null ? 43 : $homeSlide.hashCode());
        final Object $chamberGuide = this.getChamberGuide();
        result = result * PRIME + ($chamberGuide == null ? 43 : $chamberGuide.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "WxHome(homeIconList=" + this.getHomeIconList() + ", albumIsNew=" + this.getAlbumIsNew() + ", unReadMessageCount=" + this.getUnReadMessageCount() + ", welcomeImg=" + this.getWelcomeImg() + ", homeVideo=" + this.getHomeVideo() + ", homeSlide=" + this.getHomeSlide() + ", chamberGuide=" + this.getChamberGuide() + ")";
    }
}
