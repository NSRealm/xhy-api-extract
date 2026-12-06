package com.shy.common.bo;

import java.util.Date;

public class HomeSlideBo {
    private Integer id;
    private Integer shId;
    /**
     * 发布信息类型，0需求 1供应 2企业展示 3问卷 4信息收集 5投票 其余为对应栏目categorySn
     */
    private Integer infoType;
    /**
     * 轮播图片对应的轮播主体id
     */
    private Long articleId;
    /**
     * 轮播顺序号
     */
    private Integer sortOrder;
    /**
     * 主题
     */
    private String slideTitle;
    /**
     * 轮播图片
     */
    private String slideImg;
    /**
     * 发布时间，或上线时间
     */
    private Date publishTime;
    /**
     * 发布的状态
     */
    private Integer publishStatus;
    /**
     * 是否软删除1表示删除
     */
    private Integer deleted;
    private Date createTime;
    private Date updateTime;
    /**
     * 1-网站轮播图，0-小程序轮播图 2 活动轮播图
     */
    private Integer slideType;
    /**
     * 一级类别序列号
     */
    private Integer parentSn;
    private Integer categorySn;
    private String remoteUrl;
    private String foreword;
    private String wxPath;
    private String link;

    public HomeSlideBo() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 发布信息类型，0需求 1供应 2企业展示 3问卷 4信息收集 5投票 其余为对应栏目categorySn
     */
    public Integer getInfoType() {
        return this.infoType;
    }

    /**
     * 轮播图片对应的轮播主体id
     */
    public Long getArticleId() {
        return this.articleId;
    }

    /**
     * 轮播顺序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 主题
     */
    public String getSlideTitle() {
        return this.slideTitle;
    }

    /**
     * 轮播图片
     */
    public String getSlideImg() {
        return this.slideImg;
    }

    /**
     * 发布时间，或上线时间
     */
    public Date getPublishTime() {
        return this.publishTime;
    }

    /**
     * 发布的状态
     */
    public Integer getPublishStatus() {
        return this.publishStatus;
    }

    /**
     * 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 1-网站轮播图，0-小程序轮播图 2 活动轮播图
     */
    public Integer getSlideType() {
        return this.slideType;
    }

    /**
     * 一级类别序列号
     */
    public Integer getParentSn() {
        return this.parentSn;
    }

    public Integer getCategorySn() {
        return this.categorySn;
    }

    public String getRemoteUrl() {
        return this.remoteUrl;
    }

    public String getForeword() {
        return this.foreword;
    }

    public String getWxPath() {
        return this.wxPath;
    }

