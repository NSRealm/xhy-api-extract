package com.info.entity.vo;

import com.info.entity.bo.XhyArticleBo;
import java.util.List;

public class CategoryArticleVo {
    private Integer categorySn;
    private String categoryName;
    private List<XhyArticleBo> articles;

    public CategoryArticleVo() {
    }

    public Integer getCategorySn() {
        return this.categorySn;
    }

    public String getCategoryName() {
        return this.categoryName;
    }

    public List<XhyArticleBo> getArticles() {
        return this.articles;
    }

    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    public void setCategoryName(final String categoryName) {
        this.categoryName = categoryName;
    }

    public void setArticles(final List<XhyArticleBo> articles) {
        this.articles = articles;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CategoryArticleVo)) return false;
        final CategoryArticleVo other = (CategoryArticleVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$categoryName = this.getCategoryName();
        final Object other$categoryName = other.getCategoryName();
        if (this$categoryName == null ? other$categoryName != null : !this$categoryName.equals(other$categoryName)) return false;
        final Object this$articles = this.getArticles();
        final Object other$articles = other.getArticles();
        if (this$articles == null ? other$articles != null : !this$articles.equals(other$articles)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CategoryArticleVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $categoryName = this.getCategoryName();
        result = result * PRIME + ($categoryName == null ? 43 : $categoryName.hashCode());
        final Object $articles = this.getArticles();
        result = result * PRIME + ($articles == null ? 43 : $articles.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CategoryArticleVo(categorySn=" + this.getCategorySn() + ", categoryName=" + this.getCategoryName() + ", articles=" + this.getArticles() + ")";
    }
}
