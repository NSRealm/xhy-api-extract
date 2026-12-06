package com.shy.db.spi.vote;

import java.util.Date;

/**
 * 业务侧展示用的表决分组概要（不含票数，票数仍由通用表决结果页展示）。
 */
public class VoteGroupBriefBo {
    private Long groupId;
    private String groupName;
    private Date startTime;
    private Date endTime;
    /**
     * 分组下表决事项数量
     */
    private Integer itemCount;

    public VoteGroupBriefBo() {
    }

    public Long getGroupId() {
        return this.groupId;
    }

    public String getGroupName() {
        return this.groupName;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 分组下表决事项数量
     */
    public Integer getItemCount() {
        return this.itemCount;
    }

    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 分组下表决事项数量
     */
    public void setItemCount(final Integer itemCount) {
        this.itemCount = itemCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoteGroupBriefBo)) return false;
        final VoteGroupBriefBo other = (VoteGroupBriefBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$itemCount = this.getItemCount();
        final Object other$itemCount = other.getItemCount();
        if (this$itemCount == null ? other$itemCount != null : !this$itemCount.equals(other$itemCount)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoteGroupBriefBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $itemCount = this.getItemCount();
        result = result * PRIME + ($itemCount == null ? 43 : $itemCount.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoteGroupBriefBo(groupId=" + this.getGroupId() + ", groupName=" + this.getGroupName() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", itemCount=" + this.getItemCount() + ")";
    }
}
