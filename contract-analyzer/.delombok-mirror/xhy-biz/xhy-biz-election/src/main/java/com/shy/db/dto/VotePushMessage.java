package com.shy.db.dto;

import com.shy.db.entity.ZpVote;

/**
 * @author lxl
 * @Description 表决结果推送
 * @createTime 2023年01月10日 10:51:00
 */
public class VotePushMessage {
    private Long voteId;
    private Integer status;
    private Integer passTicketCount;
    private Integer rejectTicketCount;
    private Integer dropTicketCount;
    private ZpVote vote;

    public VotePushMessage(Long voteId, Integer status) {
        this.voteId = voteId;
        this.status = status;
    }

    public VotePushMessage(Long voteId, ZpVote vote) {
        this.voteId = voteId;
        this.vote = vote;
    }

    public VotePushMessage(Long voteId, Integer status, Integer passTicketCount, Integer rejectTicketCount, Integer dropTicketCount) {
        this.voteId = voteId;
        this.status = status;
        this.passTicketCount = passTicketCount;
        this.rejectTicketCount = rejectTicketCount;
        this.dropTicketCount = dropTicketCount;
    }

    public Long getVoteId() {
        return this.voteId;
    }

    public Integer getStatus() {
        return this.status;
    }

    public Integer getPassTicketCount() {
        return this.passTicketCount;
    }

    public Integer getRejectTicketCount() {
        return this.rejectTicketCount;
    }

    public Integer getDropTicketCount() {
        return this.dropTicketCount;
    }

    public ZpVote getVote() {
        return this.vote;
    }

    public void setVoteId(final Long voteId) {
        this.voteId = voteId;
    }

    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setPassTicketCount(final Integer passTicketCount) {
        this.passTicketCount = passTicketCount;
    }

    public void setRejectTicketCount(final Integer rejectTicketCount) {
        this.rejectTicketCount = rejectTicketCount;
    }

    public void setDropTicketCount(final Integer dropTicketCount) {
        this.dropTicketCount = dropTicketCount;
    }

    public void setVote(final ZpVote vote) {
        this.vote = vote;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VotePushMessage)) return false;
        final VotePushMessage other = (VotePushMessage) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$voteId = this.getVoteId();
        final Object other$voteId = other.getVoteId();
        if (this$voteId == null ? other$voteId != null : !this$voteId.equals(other$voteId)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$passTicketCount = this.getPassTicketCount();
        final Object other$passTicketCount = other.getPassTicketCount();
        if (this$passTicketCount == null ? other$passTicketCount != null : !this$passTicketCount.equals(other$passTicketCount)) return false;
        final Object this$rejectTicketCount = this.getRejectTicketCount();
        final Object other$rejectTicketCount = other.getRejectTicketCount();
        if (this$rejectTicketCount == null ? other$rejectTicketCount != null : !this$rejectTicketCount.equals(other$rejectTicketCount)) return false;
        final Object this$dropTicketCount = this.getDropTicketCount();
        final Object other$dropTicketCount = other.getDropTicketCount();
        if (this$dropTicketCount == null ? other$dropTicketCount != null : !this$dropTicketCount.equals(other$dropTicketCount)) return false;
        final Object this$vote = this.getVote();
        final Object other$vote = other.getVote();
        if (this$vote == null ? other$vote != null : !this$vote.equals(other$vote)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VotePushMessage;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $voteId = this.getVoteId();
        result = result * PRIME + ($voteId == null ? 43 : $voteId.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $passTicketCount = this.getPassTicketCount();
        result = result * PRIME + ($passTicketCount == null ? 43 : $passTicketCount.hashCode());
        final Object $rejectTicketCount = this.getRejectTicketCount();
        result = result * PRIME + ($rejectTicketCount == null ? 43 : $rejectTicketCount.hashCode());
        final Object $dropTicketCount = this.getDropTicketCount();
        result = result * PRIME + ($dropTicketCount == null ? 43 : $dropTicketCount.hashCode());
        final Object $vote = this.getVote();
        result = result * PRIME + ($vote == null ? 43 : $vote.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VotePushMessage(voteId=" + this.getVoteId() + ", status=" + this.getStatus() + ", passTicketCount=" + this.getPassTicketCount() + ", rejectTicketCount=" + this.getRejectTicketCount() + ", dropTicketCount=" + this.getDropTicketCount() + ", vote=" + this.getVote() + ")";
    }
}
