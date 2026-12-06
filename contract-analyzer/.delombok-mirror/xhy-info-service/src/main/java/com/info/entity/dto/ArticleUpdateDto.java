package com.info.entity.dto;

import java.util.List;

public class ArticleUpdateDto {
    private List<Integer> articleIds;
    private Integer online;
    private Integer shId;
    private Integer isReference = 0;
    private Integer categorySn;
    private String thumbImg;

    public ArticleUpdateDto() {
    }

    public List<Integer> getArticleIds() {
        return this.articleIds;
    }

    public Integer getOnline() {
        return this.online;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getIsReference() {
        return this.isReference;
    }

    public Integer getCategorySn() {
        return this.categorySn;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    public void setArticleIds(final List<Integer> articleIds) {
        this.articleIds = articleIds;
    }

    public void setOnline(final Integer online) {
        this.online = online;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setIsReference(final Integer isReference) {
        this.isReference = isReference;
    }

    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ArticleUpdateDto)) return false;
        final ArticleUpdateDto other = (ArticleUpdateDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$isReference = this.getIsReference();
        final Object other$isReference = other.getIsReference();
        if (this$isReference == null ? other$isReference != null : !this$isReference.equals(other$isReference)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$articleIds = this.getArticleIds();
        final Object other$articleIds = other.getArticleIds();
        if (this$articleIds == null ? other$articleIds != null : !this$articleIds.equals(other$articleIds)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ArticleUpdateDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $isReference = this.getIsReference();
        result = result * PRIME + ($isReference == null ? 43 : $isReference.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $articleIds = this.getArticleIds();
        result = result * PRIME + ($articleIds == null ? 43 : $articleIds.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ArticleUpdateDto(articleIds=" + this.getArticleIds() + ", online=" + this.getOnline() + ", shId=" + this.getShId() + ", isReference=" + this.getIsReference() + ", categorySn=" + this.getCategorySn() + ", thumbImg=" + this.getThumbImg() + ")";
    }
}
