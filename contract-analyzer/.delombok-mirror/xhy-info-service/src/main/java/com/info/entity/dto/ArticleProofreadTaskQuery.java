package com.info.entity.dto;

public class ArticleProofreadTaskQuery {
    private Integer shId;
    private Integer branchId;
    private String title;
    private Integer status;
    private Integer triggerType;
    private Integer page;
    private Integer size;

    public Integer getShId() {
        return this.shId;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public String getTitle() {
        return this.title;
    }

    public Integer getStatus() {
        return this.status;
    }

    public Integer getTriggerType() {
        return this.triggerType;
    }

    public Integer getPage() {
        return this.page;
    }

    public Integer getSize() {
        return this.size;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setTriggerType(final Integer triggerType) {
        this.triggerType = triggerType;
    }

    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setSize(final Integer size) {
        this.size = size;
    }
}
