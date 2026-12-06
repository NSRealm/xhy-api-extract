package com.shy.common.dto;

import java.io.Serializable;
import java.util.Date;

/**
 * 本次投票名单中的投票人。
 */
public class VoteRosterUserDto implements Serializable {
    private Long userId;
    private String username;
    /**
     * 0-未投 1-已投
     */
    private Integer status;
    /**
     * 任务执行人 id；差额投票用于单人提醒，为空表示任务缺失/无法通知
     */
    private Long executorId;
    /**
     * 已投时间（xhy_election_commit_record.create_time）；未投为空
     */
    private Date voteTime;
    /**
     * 最近一次提醒时间（差额投票，取任务通知消息的最近一条）；未提醒为空
     */
    private Date lastNoticeTime;
    private static final long serialVersionUID = 1L;

    public VoteRosterUserDto() {
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getUsername() {
        return this.username;
    }

    /**
     * 0-未投 1-已投
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 任务执行人 id；差额投票用于单人提醒，为空表示任务缺失/无法通知
     */
    public Long getExecutorId() {
        return this.executorId;
    }

    /**
     * 已投时间（xhy_election_commit_record.create_time）；未投为空
     */
    public Date getVoteTime() {
        return this.voteTime;
    }

    /**
     * 最近一次提醒时间（差额投票，取任务通知消息的最近一条）；未提醒为空
     */
    public Date getLastNoticeTime() {
        return this.lastNoticeTime;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 0-未投 1-已投
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * 任务执行人 id；差额投票用于单人提醒，为空表示任务缺失/无法通知
     */
    public void setExecutorId(final Long executorId) {
        this.executorId = executorId;
    }

    /**
     * 已投时间（xhy_election_commit_record.create_time）；未投为空
     */
    public void setVoteTime(final Date voteTime) {
        this.voteTime = voteTime;
    }

    /**
     * 最近一次提醒时间（差额投票，取任务通知消息的最近一条）；未提醒为空
     */
    public void setLastNoticeTime(final Date lastNoticeTime) {
        this.lastNoticeTime = lastNoticeTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoteRosterUserDto)) return false;
        final VoteRosterUserDto other = (VoteRosterUserDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$executorId = this.getExecutorId();
        final Object other$executorId = other.getExecutorId();
        if (this$executorId == null ? other$executorId != null : !this$executorId.equals(other$executorId)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$voteTime = this.getVoteTime();
        final Object other$voteTime = other.getVoteTime();
        if (this$voteTime == null ? other$voteTime != null : !this$voteTime.equals(other$voteTime)) return false;
        final Object this$lastNoticeTime = this.getLastNoticeTime();
        final Object other$lastNoticeTime = other.getLastNoticeTime();
        if (this$lastNoticeTime == null ? other$lastNoticeTime != null : !this$lastNoticeTime.equals(other$lastNoticeTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoteRosterUserDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $executorId = this.getExecutorId();
        result = result * PRIME + ($executorId == null ? 43 : $executorId.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $voteTime = this.getVoteTime();
        result = result * PRIME + ($voteTime == null ? 43 : $voteTime.hashCode());
        final Object $lastNoticeTime = this.getLastNoticeTime();
        result = result * PRIME + ($lastNoticeTime == null ? 43 : $lastNoticeTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoteRosterUserDto(userId=" + this.getUserId() + ", username=" + this.getUsername() + ", status=" + this.getStatus() + ", executorId=" + this.getExecutorId() + ", voteTime=" + this.getVoteTime() + ", lastNoticeTime=" + this.getLastNoticeTime() + ")";
    }
}
