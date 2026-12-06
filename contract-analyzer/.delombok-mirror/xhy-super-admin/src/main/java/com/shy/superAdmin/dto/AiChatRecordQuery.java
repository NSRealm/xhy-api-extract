package com.shy.superAdmin.dto;

/**
 * 会话记录列表的查询条件（超管页面 → 超管后端，超管后端再原样转给 agent 内部接口）。
 * <p>
 * 全部可选；时间范围不传时由 agent 侧按"默认近 7 天"收敛（聚合与关键词模糊匹配都需要限流）。
 */
public class AiChatRecordQuery {
    /**
     * 商会 id（不传则查全平台，超管权限）
     */
    private Integer shId;
    /**
     * 用户 id
     */
    private Long userId;
    /**
     * 会话 id
     */
    private String conversationId;
    /**
     * 关键词（模糊匹配对话原文）
     */
    private String keyword;
    /**
     * 1=只看**无异常轮次**的会话 2=只看**含异常轮次**的会话（会话级语义）
     */
    private Integer status;
    /**
     * true=只看**至少一轮调用过工具**的会话；false=只看**整段会话都没调工具**的；不传=不限
     */
    private Boolean hasToolCalls;
    /**
     * 起始日期（yyyy-MM-dd）：筛「会话最后活跃时间」，不裁剪会话统计
     */
    private String startTime;
    /**
     * 截止日期（yyyy-MM-dd，含当天）
     */
    private String endTime;
    /**
     * 页码（从 1 开始）
     */
    private Integer page;
    /**
     * 每页会话数
     */
    private Integer size;

    public AiChatRecordQuery() {
    }

    /**
     * 商会 id（不传则查全平台，超管权限）
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 用户 id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 会话 id
     */
    public String getConversationId() {
        return this.conversationId;
    }

    /**
     * 关键词（模糊匹配对话原文）
     */
    public String getKeyword() {
        return this.keyword;
    }

    /**
     * 1=只看**无异常轮次**的会话 2=只看**含异常轮次**的会话（会话级语义）
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * true=只看**至少一轮调用过工具**的会话；false=只看**整段会话都没调工具**的；不传=不限
     */
    public Boolean getHasToolCalls() {
        return this.hasToolCalls;
    }

    /**
     * 起始日期（yyyy-MM-dd）：筛「会话最后活跃时间」，不裁剪会话统计
     */
    public String getStartTime() {
        return this.startTime;
    }

    /**
     * 截止日期（yyyy-MM-dd，含当天）
     */
    public String getEndTime() {
        return this.endTime;
    }

    /**
     * 页码（从 1 开始）
     */
    public Integer getPage() {
        return this.page;
    }

    /**
     * 每页会话数
     */
    public Integer getSize() {
        return this.size;
    }

    /**
     * 商会 id（不传则查全平台，超管权限）
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 用户 id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 会话 id
     */
    public void setConversationId(final String conversationId) {
        this.conversationId = conversationId;
    }

    /**
     * 关键词（模糊匹配对话原文）
     */
    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    /**
     * 1=只看**无异常轮次**的会话 2=只看**含异常轮次**的会话（会话级语义）
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * true=只看**至少一轮调用过工具**的会话；false=只看**整段会话都没调工具**的；不传=不限
     */
    public void setHasToolCalls(final Boolean hasToolCalls) {
        this.hasToolCalls = hasToolCalls;
    }

    /**
     * 起始日期（yyyy-MM-dd）：筛「会话最后活跃时间」，不裁剪会话统计
     */
    public void setStartTime(final String startTime) {
        this.startTime = startTime;
    }

    /**
     * 截止日期（yyyy-MM-dd，含当天）
     */
    public void setEndTime(final String endTime) {
        this.endTime = endTime;
    }

    /**
     * 页码（从 1 开始）
     */
    public void setPage(final Integer page) {
        this.page = page;
    }

    /**
     * 每页会话数
     */
    public void setSize(final Integer size) {
        this.size = size;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AiChatRecordQuery)) return false;
        final AiChatRecordQuery other = (AiChatRecordQuery) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$hasToolCalls = this.getHasToolCalls();
        final Object other$hasToolCalls = other.getHasToolCalls();
        if (this$hasToolCalls == null ? other$hasToolCalls != null : !this$hasToolCalls.equals(other$hasToolCalls)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$conversationId = this.getConversationId();
        final Object other$conversationId = other.getConversationId();
        if (this$conversationId == null ? other$conversationId != null : !this$conversationId.equals(other$conversationId)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AiChatRecordQuery;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $hasToolCalls = this.getHasToolCalls();
        result = result * PRIME + ($hasToolCalls == null ? 43 : $hasToolCalls.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $conversationId = this.getConversationId();
        result = result * PRIME + ($conversationId == null ? 43 : $conversationId.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AiChatRecordQuery(shId=" + this.getShId() + ", userId=" + this.getUserId() + ", conversationId=" + this.getConversationId() + ", keyword=" + this.getKeyword() + ", status=" + this.getStatus() + ", hasToolCalls=" + this.getHasToolCalls() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", page=" + this.getPage() + ", size=" + this.getSize() + ")";
    }
}
