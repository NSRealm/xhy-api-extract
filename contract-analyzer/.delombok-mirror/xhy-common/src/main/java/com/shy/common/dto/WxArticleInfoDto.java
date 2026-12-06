package com.shy.common.dto;

/**
 * 文章同步到公众号时的相关信息
 */
public class WxArticleInfoDto {
    /**
     * 文章id
     */
    private Integer articleId;
    /**
     * 附件链接
     */
    private String annexLink;
    /**
     * 是否开启评论
     */
    private Boolean needOpenComment;

    public WxArticleInfoDto() {
    }

    /**
     * 文章id
     */
    public Integer getArticleId() {
        return this.articleId;
    }

    /**
     * 附件链接
     */
    public String getAnnexLink() {
        return this.annexLink;
    }

    /**
     * 是否开启评论
     */
    public Boolean getNeedOpenComment() {
        return this.needOpenComment;
    }

    /**
     * 文章id
     */
    public void setArticleId(final Integer articleId) {
        this.articleId = articleId;
    }

    /**
     * 附件链接
     */
    public void setAnnexLink(final String annexLink) {
        this.annexLink = annexLink;
    }

    /**
     * 是否开启评论
     */
    public void setNeedOpenComment(final Boolean needOpenComment) {
        this.needOpenComment = needOpenComment;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof WxArticleInfoDto)) return false;
        final WxArticleInfoDto other = (WxArticleInfoDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$articleId = this.getArticleId();
        final Object other$articleId = other.getArticleId();
        if (this$articleId == null ? other$articleId != null : !this$articleId.equals(other$articleId)) return false;
        final Object this$needOpenComment = this.getNeedOpenComment();
        final Object other$needOpenComment = other.getNeedOpenComment();
        if (this$needOpenComment == null ? other$needOpenComment != null : !this$needOpenComment.equals(other$needOpenComment)) return false;
        final Object this$annexLink = this.getAnnexLink();
        final Object other$annexLink = other.getAnnexLink();
        if (this$annexLink == null ? other$annexLink != null : !this$annexLink.equals(other$annexLink)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof WxArticleInfoDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $articleId = this.getArticleId();
        result = result * PRIME + ($articleId == null ? 43 : $articleId.hashCode());
        final Object $needOpenComment = this.getNeedOpenComment();
        result = result * PRIME + ($needOpenComment == null ? 43 : $needOpenComment.hashCode());
        final Object $annexLink = this.getAnnexLink();
        result = result * PRIME + ($annexLink == null ? 43 : $annexLink.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "WxArticleInfoDto(articleId=" + this.getArticleId() + ", annexLink=" + this.getAnnexLink() + ", needOpenComment=" + this.getNeedOpenComment() + ")";
    }
}
