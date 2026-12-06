package com.shy.common.dto;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 本次投票名单：应投/已投/未投 + 人员状态。
 */
public class VoteRosterInfoDto implements Serializable {
    /**
     * EQUAL-等额 DIFFERENCE-差额
     */
    private String voteType;
    private Long voteId;
    private String title;
    private Date endTime;
    private Integer totalCount;
    private Integer votedCount;
    private Integer notVotedCount;
    /**
     * 表决分组上的人数上限；差额为空/等于名单人数
     */
    private Integer voteLimit;
    /**
     * 是否允许调整（当前有效、未截止、未手动结束）
     */
    private Boolean canAdjust;
    /**
     * 不可调整原因，前端直接展示
     */
    private String message;
    private List<VoteRosterUserDto> voters;
    /**
     * 差额选举任务 id；为空表示任务缺失，前端不展示批量提醒
     */
    private Long taskId;
    /**
     * 是否可发送投票提醒（后端统一判定：差额 + 投票进行中 + 任务存在）
     */
    private Boolean canNotify;
    private static final long serialVersionUID = 1L;

    public VoteRosterInfoDto() {
    }

    /**
     * EQUAL-等额 DIFFERENCE-差额
     */
    public String getVoteType() {
        return this.voteType;
    }

    public Long getVoteId() {
        return this.voteId;
    }

