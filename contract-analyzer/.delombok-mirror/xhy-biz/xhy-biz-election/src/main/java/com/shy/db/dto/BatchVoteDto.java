package com.shy.db.dto;

import com.shy.common.itfc.TaskCommitSupport;
import com.shy.db.entity.ZpVoteUser;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description 批量提交表决dto
 * @createTime 2025年01月08日 11:42:00
 */
public class BatchVoteDto implements TaskCommitSupport {
    /**
     * 投票人：由 Controller 按登录态覆盖（小程序的请求体值会被忽略），
     * 这里保留非空校验只为兼容既有前端仍会传该字段
     */
    @NotNull(message = "userId不能为空")
    private Long userId;
    @NotEmpty(message = "voteUsers不能为空")
    @Valid
    private List<ZpVoteUser> voteUsers;
    @NotNull(message = "shId不能为空")
    private Integer shId;
    private Long executorId;
    private Long memberId;
    private Long memberOfferId;


    public static class BatchVoteDtoBuilder {
        private Long userId;
        private List<ZpVoteUser> voteUsers;
        private Integer shId;
        private Long executorId;
        private Long memberId;
        private Long memberOfferId;

        BatchVoteDtoBuilder() {
        }

        /**
         * 投票人：由 Controller 按登录态覆盖（小程序的请求体值会被忽略），
         * 这里保留非空校验只为兼容既有前端仍会传该字段
         * @return {@code this}.
         */
        public BatchVoteDto.BatchVoteDtoBuilder userId(final Long userId) {
            this.userId = userId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public BatchVoteDto.BatchVoteDtoBuilder voteUsers(final List<ZpVoteUser> voteUsers) {
            this.voteUsers = voteUsers;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public BatchVoteDto.BatchVoteDtoBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public BatchVoteDto.BatchVoteDtoBuilder executorId(final Long executorId) {
            this.executorId = executorId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public BatchVoteDto.BatchVoteDtoBuilder memberId(final Long memberId) {
            this.memberId = memberId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public BatchVoteDto.BatchVoteDtoBuilder memberOfferId(final Long memberOfferId) {
            this.memberOfferId = memberOfferId;
            return this;
        }

        public BatchVoteDto build() {
            return new BatchVoteDto(this.userId, this.voteUsers, this.shId, this.executorId, this.memberId, this.memberOfferId);
        }

        @Override
        public String toString() {
            return "BatchVoteDto.BatchVoteDtoBuilder(userId=" + this.userId + ", voteUsers=" + this.voteUsers + ", shId=" + this.shId + ", executorId=" + this.executorId + ", memberId=" + this.memberId + ", memberOfferId=" + this.memberOfferId + ")";
        }
    }

    public static BatchVoteDto.BatchVoteDtoBuilder builder() {
        return new BatchVoteDto.BatchVoteDtoBuilder();
    }

    /**
     * 投票人：由 Controller 按登录态覆盖（小程序的请求体值会被忽略），
     * 这里保留非空校验只为兼容既有前端仍会传该字段
     */
    public Long getUserId() {
        return this.userId;
    }

    public List<ZpVoteUser> getVoteUsers() {
        return this.voteUsers;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getExecutorId() {
        return this.executorId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getMemberOfferId() {
        return this.memberOfferId;
    }

    /**
     * 投票人：由 Controller 按登录态覆盖（小程序的请求体值会被忽略），
     * 这里保留非空校验只为兼容既有前端仍会传该字段
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setVoteUsers(final List<ZpVoteUser> voteUsers) {
        this.voteUsers = voteUsers;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setExecutorId(final Long executorId) {
        this.executorId = executorId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setMemberOfferId(final Long memberOfferId) {
        this.memberOfferId = memberOfferId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BatchVoteDto)) return false;
        final BatchVoteDto other = (BatchVoteDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$executorId = this.getExecutorId();
        final Object other$executorId = other.getExecutorId();
        if (this$executorId == null ? other$executorId != null : !this$executorId.equals(other$executorId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$memberOfferId = this.getMemberOfferId();
        final Object other$memberOfferId = other.getMemberOfferId();
        if (this$memberOfferId == null ? other$memberOfferId != null : !this$memberOfferId.equals(other$memberOfferId)) return false;
        final Object this$voteUsers = this.getVoteUsers();
        final Object other$voteUsers = other.getVoteUsers();
        if (this$voteUsers == null ? other$voteUsers != null : !this$voteUsers.equals(other$voteUsers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BatchVoteDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $executorId = this.getExecutorId();
        result = result * PRIME + ($executorId == null ? 43 : $executorId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $memberOfferId = this.getMemberOfferId();
        result = result * PRIME + ($memberOfferId == null ? 43 : $memberOfferId.hashCode());
        final Object $voteUsers = this.getVoteUsers();
        result = result * PRIME + ($voteUsers == null ? 43 : $voteUsers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BatchVoteDto(userId=" + this.getUserId() + ", voteUsers=" + this.getVoteUsers() + ", shId=" + this.getShId() + ", executorId=" + this.getExecutorId() + ", memberId=" + this.getMemberId() + ", memberOfferId=" + this.getMemberOfferId() + ")";
    }

    public BatchVoteDto() {
    }

    public BatchVoteDto(final Long userId, final List<ZpVoteUser> voteUsers, final Integer shId, final Long executorId, final Long memberId, final Long memberOfferId) {
        this.userId = userId;
        this.voteUsers = voteUsers;
        this.shId = shId;
        this.executorId = executorId;
        this.memberId = memberId;
        this.memberOfferId = memberOfferId;
    }
}
