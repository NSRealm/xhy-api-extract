package com.info.entity.vo;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.info.entity.bo.XhyArticleBo;
import com.info.entity.bo.XhyHomeSlideBo;
import java.util.Date;

/**
 * @author lxl
 * @Description 首页模块展示项
 * @createTime 2023年08月11日 16:07:00
 */
public class HomeModuleItem {
    private Long id;
    private Integer categorySn;
    private String categoryName;
    private Integer parentSn;
    private String title;
    private String subTitle;
    //用于特殊字段返回前端处理
    private JSONObject content;
    private String foreword;
    private String thumbImg;
    /**
     * 视图轮播配图，空则前端回退 thumbImg
     */
    private String carouselImg;
    private String video;
    private String tag;
    private Date publishTime;
    private String outerLink;
    private Boolean isNew;
    private Boolean isTop;
    private String displayedPublisher;
    private Date expireTime;
    private String tagNames;

    public void fromArticle(XhyArticleBo article, Integer articleNewFlag) {
        this.setId(article.getId().longValue());
        this.setCategorySn(article.getCategorySn());
        this.setCategoryName(article.getCategoryName());
        this.setParentSn(this.getCategorySn() != null && this.getCategorySn().toString().length() > 2 ? Integer.parseInt(this.getCategorySn().toString().substring(0, 2)) : null);
        this.setForeword(article.getForeword());
        this.setIsTop(article.getIsTop() == 1);
        this.setTitle(article.getTitle());
        this.setOuterLink(article.getRemoteUrl());
        this.setPublishTime(article.getPublishTime());
        this.setIsNew(publishTime != null && articleNewFlag != null && DateUtil.betweenDay(publishTime, new Date(), false) <= articleNewFlag);
        this.setThumbImg(article.getThumbImg());
        this.setCarouselImg(article.getCarouselImg());
    }

//    public void fromMemberGuide(WxMemberGuide memberGuide) {
//        this.setId(memberGuide.getId().longValue());
//        this.setCategorySn(memberGuide.getJobId());
//        this.setParentSn(memberGuide.getCategorySn());
//        this.setTitle(memberGuide.getShowType() == 1 ? memberGuide.getUserName() : memberGuide.getCompanyName());
//        this.setSubTitle(JobNameFormatUtil.reviseJobName(memberGuide.getJobName(),memberGuide.getShowType()));
//        this.setForeword(memberGuide.getShowType() == 1 ? memberGuide.getCompanyName() + " " + memberGuide.getCompanyJob() : "");
//        this.setIsNew(publishTime != null && DateUtil.betweenDay(publishTime, new Date(), false) <= 7);
//        this.setThumbImg(memberGuide.getThumbImg());
//    }
//
//    public void fromActivity(XhyActivity activity,Integer parentSn) {
//        this.setId(activity.getId().longValue());
//        this.setCategorySn(activity.getCategorySn());
//        this.setParentSn(parentSn);
//        this.setForeword(activity.getForeword());
//        this.setTitle(activity.getTitle());
//        this.setPublishTime(activity.getActivityStartTime());
//        this.setIsTop(activity.getOnTop());
//        this.setIsNew(publishTime != null && DateUtil.betweenDay(publishTime, new Date(), false) <= 7);
//        this.setThumbImg(activity.getThumbImg().split(",")[0]);
//    }
//
//    public void fromAlbum(TkAlbum album) {
//        this.setId(album.getId().longValue());
//        this.setCategorySn(album.getTagId());
//        this.setParentSn(CategoryEnum.ALBUM.getCategorySn());
//        this.setTitle(album.getTitle());
//        this.setPublishTime(album.getShootingTime());
//        this.setIsNew(publishTime != null && DateUtil.betweenDay(publishTime, new Date(), false) <= 7);
//        this.setThumbImg(album.getThumbImg());
//    }
//
//    public void fromPartyMember(ZpPartyMember partyMember) {
//        this.setId(partyMember.getId().longValue());
//        this.setCategorySn(CategoryEnum.PARTY_MEMBERS.getCategorySn());
//        this.setParentSn(CategoryEnum.PARTY_BUILD.getCategorySn());
//        this.setTitle(partyMember.getUsername() + Constants.BLANK + partyMember.getCompanyName() + Constants.BLANK + partyMember.getPartyJob());
//        this.setPublishTime(partyMember.getCreateTime());
//        this.setThumbImg(partyMember.getThumbImg());
//    }
//
//
//    public void fromExpertGuide(ExpertGuideInfo guideInfo) {
//        this.setId(guideInfo.getId().longValue());
//        this.setCategorySn(guideInfo.getCategorySn());
//        this.setParentSn(CategoryEnum.EXPERT_GUIDE.getCategorySn());
//        this.setForeword(guideInfo.getTagName());
//        this.setTitle(guideInfo.getUsername());
//        this.setSubTitle(guideInfo.getCompanyName());
//        this.setPublishTime(guideInfo.getCreateTime());
//        this.setThumbImg(guideInfo.getThumbImg());
//    }
//
//    public void fromSupply(ZpSupplyDemand demand) {
//        this.setId(demand.getId());
//        this.setCategorySn(demand.getSupplyTagIds()==null?null:Integer.parseInt(demand.getSupplyTagIds().split(",")[0]));
//        this.setParentSn(CategoryEnum.SUPPLY_DEMAND_INFO.getCategorySn());
//        this.setForeword(demand.getTags());
//        this.setTitle(demand.getTitle());
//        this.setTag(demand.getType() == 1 ? "供应" : "需求");
//        this.setPublishTime(demand.getPublishTime());
//        this.setIsNew(publishTime != null && DateUtil.betweenDay(publishTime, new Date(), false) <= 7);
//        this.setThumbImg(demand.getThumbImg());
//        this.setDisplayedPublisher(demand.getDisplayedPublisher());
//        this.setExpireTime(demand.getExpireTime());
//        if (demand.getTagNames() != null) {
//            this.setTagNames(String.join(",", demand.getTagNames()));
//        } else {
//            this.setTagNames(null);
//        }
//    }
//
    public void fromBanner(XhyHomeSlideBo slide, XhyArticleBo article) {
        this.setId(article == null ? null : article.getId().longValue());
        this.setCategorySn(article == null ? null : article.getCategorySn());
        this.setParentSn(10);
        this.setForeword(article == null ? null : article.getForeword());
        this.setTitle(slide.getSlideTitle());
        this.setPublishTime(slide.getPublishTime());
        this.setThumbImg(slide.getSlideImg());
        this.setOuterLink(slide.getLink());
    }

