package com.shy.db.vo;

import java.util.Date;

/**
 * 兼容小程序专家入库字段的实体
 */
public class ZpMemberFieldVo {
    private Long id;
    private String field;
    private Boolean fixed;
    private String name;
    private Boolean onShow;
    private String options;
    private Integer pageNum;
    private String paramType;
    private Boolean required;
    private Integer shId;
    private Integer sortOrder;
    private Integer sourceId;
    private String subjectId;
    private Integer subjectType;
    private Date createTime;
    private Date updateTime;
    private Boolean deleted;

    public void setId(final Long id) {
        this.id = id;
    }

    public void setField(final String field) {
        this.field = field;
    }

    public void setFixed(final Boolean fixed) {
        this.fixed = fixed;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setOnShow(final Boolean onShow) {
        this.onShow = onShow;
    }

    public void setOptions(final String options) {
        this.options = options;
    }

    public void setPageNum(final Integer pageNum) {
        this.pageNum = pageNum;
    }

    public void setParamType(final String paramType) {
        this.paramType = paramType;
    }

    public void setRequired(final Boolean required) {
        this.required = required;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setSourceId(final Integer sourceId) {
        this.sourceId = sourceId;
    }

    public void setSubjectId(final String subjectId) {
        this.subjectId = subjectId;
    }

    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public Long getId() {
        return this.id;
    }

    public String getField() {
        return this.field;
    }

    public Boolean getFixed() {
        return this.fixed;
    }

    public String getName() {
        return this.name;
    }

    public Boolean getOnShow() {
        return this.onShow;
    }

    public String getOptions() {
        return this.options;
    }

    public Integer getPageNum() {
        return this.pageNum;
    }

    public String getParamType() {
        return this.paramType;
    }

    public Boolean getRequired() {
        return this.required;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Integer getSourceId() {
        return this.sourceId;
    }

    public String getSubjectId() {
        return this.subjectId;
    }

    public Integer getSubjectType() {
        return this.subjectType;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }
}
