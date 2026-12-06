package com.shy.common.dto;

import java.io.Serializable;

/**
 * 专家表决用户投票明细
 */
public class FinalCommentVoteUserDto implements Serializable {
    /**
     * 表决ID
     */
    private Long voteId;
    /**
     * 专家用户ID
     */
    private Long userId;
    /**
     * 专家姓名
     */
    private String username;
    /**
     * 表决状态：1-赞成 2-反对 3-弃权
     */
    private Integer voteStatus;
    private static final long serialVersionUID = 1L;

    public FinalCommentVoteUserDto() {
    }

    /**
     * 表决ID
     */
    public Long getVoteId() {
        return this.voteId;
    }

    /**
     * 专家用户ID
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 专家姓名
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 表决状态：1-赞成 2-反对 3-弃权
     */
    public Integer getVoteStatus() {
        return this.voteStatus;
    }

    /**
     * 表决ID
     */
    public void setVoteId(final Long voteId) {
        this.voteId = voteId;
    }

    /**
     * 专家用户ID
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 专家姓名
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 表决状态：1-赞成 2-反对 3-弃权
     */
    public void setVoteStatus(final Integer voteStatus) {
        this.voteStatus = voteStatus;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FinalCommentVoteUserDto)) return false;
        final FinalCommentVoteUserDto other = (FinalCommentVoteUserDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$voteId = this.getVoteId();
        final Object other$voteId = other.getVoteId();
        if (this$voteId == null ? other$voteId != null : !this$voteId.equals(other$voteId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$voteStatus = this.getVoteStatus();
        final Object other$voteStatus = other.getVoteStatus();
        if (this$voteStatus == null ? other$voteStatus != null : !this$voteStatus.equals(other$voteStatus)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FinalCommentVoteUserDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $voteId = this.getVoteId();
        result = result * PRIME + ($voteId == null ? 43 : $voteId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $voteStatus = this.getVoteStatus();
        result = result * PRIME + ($voteStatus == null ? 43 : $voteStatus.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FinalCommentVoteUserDto(voteId=" + this.getVoteId() + ", userId=" + this.getUserId() + ", username=" + this.getUsername() + ", voteStatus=" + this.getVoteStatus() + ")";
    }
}