    public HomeModuleItem() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getCategorySn() {
        return this.categorySn;
    }

    public String getCategoryName() {
        return this.categoryName;
    }

    public Integer getParentSn() {
        return this.parentSn;
    }

    public String getTitle() {
        return this.title;
    }

    public String getSubTitle() {
        return this.subTitle;
    }

    public JSONObject getContent() {
        return this.content;
    }

    public String getForeword() {
        return this.foreword;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 视图轮播配图，空则前端回退 thumbImg
     */
    public String getCarouselImg() {
        return this.carouselImg;
    }

    public String getVideo() {
        return this.video;
    }

    public String getTag() {
        return this.tag;
    }

    public Date getPublishTime() {
        return this.publishTime;
    }

    public String getOuterLink() {
        return this.outerLink;
    }

    public Boolean getIsNew() {
        return this.isNew;
    }

    public Boolean getIsTop() {
        return this.isTop;
    }

    public String getDisplayedPublisher() {
        return this.displayedPublisher;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    public String getTagNames() {
        return this.tagNames;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    public void setCategoryName(final String categoryName) {
        this.categoryName = categoryName;
    }

    public void setParentSn(final Integer parentSn) {
        this.parentSn = parentSn;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setSubTitle(final String subTitle) {
        this.subTitle = subTitle;
    }

    public void setContent(final JSONObject content) {
        this.content = content;
    }

    public void setForeword(final String foreword) {
        this.foreword = foreword;
    }

    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 视图轮播配图，空则前端回退 thumbImg
     */
    public void setCarouselImg(final String carouselImg) {
        this.carouselImg = carouselImg;
    }

    public void setVideo(final String video) {
        this.video = video;
    }

    public void setTag(final String tag) {
        this.tag = tag;
    }

    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    public void setOuterLink(final String outerLink) {
        this.outerLink = outerLink;
    }

    public void setIsNew(final Boolean isNew) {
        this.isNew = isNew;
    }

    public void setIsTop(final Boolean isTop) {
        this.isTop = isTop;
    }

    public void setDisplayedPublisher(final String displayedPublisher) {
        this.displayedPublisher = displayedPublisher;
    }

    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    public void setTagNames(final String tagNames) {
        this.tagNames = tagNames;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof HomeModuleItem)) return false;
        final HomeModuleItem other = (HomeModuleItem) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$parentSn = this.getParentSn();
        final Object other$parentSn = other.getParentSn();
        if (this$parentSn == null ? other$parentSn != null : !this$parentSn.equals(other$parentSn)) return false;
        final Object this$isNew = this.getIsNew();
        final Object other$isNew = other.getIsNew();
        if (this$isNew == null ? other$isNew != null : !this$isNew.equals(other$isNew)) return false;
        final Object this$isTop = this.getIsTop();
        final Object other$isTop = other.getIsTop();
        if (this$isTop == null ? other$isTop != null : !this$isTop.equals(other$isTop)) return false;
        final Object this$categoryName = this.getCategoryName();
        final Object other$categoryName = other.getCategoryName();
        if (this$categoryName == null ? other$categoryName != null : !this$categoryName.equals(other$categoryName)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$subTitle = this.getSubTitle();
        final Object other$subTitle = other.getSubTitle();
        if (this$subTitle == null ? other$subTitle != null : !this$subTitle.equals(other$subTitle)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$foreword = this.getForeword();
        final Object other$foreword = other.getForeword();
        if (this$foreword == null ? other$foreword != null : !this$foreword.equals(other$foreword)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$carouselImg = this.getCarouselImg();
        final Object other$carouselImg = other.getCarouselImg();
        if (this$carouselImg == null ? other$carouselImg != null : !this$carouselImg.equals(other$carouselImg)) return false;
        final Object this$video = this.getVideo();
        final Object other$video = other.getVideo();
        if (this$video == null ? other$video != null : !this$video.equals(other$video)) return false;
        final Object this$tag = this.getTag();
        final Object other$tag = other.getTag();
        if (this$tag == null ? other$tag != null : !this$tag.equals(other$tag)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$outerLink = this.getOuterLink();
        final Object other$outerLink = other.getOuterLink();
        if (this$outerLink == null ? other$outerLink != null : !this$outerLink.equals(other$outerLink)) return false;
        final Object this$displayedPublisher = this.getDisplayedPublisher();
        final Object other$displayedPublisher = other.getDisplayedPublisher();
        if (this$displayedPublisher == null ? other$displayedPublisher != null : !this$displayedPublisher.equals(other$displayedPublisher)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$tagNames = this.getTagNames();
        final Object other$tagNames = other.getTagNames();
        if (this$tagNames == null ? other$tagNames != null : !this$tagNames.equals(other$tagNames)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof HomeModuleItem;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $parentSn = this.getParentSn();
        result = result * PRIME + ($parentSn == null ? 43 : $parentSn.hashCode());
        final Object $isNew = this.getIsNew();
        result = result * PRIME + ($isNew == null ? 43 : $isNew.hashCode());
        final Object $isTop = this.getIsTop();
        result = result * PRIME + ($isTop == null ? 43 : $isTop.hashCode());
        final Object $categoryName = this.getCategoryName();
        result = result * PRIME + ($categoryName == null ? 43 : $categoryName.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $subTitle = this.getSubTitle();
        result = result * PRIME + ($subTitle == null ? 43 : $subTitle.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $foreword = this.getForeword();
        result = result * PRIME + ($foreword == null ? 43 : $foreword.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $carouselImg = this.getCarouselImg();
        result = result * PRIME + ($carouselImg == null ? 43 : $carouselImg.hashCode());
        final Object $video = this.getVideo();
        result = result * PRIME + ($video == null ? 43 : $video.hashCode());
        final Object $tag = this.getTag();
        result = result * PRIME + ($tag == null ? 43 : $tag.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $outerLink = this.getOuterLink();
        result = result * PRIME + ($outerLink == null ? 43 : $outerLink.hashCode());
        final Object $displayedPublisher = this.getDisplayedPublisher();
        result = result * PRIME + ($displayedPublisher == null ? 43 : $displayedPublisher.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $tagNames = this.getTagNames();
        result = result * PRIME + ($tagNames == null ? 43 : $tagNames.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "HomeModuleItem(id=" + this.getId() + ", categorySn=" + this.getCategorySn() + ", categoryName=" + this.getCategoryName() + ", parentSn=" + this.getParentSn() + ", title=" + this.getTitle() + ", subTitle=" + this.getSubTitle() + ", content=" + this.getContent() + ", foreword=" + this.getForeword() + ", thumbImg=" + this.getThumbImg() + ", carouselImg=" + this.getCarouselImg() + ", video=" + this.getVideo() + ", tag=" + this.getTag() + ", publishTime=" + this.getPublishTime() + ", outerLink=" + this.getOuterLink() + ", isNew=" + this.getIsNew() + ", isTop=" + this.getIsTop() + ", displayedPublisher=" + this.getDisplayedPublisher() + ", expireTime=" + this.getExpireTime() + ", tagNames=" + this.getTagNames() + ")";
    }
//
//    public void fromPhoto(TkAlbumPhoto photo) {
//        this.setId(photo.getId().longValue());
//        this.setCategorySn(CategoryEnum.ALBUM.getCategorySn());
//        this.setParentSn(CategoryEnum.ALBUM.getCategorySn());
//        this.setTitle(photo.getTitle());
//        this.setThumbImg(photo.getThumbImg());
//        this.setVideo(photo.getPhoto());
//    }
}
