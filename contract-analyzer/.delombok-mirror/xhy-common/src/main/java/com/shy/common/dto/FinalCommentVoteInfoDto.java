package com.shy.common.dto;

import java.io.Serializable;
import java.util.List;

public class FinalCommentVoteInfoDto implements Serializable {
    private FinalCommentVoteGroupDto group;
    private List<FinalCommentVoteItemDto> votes;
    private static final long serialVersionUID = 1L;

    public FinalCommentVoteInfoDto() {
    }

    public FinalCommentVoteGroupDto getGroup() {
        return this.group;
    }

    public List<FinalCommentVoteItemDto> getVotes() {
        return this.votes;
    }

    public void setGroup(final FinalCommentVoteGroupDto group) {
        this.group = group;
    }

    public void setVotes(final List<FinalCommentVoteItemDto> votes) {
        this.votes = votes;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FinalCommentVoteInfoDto)) return false;
        final FinalCommentVoteInfoDto other = (FinalCommentVoteInfoDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$group = this.getGroup();
        final Object other$group = other.getGroup();
        if (this$group == null ? other$group != null : !this$group.equals(other$group)) return false;
        final Object this$votes = this.getVotes();
        final Object other$votes = other.getVotes();
        if (this$votes == null ? other$votes != null : !this$votes.equals(other$votes)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FinalCommentVoteInfoDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $group = this.getGroup();
        result = result * PRIME + ($group == null ? 43 : $group.hashCode());
        final Object $votes = this.getVotes();
        result = result * PRIME + ($votes == null ? 43 : $votes.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FinalCommentVoteInfoDto(group=" + this.getGroup() + ", votes=" + this.getVotes() + ")";
    }
}
