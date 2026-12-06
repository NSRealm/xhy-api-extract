package com.info.entity.dto;

import javax.validation.constraints.NotNull;

/**
 * 将文章写入官网视图轮播（单篇文章模式）。
 */
public class AddArticleToViewCarouselDto {
    @NotNull
    private Integer shId;
    @NotNull
    private Integer articleId;

    public AddArticleToViewCarouselDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getArticleId() {
        return this.articleId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setArticleId(final Integer articleId) {
        this.articleId = articleId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AddArticleToViewCarouselDto)) return false;
        final AddArticleToViewCarouselDto other = (AddArticleToViewCarouselDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$articleId = this.getArticleId();
        final Object other$articleId = other.getArticleId();
        if (this$articleId == null ? other$articleId != null : !this$articleId.equals(other$articleId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AddArticleToViewCarouselDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $articleId = this.getArticleId();
        result = result * PRIME + ($articleId == null ? 43 : $articleId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AddArticleToViewCarouselDto(shId=" + this.getShId() + ", articleId=" + this.getArticleId() + ")";
    }
}
