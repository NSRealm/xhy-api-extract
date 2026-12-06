package com.shy.db.vo;

import java.io.Serializable;

/**
 * 「主题id → 申请数量」统计行（Mapper 批量统计用，禁止在主题列表循环里逐条计数）。
 */
public class TopicApplyCountVo implements Serializable {
    /**
     * 主题id
     */
    private Long topicId;
    /**
     * 该主题下的申请数
     */
    private Integer applyCount;
    private static final long serialVersionUID = 1L;

    public TopicApplyCountVo() {
    }

    /**
     * 主题id
     */
    public Long getTopicId() {
        return this.topicId;
    }

    /**
     * 该主题下的申请数
     */
    public Integer getApplyCount() {
        return this.applyCount;
    }

    /**
     * 主题id
     */
    public void setTopicId(final Long topicId) {
        this.topicId = topicId;
    }

    /**
     * 该主题下的申请数
     */
    public void setApplyCount(final Integer applyCount) {
        this.applyCount = applyCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TopicApplyCountVo)) return false;
        final TopicApplyCountVo other = (TopicApplyCountVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$topicId = this.getTopicId();
        final Object other$topicId = other.getTopicId();
        if (this$topicId == null ? other$topicId != null : !this$topicId.equals(other$topicId)) return false;
        final Object this$applyCount = this.getApplyCount();
        final Object other$applyCount = other.getApplyCount();
        if (this$applyCount == null ? other$applyCount != null : !this$applyCount.equals(other$applyCount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TopicApplyCountVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $topicId = this.getTopicId();
        result = result * PRIME + ($topicId == null ? 43 : $topicId.hashCode());
        final Object $applyCount = this.getApplyCount();
        result = result * PRIME + ($applyCount == null ? 43 : $applyCount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TopicApplyCountVo(topicId=" + this.getTopicId() + ", applyCount=" + this.getApplyCount() + ")";
    }
}
