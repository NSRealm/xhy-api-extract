package com.info.entity.dto;

public class ArticleProofreadSyncRequest {
    private Integer articleId;
    private String html;

    public Integer getArticleId() {
        return this.articleId;
    }

    public String getHtml() {
        return this.html;
    }

    public void setArticleId(final Integer articleId) {
        this.articleId = articleId;
    }

    public void setHtml(final String html) {
        this.html = html;
    }
}
