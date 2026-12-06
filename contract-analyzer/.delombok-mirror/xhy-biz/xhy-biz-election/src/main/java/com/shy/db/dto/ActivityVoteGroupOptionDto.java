package com.shy.db.dto;

/**
 * 活动表决可选分组（管理端发起页下拉用）。
 * <p>itemCount = 组内未结束（未开始/表决中）的表决事项数。</p>
 */
public class ActivityVoteGroupOptionDto {
    /**
     * 表决分组 id（xhy_vote_group.id）
     */
    private Long groupId;
    /**
     * 分组名称
     */
    private String groupName;
    /**
     * 组内可表决事项数
     */
    private Integer itemCount;

    public ActivityVoteGroupOptionDto() {
    }

    /**
     * 表决分组 id（xhy_vote_group.id）
     */
    public Long getGroupId() {
        return this.groupId;
    }

    /**
     * 分组名称
     */
    public String getGroupName() {
        return this.groupName;
    }

    /**
     * 组内可表决事项数
     */
    public Integer getItemCount() {
        return this.itemCount;
    }

    /**
     * 表决分组 id（xhy_vote_group.id）
     */
    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    /**
     * 分组名称
     */
    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    /**
     * 组内可表决事项数
     */
    public void setItemCount(final Integer itemCount) {
        this.itemCount = itemCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityVoteGroupOptionDto)) return false;
        final ActivityVoteGroupOptionDto other = (ActivityVoteGroupOptionDto) o;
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
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityVoteGroupOptionDto;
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
        return result;
    }

    @Override
    public String toString() {
        return "ActivityVoteGroupOptionDto(groupId=" + this.getGroupId() + ", groupName=" + this.getGroupName() + ", itemCount=" + this.getItemCount() + ")";
    }
}
