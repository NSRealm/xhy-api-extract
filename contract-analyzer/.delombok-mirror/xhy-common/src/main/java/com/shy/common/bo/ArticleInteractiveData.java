package com.shy.common.bo;

/**
 * @author lxl
 * @date 2022/6/21
 * @desc
 */
public class ArticleInteractiveData {
    private Long id;
    private Long articleId;
    /**
     * 实际浏览数
     */
    private int views;
    /**
     * 对外展示的浏览数
     */
    private int viewsDisplay;
    /**
     * 实际点赞数
     */
    private int likes;
    /**
     * 对外展示的点赞数
     */
    private int likesDisplay;
    private int viewDif;
    private int likesDif;
    private int forwards;
    private int collects;

    public ArticleInteractiveData() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getArticleId() {
        return this.articleId;
    }

    /**
     * 实际浏览数
     */
    public int getViews() {
        return this.views;
    }

    /**
     * 对外展示的浏览数
     */
    public int getViewsDisplay() {
        return this.viewsDisplay;
    }

    /**
     * 实际点赞数
     */
    public int getLikes() {
        return this.likes;
    }

    /**
     * 对外展示的点赞数
     */
    public int getLikesDisplay() {
        return this.likesDisplay;
    }

    public int getViewDif() {
        return this.viewDif;
    }

    public int getLikesDif() {
        return this.likesDif;
    }

    public int getForwards() {
        return this.forwards;
    }

    public int getCollects() {
        return this.collects;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setArticleId(final Long articleId) {
        this.articleId = articleId;
    }

    /**
     * 实际浏览数
     */
    public void setViews(final int views) {
        this.views = views;
    }

    /**
     * 对外展示的浏览数
     */
    public void setViewsDisplay(final int viewsDisplay) {
        this.viewsDisplay = viewsDisplay;
    }

    /**
     * 实际点赞数
     */
    public void setLikes(final int likes) {
        this.likes = likes;
    }

    /**
     * 对外展示的点赞数
     */
    public void setLikesDisplay(final int likesDisplay) {
        this.likesDisplay = likesDisplay;
    }

    public void setViewDif(final int viewDif) {
        this.viewDif = viewDif;
    }

    public void setLikesDif(final int likesDif) {
        this.likesDif = likesDif;
    }

    public void setForwards(final int forwards) {
        this.forwards = forwards;
    }

    public void setCollects(final int collects) {
        this.collects = collects;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ArticleInteractiveData)) return false;
        final ArticleInteractiveData other = (ArticleInteractiveData) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getViews() != other.getViews()) return false;
        if (this.getViewsDisplay() != other.getViewsDisplay()) return false;
        if (this.getLikes() != other.getLikes()) return false;
        if (this.getLikesDisplay() != other.getLikesDisplay()) return false;
        if (this.getViewDif() != other.getViewDif()) return false;
        if (this.getLikesDif() != other.getLikesDif()) return false;
        if (this.getForwards() != other.getForwards()) return false;
        if (this.getCollects() != other.getCollects()) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$articleId = this.getArticleId();
        final Object other$articleId = other.getArticleId();
        if (this$articleId == null ? other$articleId != null : !this$articleId.equals(other$articleId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ArticleInteractiveData;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getViews();
        result = result * PRIME + this.getViewsDisplay();
        result = result * PRIME + this.getLikes();
        result = result * PRIME + this.getLikesDisplay();
        result = result * PRIME + this.getViewDif();
        result = result * PRIME + this.getLikesDif();
        result = result * PRIME + this.getForwards();
        result = result * PRIME + this.getCollects();
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $articleId = this.getArticleId();
        result = result * PRIME + ($articleId == null ? 43 : $articleId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ArticleInteractiveData(id=" + this.getId() + ", articleId=" + this.getArticleId() + ", views=" + this.getViews() + ", viewsDisplay=" + this.getViewsDisplay() + ", likes=" + this.getLikes() + ", likesDisplay=" + this.getLikesDisplay() + ", viewDif=" + this.getViewDif() + ", likesDif=" + this.getLikesDif() + ", forwards=" + this.getForwards() + ", collects=" + this.getCollects() + ")";
    }
}
