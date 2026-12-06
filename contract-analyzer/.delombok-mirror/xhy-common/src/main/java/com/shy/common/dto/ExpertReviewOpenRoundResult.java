package com.shy.common.dto;

import java.io.Serializable;

public class ExpertReviewOpenRoundResult implements Serializable {
    private Long groupId;
    private Long roundId;
    /**
     * 本次是否新插入 round
     */
    private boolean inserted;

    public ExpertReviewOpenRoundResult() {
    }

    public Long getGroupId() {
        return this.groupId;
    }

    public Long getRoundId() {
        return this.roundId;
    }

    /**
     * 本次是否新插入 round
     */
    public boolean isInserted() {
        return this.inserted;
    }

    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    public void setRoundId(final Long roundId) {
        this.roundId = roundId;
    }

    /**
     * 本次是否新插入 round
     */
    public void setInserted(final boolean inserted) {
        this.inserted = inserted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertReviewOpenRoundResult)) return false;
        final ExpertReviewOpenRoundResult other = (ExpertReviewOpenRoundResult) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isInserted() != other.isInserted()) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$roundId = this.getRoundId();
        final Object other$roundId = other.getRoundId();
        if (this$roundId == null ? other$roundId != null : !this$roundId.equals(other$roundId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertReviewOpenRoundResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isInserted() ? 79 : 97);
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $roundId = this.getRoundId();
        result = result * PRIME + ($roundId == null ? 43 : $roundId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertReviewOpenRoundResult(groupId=" + this.getGroupId() + ", roundId=" + this.getRoundId() + ", inserted=" + this.isInserted() + ")";
    }
}
