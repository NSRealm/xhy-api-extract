package com.info.entity.dto;

import java.util.List;

public class ArticleProofreadBatchRequest {
    private List<Integer> articleIds;

    public List<Integer> getArticleIds() {
        return this.articleIds;
    }

    public void setArticleIds(final List<Integer> articleIds) {
        this.articleIds = articleIds;
    }
}