    public String getTitle() {
        return this.title;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public Integer getTotalCount() {
        return this.totalCount;
    }

    public Integer getVotedCount() {
        return this.votedCount;
    }

    public Integer getNotVotedCount() {
        return this.notVotedCount;
    }

    /**
     * 表决分组上的人数上限；差额为空/等于名单人数
     */
    public Integer getVoteLimit() {
        return this.voteLimit;
    }

    /**
     * 是否允许调整（当前有效、未截止、未手动结束）
     */
    public Boolean getCanAdjust() {
        return this.canAdjust;
    }

    /**
     * 不可调整原因，前端直接展示
     */
    public String getMessage() {
        return this.message;
    }

    public List<VoteRosterUserDto> getVoters() {
        return this.voters;
    }

    /**
     * 差额选举任务 id；为空表示任务缺失，前端不展示批量提醒
     */
    public Long getTaskId() {
        return this.taskId;
    }

    /**
     * 是否可发送投票提醒（后端统一判定：差额 + 投票进行中 + 任务存在）
     */
    public Boolean getCanNotify() {
        return this.canNotify;
    }

    /**
     * EQUAL-等额 DIFFERENCE-差额
     */
    public void setVoteType(final String voteType) {
        this.voteType = voteType;
    }

    public void setVoteId(final Long voteId) {
        this.voteId = voteId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setTotalCount(final Integer totalCount) {
        this.totalCount = totalCount;
    }

    public void setVotedCount(final Integer votedCount) {
        this.votedCount = votedCount;
    }

    public void setNotVotedCount(final Integer notVotedCount) {
        this.notVotedCount = notVotedCount;
    }

    /**
     * 表决分组上的人数上限；差额为空/等于名单人数
     */
    public void setVoteLimit(final Integer voteLimit) {
        this.voteLimit = voteLimit;
    }

    /**
     * 是否允许调整（当前有效、未截止、未手动结束）
     */
    public void setCanAdjust(final Boolean canAdjust) {
        this.canAdjust = canAdjust;
    }

    /**
     * 不可调整原因，前端直接展示
     */
    public void setMessage(final String message) {
        this.message = message;
    }

    public void setVoters(final List<VoteRosterUserDto> voters) {
        this.voters = voters;
    }

    /**
     * 差额选举任务 id；为空表示任务缺失，前端不展示批量提醒
     */
    public void setTaskId(final Long taskId) {
        this.taskId = taskId;
    }

    /**
     * 是否可发送投票提醒（后端统一判定：差额 + 投票进行中 + 任务存在）
     */
    public void setCanNotify(final Boolean canNotify) {
        this.canNotify = canNotify;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoteRosterInfoDto)) return false;
        final VoteRosterInfoDto other = (VoteRosterInfoDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$voteId = this.getVoteId();
        final Object other$voteId = other.getVoteId();
        if (this$voteId == null ? other$voteId != null : !this$voteId.equals(other$voteId)) return false;
        final Object this$totalCount = this.getTotalCount();
        final Object other$totalCount = other.getTotalCount();
        if (this$totalCount == null ? other$totalCount != null : !this$totalCount.equals(other$totalCount)) return false;
        final Object this$votedCount = this.getVotedCount();
        final Object other$votedCount = other.getVotedCount();
        if (this$votedCount == null ? other$votedCount != null : !this$votedCount.equals(other$votedCount)) return false;
        final Object this$notVotedCount = this.getNotVotedCount();
        final Object other$notVotedCount = other.getNotVotedCount();
        if (this$notVotedCount == null ? other$notVotedCount != null : !this$notVotedCount.equals(other$notVotedCount)) return false;
        final Object this$voteLimit = this.getVoteLimit();
        final Object other$voteLimit = other.getVoteLimit();
        if (this$voteLimit == null ? other$voteLimit != null : !this$voteLimit.equals(other$voteLimit)) return false;
        final Object this$canAdjust = this.getCanAdjust();
        final Object other$canAdjust = other.getCanAdjust();
        if (this$canAdjust == null ? other$canAdjust != null : !this$canAdjust.equals(other$canAdjust)) return false;
        final Object this$taskId = this.getTaskId();
        final Object other$taskId = other.getTaskId();
        if (this$taskId == null ? other$taskId != null : !this$taskId.equals(other$taskId)) return false;
        final Object this$canNotify = this.getCanNotify();
        final Object other$canNotify = other.getCanNotify();
        if (this$canNotify == null ? other$canNotify != null : !this$canNotify.equals(other$canNotify)) return false;
        final Object this$voteType = this.getVoteType();
        final Object other$voteType = other.getVoteType();
        if (this$voteType == null ? other$voteType != null : !this$voteType.equals(other$voteType)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$message = this.getMessage();
        final Object other$message = other.getMessage();
        if (this$message == null ? other$message != null : !this$message.equals(other$message)) return false;
        final Object this$voters = this.getVoters();
        final Object other$voters = other.getVoters();
        if (this$voters == null ? other$voters != null : !this$voters.equals(other$voters)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoteRosterInfoDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $voteId = this.getVoteId();
        result = result * PRIME + ($voteId == null ? 43 : $voteId.hashCode());
        final Object $totalCount = this.getTotalCount();
        result = result * PRIME + ($totalCount == null ? 43 : $totalCount.hashCode());
        final Object $votedCount = this.getVotedCount();
        result = result * PRIME + ($votedCount == null ? 43 : $votedCount.hashCode());
        final Object $notVotedCount = this.getNotVotedCount();
        result = result * PRIME + ($notVotedCount == null ? 43 : $notVotedCount.hashCode());
        final Object $voteLimit = this.getVoteLimit();
        result = result * PRIME + ($voteLimit == null ? 43 : $voteLimit.hashCode());
        final Object $canAdjust = this.getCanAdjust();
        result = result * PRIME + ($canAdjust == null ? 43 : $canAdjust.hashCode());
        final Object $taskId = this.getTaskId();
        result = result * PRIME + ($taskId == null ? 43 : $taskId.hashCode());
        final Object $canNotify = this.getCanNotify();
        result = result * PRIME + ($canNotify == null ? 43 : $canNotify.hashCode());
        final Object $voteType = this.getVoteType();
        result = result * PRIME + ($voteType == null ? 43 : $voteType.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $message = this.getMessage();
        result = result * PRIME + ($message == null ? 43 : $message.hashCode());
        final Object $voters = this.getVoters();
        result = result * PRIME + ($voters == null ? 43 : $voters.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoteRosterInfoDto(voteType=" + this.getVoteType() + ", voteId=" + this.getVoteId() + ", title=" + this.getTitle() + ", endTime=" + this.getEndTime() + ", totalCount=" + this.getTotalCount() + ", votedCount=" + this.getVotedCount() + ", notVotedCount=" + this.getNotVotedCount() + ", voteLimit=" + this.getVoteLimit() + ", canAdjust=" + this.getCanAdjust() + ", message=" + this.getMessage() + ", voters=" + this.getVoters() + ", taskId=" + this.getTaskId() + ", canNotify=" + this.getCanNotify() + ")";
    }
}
