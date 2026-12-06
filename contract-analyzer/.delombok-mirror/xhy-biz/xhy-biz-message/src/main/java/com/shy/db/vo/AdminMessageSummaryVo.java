package com.shy.db.vo;

/**
 * Console 摘要：累计数作为不透明版本值，未读数用于角标。
 */
public class AdminMessageSummaryVo {
    private String receivedCount;
    private Integer unreadCount;

    public AdminMessageSummaryVo() {
    }

    public String getReceivedCount() {
        return this.receivedCount;
    }

    public Integer getUnreadCount() {
        return this.unreadCount;
    }

    public void setReceivedCount(final String receivedCount) {
        this.receivedCount = receivedCount;
    }

    public void setUnreadCount(final Integer unreadCount) {
        this.unreadCount = unreadCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AdminMessageSummaryVo)) return false;
        final AdminMessageSummaryVo other = (AdminMessageSummaryVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$unreadCount = this.getUnreadCount();
        final Object other$unreadCount = other.getUnreadCount();
        if (this$unreadCount == null ? other$unreadCount != null : !this$unreadCount.equals(other$unreadCount)) return false;
        final Object this$receivedCount = this.getReceivedCount();
        final Object other$receivedCount = other.getReceivedCount();
        if (this$receivedCount == null ? other$receivedCount != null : !this$receivedCount.equals(other$receivedCount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AdminMessageSummaryVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $unreadCount = this.getUnreadCount();
        result = result * PRIME + ($unreadCount == null ? 43 : $unreadCount.hashCode());
        final Object $receivedCount = this.getReceivedCount();
        result = result * PRIME + ($receivedCount == null ? 43 : $receivedCount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AdminMessageSummaryVo(receivedCount=" + this.getReceivedCount() + ", unreadCount=" + this.getUnreadCount() + ")";
    }
}
