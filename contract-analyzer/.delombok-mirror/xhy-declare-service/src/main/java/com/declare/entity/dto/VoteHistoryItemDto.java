package com.declare.entity.dto;

import java.io.Serializable;
import java.util.Date;

/**
 * 表决历史列表项
 *
 * @author
 * @since 2026-07-27
 */
public class VoteHistoryItemDto implements Serializable {
    private Long voteGroupId;
    /**
     * 表决分组名称
     */
    private String groupName;
    /**
     * 表决分组创建时间
     */
    private Date createTime;
    /**
     * 投票开始时间
     */
    private Date startTime;
    /**
     * 投票截止时间
     */
    private Date endTime;
    /**
     * 表决事项数量
     */
    private Integer voteItemCount;
    /**
     * 投票人数
     */
    private Integer voterCount;
    /**
     * 表决人（用户组/专家组名称）
     */
    private String voterGroupName;
    /**
     * 状态文本：进行中 / 已结束
     */
    private String statusText;
    private static final long serialVersionUID = 1L;

    public VoteHistoryItemDto() {
    }

    public Long getVoteGroupId() {
        return this.voteGroupId;
    }

    /**
     * 表决分组名称
     */
    public String getGroupName() {
        return this.groupName;
    }

    /**
     * 表决分组创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 投票开始时间
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 投票截止时间
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 表决事项数量
     */
    public Integer getVoteItemCount() {
        return this.voteItemCount;
    }

    /**
     * 投票人数
     */
    public Integer getVoterCount() {
        return this.voterCount;
    }

    /**
     * 表决人（用户组/专家组名称）
     */
    public String getVoterGroupName() {
        return this.voterGroupName;
    }

    /**
     * 状态文本：进行中 / 已结束
     */
    public String getStatusText() {
        return this.statusText;
    }

    public void setVoteGroupId(final Long voteGroupId) {
        this.voteGroupId = voteGroupId;
    }

    /**
     * 表决分组名称
     */
    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    /**
     * 表决分组创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 投票开始时间
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 投票截止时间
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 表决事项数量
     */
    public void setVoteItemCount(final Integer voteItemCount) {
        this.voteItemCount = voteItemCount;
    }

    /**
     * 投票人数
     */
    public void setVoterCount(final Integer voterCount) {
        this.voterCount = voterCount;
    }

    /**
     * 表决人（用户组/专家组名称）
     */
    public void setVoterGroupName(final String voterGroupName) {
        this.voterGroupName = voterGroupName;
    }

    /**
     * 状态文本：进行中 / 已结束
     */
    public void setStatusText(final String statusText) {
        this.statusText = statusText;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoteHistoryItemDto)) return false;
        final VoteHistoryItemDto other = (VoteHistoryItemDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$voteGroupId = this.getVoteGroupId();
        final Object other$voteGroupId = other.getVoteGroupId();
        if (this$voteGroupId == null ? other$voteGroupId != null : !this$voteGroupId.equals(other$voteGroupId)) return false;
        final Object this$voteItemCount = this.getVoteItemCount();
        final Object other$voteItemCount = other.getVoteItemCount();
        if (this$voteItemCount == null ? other$voteItemCount != null : !this$voteItemCount.equals(other$voteItemCount)) return false;
        final Object this$voterCount = this.getVoterCount();
        final Object other$voterCount = other.getVoterCount();
        if (this$voterCount == null ? other$voterCount != null : !this$voterCount.equals(other$voterCount)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$voterGroupName = this.getVoterGroupName();
        final Object other$voterGroupName = other.getVoterGroupName();
        if (this$voterGroupName == null ? other$voterGroupName != null : !this$voterGroupName.equals(other$voterGroupName)) return false;
        final Object this$statusText = this.getStatusText();
        final Object other$statusText = other.getStatusText();
        if (this$statusText == null ? other$statusText != null : !this$statusText.equals(other$statusText)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoteHistoryItemDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $voteGroupId = this.getVoteGroupId();
        result = result * PRIME + ($voteGroupId == null ? 43 : $voteGroupId.hashCode());
        final Object $voteItemCount = this.getVoteItemCount();
        result = result * PRIME + ($voteItemCount == null ? 43 : $voteItemCount.hashCode());
        final Object $voterCount = this.getVoterCount();
        result = result * PRIME + ($voterCount == null ? 43 : $voterCount.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $voterGroupName = this.getVoterGroupName();
        result = result * PRIME + ($voterGroupName == null ? 43 : $voterGroupName.hashCode());
        final Object $statusText = this.getStatusText();
        result = result * PRIME + ($statusText == null ? 43 : $statusText.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoteHistoryItemDto(voteGroupId=" + this.getVoteGroupId() + ", groupName=" + this.getGroupName() + ", createTime=" + this.getCreateTime() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", voteItemCount=" + this.getVoteItemCount() + ", voterCount=" + this.getVoterCount() + ", voterGroupName=" + this.getVoterGroupName() + ", statusText=" + this.getStatusText() + ")";
    }
}
