package com.info.entity.vo;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ArticleProofreadDetailVo {
    private Long id;
    private Integer articleId;
    private String articleTitle;
    private Integer triggerType;
    private Integer status;
    private Integer itemCount;
    private String operatorName;
    private Date createTime;
    private String failMessage;
    private String message;
    private List<ArticleProofreadItemVo> items = new ArrayList<>();

    public Long getId() {
        return this.id;
    }

    public Integer getArticleId() {
        return this.articleId;
    }

    public String getArticleTitle() {
        return this.articleTitle;
    }

    public Integer getTriggerType() {
        return this.triggerType;
    }

    public Integer getStatus() {
        return this.status;
    }

    public Integer getItemCount() {
        return this.itemCount;
    }

    public String getOperatorName() {
        return this.operatorName;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public String getFailMessage() {
        return this.failMessage;
    }

    public String getMessage() {
        return this.message;
    }

    public List<ArticleProofreadItemVo> getItems() {
        return this.items;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setArticleId(final Integer articleId) {
        this.articleId = articleId;
    }

    public void setArticleTitle(final String articleTitle) {
        this.articleTitle = articleTitle;
    }

    public void setTriggerType(final Integer triggerType) {
        this.triggerType = triggerType;
    }

    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setItemCount(final Integer itemCount) {
        this.itemCount = itemCount;
    }

    public void setOperatorName(final String operatorName) {
        this.operatorName = operatorName;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setFailMessage(final String failMessage) {
        this.failMessage = failMessage;
    }

    public void setMessage(final String message) {
        this.message = message;
    }

    public void setItems(final List<ArticleProofreadItemVo> items) {
        this.items = items;
    }
}
