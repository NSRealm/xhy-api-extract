package com.es.entity.es.member;

/**
 * 会员搜索请求DTO
 */
public class MemberSearchRequest {
    private Integer shId;
    /**
     * 关键词搜索（全文搜索）
     */
    private String keyword;
    /**
     * 是否高亮显示
     */
    private Boolean highlight = true;
    /**
     * 页码（从0开始）
     */
    private Integer pageNum = 0;
    /**
     * 每页大小
     */
    private Integer pageSize = 20;

    public MemberSearchRequest() {
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 关键词搜索（全文搜索）
     */
    public String getKeyword() {
        return this.keyword;
    }

    /**
     * 是否高亮显示
     */
    public Boolean getHighlight() {
        return this.highlight;
    }

    /**
     * 页码（从0开始）
     */
    public Integer getPageNum() {
        return this.pageNum;
    }

    /**
     * 每页大小
     */
    public Integer getPageSize() {
        return this.pageSize;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 关键词搜索（全文搜索）
     */
    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    /**
     * 是否高亮显示
     */
    public void setHighlight(final Boolean highlight) {
        this.highlight = highlight;
    }

    /**
     * 页码（从0开始）
     */
    public void setPageNum(final Integer pageNum) {
        this.pageNum = pageNum;
    }

    /**
     * 每页大小
     */
    public void setPageSize(final Integer pageSize) {
        this.pageSize = pageSize;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberSearchRequest)) return false;
        final MemberSearchRequest other = (MemberSearchRequest) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$highlight = this.getHighlight();
        final Object other$highlight = other.getHighlight();
        if (this$highlight == null ? other$highlight != null : !this$highlight.equals(other$highlight)) return false;
        final Object this$pageNum = this.getPageNum();
        final Object other$pageNum = other.getPageNum();
        if (this$pageNum == null ? other$pageNum != null : !this$pageNum.equals(other$pageNum)) return false;
        final Object this$pageSize = this.getPageSize();
        final Object other$pageSize = other.getPageSize();
        if (this$pageSize == null ? other$pageSize != null : !this$pageSize.equals(other$pageSize)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberSearchRequest;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $highlight = this.getHighlight();
        result = result * PRIME + ($highlight == null ? 43 : $highlight.hashCode());
        final Object $pageNum = this.getPageNum();
        result = result * PRIME + ($pageNum == null ? 43 : $pageNum.hashCode());
        final Object $pageSize = this.getPageSize();
        result = result * PRIME + ($pageSize == null ? 43 : $pageSize.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberSearchRequest(shId=" + this.getShId() + ", keyword=" + this.getKeyword() + ", highlight=" + this.getHighlight() + ", pageNum=" + this.getPageNum() + ", pageSize=" + this.getPageSize() + ")";
    }
}
