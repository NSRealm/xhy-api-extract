package com.declare.entity.dto;

/**
 * 仅用于按评审历史 id 批量补全 vote_group_id（列未迁移时对应查询会失败，由调用方捕获）
 */
public class CommentHistoryVoteGroupRow {
    private Long id;
    private Long voteGroupId;

    public CommentHistoryVoteGroupRow() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getVoteGroupId() {
        return this.voteGroupId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setVoteGroupId(final Long voteGroupId) {
        this.voteGroupId = voteGroupId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommentHistoryVoteGroupRow)) return false;
        final CommentHistoryVoteGroupRow other = (CommentHistoryVoteGroupRow) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$voteGroupId = this.getVoteGroupId();
        final Object other$voteGroupId = other.getVoteGroupId();
        if (this$voteGroupId == null ? other$voteGroupId != null : !this$voteGroupId.equals(other$voteGroupId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommentHistoryVoteGroupRow;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $voteGroupId = this.getVoteGroupId();
        result = result * PRIME + ($voteGroupId == null ? 43 : $voteGroupId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommentHistoryVoteGroupRow(id=" + this.getId() + ", voteGroupId=" + this.getVoteGroupId() + ")";
    }
}
