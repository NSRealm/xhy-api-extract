package com.info.entity.vo;

import java.util.ArrayList;
import java.util.List;

public class ArticleProofreadSyncVo {
    private Long taskId;
    private Integer status;
    private String message;
    private List<ArticleProofreadItemVo> items = new ArrayList<>();

    public Long getTaskId() {
        return this.taskId;
    }

    public Integer getStatus() {
        return this.status;
    }

    public String getMessage() {
        return this.message;
    }

    public List<ArticleProofreadItemVo> getItems() {
        return this.items;
    }

    public void setTaskId(final Long taskId) {
        this.taskId = taskId;
    }

    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setMessage(final String message) {
        this.message = message;
    }

    public void setItems(final List<ArticleProofreadItemVo> items) {
        this.items = items;
    }
}
