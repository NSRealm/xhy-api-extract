package com.shy.common.vo;

import com.shy.common.dto.MemberSearchResult;
import java.util.Date;
import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/6/1
 */
public class SearchResultVO {
    private Object id;
    private Long memberId;
    private Long userId;
    private String title;
    private String thumbImg;
    private Date publishTime;
    /**
     * 1 新闻
     * 2 活动
     * 3 企业
     * 4 分支机构
     * 5 供求
     * 6 在线培训
     * 7 在线课堂
     * 8 会员风采
     * 9 会员
     * 10 产品
     */
    private Integer resultType;
    private Integer categorySn;
    private Byte resourceType;
    private String remoteUrl;
    private Boolean minaShowH5;
    private String companyName;
    private List<MemberSearchResult.FieldAnswer> hitAnswers;

    public SearchResultVO() {
    }

    public Object getId() {
        return this.id;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getTitle() {
        return this.title;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    public Date getPublishTime() {
        return this.publishTime;
    }

    /**
     * 1 新闻
     * 2 活动
     * 3 企业
     * 4 分支机构
     * 5 供求
     * 6 在线培训
     * 7 在线课堂
     * 8 会员风采
     * 9 会员
     * 10 产品
     */
    public Integer getResultType() {
        return this.resultType;
    }

    public Integer getCategorySn() {
        return this.categorySn;
    }

    public Byte getResourceType() {
        return this.resourceType;
    }

    public String getRemoteUrl() {
        return this.remoteUrl;
    }

    public Boolean getMinaShowH5() {
        return this.minaShowH5;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public List<MemberSearchResult.FieldAnswer> getHitAnswers() {
        return this.hitAnswers;
    }

    public void setId(final Object id) {
        this.id = id;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 1 新闻
     * 2 活动
     * 3 企业
     * 4 分支机构
     * 5 供求
     * 6 在线培训
     * 7 在线课堂
     * 8 会员风采
     * 9 会员
     * 10 产品
     */
    public void setResultType(final Integer resultType) {
        this.resultType = resultType;
    }

    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    public void setResourceType(final Byte resourceType) {
        this.resourceType = resourceType;
    }

    public void setRemoteUrl(final String remoteUrl) {
        this.remoteUrl = remoteUrl;
    }

    public void setMinaShowH5(final Boolean minaShowH5) {
        this.minaShowH5 = minaShowH5;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setHitAnswers(final List<MemberSearchResult.FieldAnswer> hitAnswers) {
        this.hitAnswers = hitAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SearchResultVO)) return false;
        final SearchResultVO other = (SearchResultVO) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$resultType = this.getResultType();
        final Object other$resultType = other.getResultType();
        if (this$resultType == null ? other$resultType != null : !this$resultType.equals(other$resultType)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$resourceType = this.getResourceType();
        final Object other$resourceType = other.getResourceType();
        if (this$resourceType == null ? other$resourceType != null : !this$resourceType.equals(other$resourceType)) return false;
        final Object this$minaShowH5 = this.getMinaShowH5();
        final Object other$minaShowH5 = other.getMinaShowH5();
        if (this$minaShowH5 == null ? other$minaShowH5 != null : !this$minaShowH5.equals(other$minaShowH5)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$remoteUrl = this.getRemoteUrl();
        final Object other$remoteUrl = other.getRemoteUrl();
        if (this$remoteUrl == null ? other$remoteUrl != null : !this$remoteUrl.equals(other$remoteUrl)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$hitAnswers = this.getHitAnswers();
        final Object other$hitAnswers = other.getHitAnswers();
        if (this$hitAnswers == null ? other$hitAnswers != null : !this$hitAnswers.equals(other$hitAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SearchResultVO;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $resultType = this.getResultType();
        result = result * PRIME + ($resultType == null ? 43 : $resultType.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $resourceType = this.getResourceType();
        result = result * PRIME + ($resourceType == null ? 43 : $resourceType.hashCode());
        final Object $minaShowH5 = this.getMinaShowH5();
        result = result * PRIME + ($minaShowH5 == null ? 43 : $minaShowH5.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $remoteUrl = this.getRemoteUrl();
        result = result * PRIME + ($remoteUrl == null ? 43 : $remoteUrl.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $hitAnswers = this.getHitAnswers();
        result = result * PRIME + ($hitAnswers == null ? 43 : $hitAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SearchResultVO(id=" + this.getId() + ", memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", publishTime=" + this.getPublishTime() + ", resultType=" + this.getResultType() + ", categorySn=" + this.getCategorySn() + ", resourceType=" + this.getResourceType() + ", remoteUrl=" + this.getRemoteUrl() + ", minaShowH5=" + this.getMinaShowH5() + ", companyName=" + this.getCompanyName() + ", hitAnswers=" + this.getHitAnswers() + ")";
    }
}
