package com.shy.db.vo;

/**
 * 表决分组下事项数量（按 group_id 批量统计）。
 */
public class VoteGroupItemCountVo {
    private Long groupId;
    private Integer itemCount;

    public VoteGroupItemCountVo() {
    }

    public Long getGroupId() {
        return this.groupId;
    }

    public Integer getItemCount() {
        return this.itemCount;
    }

    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    public void setItemCount(final Integer itemCount) {
        this.itemCount = itemCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoteGroupItemCountVo)) return false;
        final VoteGroupItemCountVo other = (VoteGroupItemCountVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$itemCount = this.getItemCount();
        final Object other$itemCount = other.getItemCount();
        if (this$itemCount == null ? other$itemCount != null : !this$itemCount.equals(other$itemCount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoteGroupItemCountVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $itemCount = this.getItemCount();
        result = result * PRIME + ($itemCount == null ? 43 : $itemCount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoteGroupItemCountVo(groupId=" + this.getGroupId() + ", itemCount=" + this.getItemCount() + ")";
    }
}