    public String getLink() {
        return this.link;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 发布信息类型，0需求 1供应 2企业展示 3问卷 4信息收集 5投票 其余为对应栏目categorySn
     */
    public void setInfoType(final Integer infoType) {
        this.infoType = infoType;
    }

    /**
     * 轮播图片对应的轮播主体id
     */
    public void setArticleId(final Long articleId) {
        this.articleId = articleId;
    }

    /**
     * 轮播顺序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 主题
     */
    public void setSlideTitle(final String slideTitle) {
        this.slideTitle = slideTitle;
    }

    /**
     * 轮播图片
     */
    public void setSlideImg(final String slideImg) {
        this.slideImg = slideImg;
    }

    /**
     * 发布时间，或上线时间
     */
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 发布的状态
     */
    public void setPublishStatus(final Integer publishStatus) {
        this.publishStatus = publishStatus;
    }

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 1-网站轮播图，0-小程序轮播图 2 活动轮播图
     */
    public void setSlideType(final Integer slideType) {
        this.slideType = slideType;
    }

    /**
     * 一级类别序列号
     */
    public void setParentSn(final Integer parentSn) {
        this.parentSn = parentSn;
    }

    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    public void setRemoteUrl(final String remoteUrl) {
        this.remoteUrl = remoteUrl;
    }

    public void setForeword(final String foreword) {
        this.foreword = foreword;
    }

    public void setWxPath(final String wxPath) {
        this.wxPath = wxPath;
    }

    public void setLink(final String link) {
        this.link = link;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof HomeSlideBo)) return false;
        final HomeSlideBo other = (HomeSlideBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$infoType = this.getInfoType();
        final Object other$infoType = other.getInfoType();
        if (this$infoType == null ? other$infoType != null : !this$infoType.equals(other$infoType)) return false;
        final Object this$articleId = this.getArticleId();
        final Object other$articleId = other.getArticleId();
        if (this$articleId == null ? other$articleId != null : !this$articleId.equals(other$articleId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$slideType = this.getSlideType();
        final Object other$slideType = other.getSlideType();
        if (this$slideType == null ? other$slideType != null : !this$slideType.equals(other$slideType)) return false;
        final Object this$parentSn = this.getParentSn();
        final Object other$parentSn = other.getParentSn();
        if (this$parentSn == null ? other$parentSn != null : !this$parentSn.equals(other$parentSn)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$slideTitle = this.getSlideTitle();
        final Object other$slideTitle = other.getSlideTitle();
        if (this$slideTitle == null ? other$slideTitle != null : !this$slideTitle.equals(other$slideTitle)) return false;
        final Object this$slideImg = this.getSlideImg();
        final Object other$slideImg = other.getSlideImg();
        if (this$slideImg == null ? other$slideImg != null : !this$slideImg.equals(other$slideImg)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$remoteUrl = this.getRemoteUrl();
        final Object other$remoteUrl = other.getRemoteUrl();
        if (this$remoteUrl == null ? other$remoteUrl != null : !this$remoteUrl.equals(other$remoteUrl)) return false;
        final Object this$foreword = this.getForeword();
        final Object other$foreword = other.getForeword();
        if (this$foreword == null ? other$foreword != null : !this$foreword.equals(other$foreword)) return false;
        final Object this$wxPath = this.getWxPath();
        final Object other$wxPath = other.getWxPath();
        if (this$wxPath == null ? other$wxPath != null : !this$wxPath.equals(other$wxPath)) return false;
        final Object this$link = this.getLink();
        final Object other$link = other.getLink();
        if (this$link == null ? other$link != null : !this$link.equals(other$link)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof HomeSlideBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $infoType = this.getInfoType();
        result = result * PRIME + ($infoType == null ? 43 : $infoType.hashCode());
        final Object $articleId = this.getArticleId();
        result = result * PRIME + ($articleId == null ? 43 : $articleId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $slideType = this.getSlideType();
        result = result * PRIME + ($slideType == null ? 43 : $slideType.hashCode());
        final Object $parentSn = this.getParentSn();
        result = result * PRIME + ($parentSn == null ? 43 : $parentSn.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $slideTitle = this.getSlideTitle();
        result = result * PRIME + ($slideTitle == null ? 43 : $slideTitle.hashCode());
        final Object $slideImg = this.getSlideImg();
        result = result * PRIME + ($slideImg == null ? 43 : $slideImg.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $remoteUrl = this.getRemoteUrl();
        result = result * PRIME + ($remoteUrl == null ? 43 : $remoteUrl.hashCode());
        final Object $foreword = this.getForeword();
        result = result * PRIME + ($foreword == null ? 43 : $foreword.hashCode());
        final Object $wxPath = this.getWxPath();
        result = result * PRIME + ($wxPath == null ? 43 : $wxPath.hashCode());
        final Object $link = this.getLink();
        result = result * PRIME + ($link == null ? 43 : $link.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "HomeSlideBo(id=" + this.getId() + ", shId=" + this.getShId() + ", infoType=" + this.getInfoType() + ", articleId=" + this.getArticleId() + ", sortOrder=" + this.getSortOrder() + ", slideTitle=" + this.getSlideTitle() + ", slideImg=" + this.getSlideImg() + ", publishTime=" + this.getPublishTime() + ", publishStatus=" + this.getPublishStatus() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", slideType=" + this.getSlideType() + ", parentSn=" + this.getParentSn() + ", categorySn=" + this.getCategorySn() + ", remoteUrl=" + this.getRemoteUrl() + ", foreword=" + this.getForeword() + ", wxPath=" + this.getWxPath() + ", link=" + this.getLink() + ")";
    }
}
