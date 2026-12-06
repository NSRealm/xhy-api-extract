package com.shy.common.dto;

import java.io.Serializable;

/**
 * 专家评审迁移 — 单轮次写入结果。
 */
public class ExpertReviewMigrationApplyRoundResult implements Serializable {
    private Long roundId;
    private boolean roundInserted;
    private int submissionsInserted;

    public ExpertReviewMigrationApplyRoundResult() {
    }

    public Long getRoundId() {
        return this.roundId;
    }

    public boolean isRoundInserted() {
        return this.roundInserted;
    }

    public int getSubmissionsInserted() {
        return this.submissionsInserted;
    }

    public void setRoundId(final Long roundId) {
        this.roundId = roundId;
    }

    public void setRoundInserted(final boolean roundInserted) {
        this.roundInserted = roundInserted;
    }

    public void setSubmissionsInserted(final int submissionsInserted) {
        this.submissionsInserted = submissionsInserted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertReviewMigrationApplyRoundResult)) return false;
        final ExpertReviewMigrationApplyRoundResult other = (ExpertReviewMigrationApplyRoundResult) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isRoundInserted() != other.isRoundInserted()) return false;
        if (this.getSubmissionsInserted() != other.getSubmissionsInserted()) return false;
        final Object this$roundId = this.getRoundId();
        final Object other$roundId = other.getRoundId();
        if (this$roundId == null ? other$roundId != null : !this$roundId.equals(other$roundId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertReviewMigrationApplyRoundResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isRoundInserted() ? 79 : 97);
        result = result * PRIME + this.getSubmissionsInserted();
        final Object $roundId = this.getRoundId();
        result = result * PRIME + ($roundId == null ? 43 : $roundId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertReviewMigrationApplyRoundResult(roundId=" + this.getRoundId() + ", roundInserted=" + this.isRoundInserted() + ", submissionsInserted=" + this.getSubmissionsInserted() + ")";
    }
}
