package com.shy.db.dto;

/**
 * @author lxl
 * @Description 评论数
 * @createTime 2023年04月03日 17:37:00
 */
public class CommentCountDto {
    private Long subjectId;
    private Integer commentCount;

    public CommentCountDto() {
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Integer getCommentCount() {
        return this.commentCount;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setCommentCount(final Integer commentCount) {
        this.commentCount = commentCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommentCountDto)) return false;
        final CommentCountDto other = (CommentCountDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$commentCount = this.getCommentCount();
        final Object other$commentCount = other.getCommentCount();
        if (this$commentCount == null ? other$commentCount != null : !this$commentCount.equals(other$commentCount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommentCountDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $commentCount = this.getCommentCount();
        result = result * PRIME + ($commentCount == null ? 43 : $commentCount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommentCountDto(subjectId=" + this.getSubjectId() + ", commentCount=" + this.getCommentCount() + ")";
    }
}
