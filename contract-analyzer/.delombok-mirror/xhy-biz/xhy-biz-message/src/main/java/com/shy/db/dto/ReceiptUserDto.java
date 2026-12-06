package com.shy.db.dto;

import java.util.List;

public class ReceiptUserDto {
    private Long memberId;
    private List<Long> userIds;

    public ReceiptUserDto() {
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public List<Long> getUserIds() {
        return this.userIds;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserIds(final List<Long> userIds) {
        this.userIds = userIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ReceiptUserDto)) return false;
        final ReceiptUserDto other = (ReceiptUserDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userIds = this.getUserIds();
        final Object other$userIds = other.getUserIds();
        if (this$userIds == null ? other$userIds != null : !this$userIds.equals(other$userIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ReceiptUserDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userIds = this.getUserIds();
        result = result * PRIME + ($userIds == null ? 43 : $userIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ReceiptUserDto(memberId=" + this.getMemberId() + ", userIds=" + this.getUserIds() + ")";
    }
}
