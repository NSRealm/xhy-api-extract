package com.info.entity.vo;

/**
 * 一条审校问题。只保留定位和采纳要用的字段，不存方正标引 HTML。
 */
public class ArticleProofreadItemVo {
    private String content;
    private String suggestion;
    private String context;
    private Integer operate;
    private String inspectType;
    private String errorCategory;
    private String paragraphIndex;
    private String offset;

    public String getContent() {
        return this.content;
    }

    public String getSuggestion() {
        return this.suggestion;
    }

    public String getContext() {
        return this.context;
    }

    public Integer getOperate() {
        return this.operate;
    }

    public String getInspectType() {
        return this.inspectType;
    }

    public String getErrorCategory() {
        return this.errorCategory;
    }

    public String getParagraphIndex() {
        return this.paragraphIndex;
    }

    public String getOffset() {
        return this.offset;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setSuggestion(final String suggestion) {
        this.suggestion = suggestion;
    }

    public void setContext(final String context) {
        this.context = context;
    }

    public void setOperate(final Integer operate) {
        this.operate = operate;
    }

    public void setInspectType(final String inspectType) {
        this.inspectType = inspectType;
    }

    public void setErrorCategory(final String errorCategory) {
        this.errorCategory = errorCategory;
    }

    public void setParagraphIndex(final String paragraphIndex) {
        this.paragraphIndex = paragraphIndex;
    }

    public void setOffset(final String offset) {
        this.offset = offset;
    }
}
