package com.shy.common.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 专家评审迁移 — 单轮次原子写入请求。
 */
public class ExpertReviewMigrationApplyRoundRequest implements Serializable {
    private ExpertReviewMigrationRoundDto round;
    private List<ExpertReviewMigrationSubmissionDto> submissions;
    private BigDecimal summaryScore;

    public ExpertReviewMigrationApplyRoundRequest() {
    }

    public ExpertReviewMigrationRoundDto getRound() {
        return this.round;
    }

    public List<ExpertReviewMigrationSubmissionDto> getSubmissions() {
        return this.submissions;
    }

    public BigDecimal getSummaryScore() {
        return this.summaryScore;
    }

    public void setRound(final ExpertReviewMigrationRoundDto round) {
        this.round = round;
    }

    public void setSubmissions(final List<ExpertReviewMigrationSubmissionDto> submissions) {
        this.submissions = submissions;
    }

    public void setSummaryScore(final BigDecimal summaryScore) {
        this.summaryScore = summaryScore;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertReviewMigrationApplyRoundRequest)) return false;
        final ExpertReviewMigrationApplyRoundRequest other = (ExpertReviewMigrationApplyRoundRequest) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$round = this.getRound();
        final Object other$round = other.getRound();
        if (this$round == null ? other$round != null : !this$round.equals(other$round)) return false;
        final Object this$submissions = this.getSubmissions();
        final Object other$submissions = other.getSubmissions();
        if (this$submissions == null ? other$submissions != null : !this$submissions.equals(other$submissions)) return false;
        final Object this$summaryScore = this.getSummaryScore();
        final Object other$summaryScore = other.getSummaryScore();
        if (this$summaryScore == null ? other$summaryScore != null : !this$summaryScore.equals(other$summaryScore)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertReviewMigrationApplyRoundRequest;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $round = this.getRound();
        result = result * PRIME + ($round == null ? 43 : $round.hashCode());
        final Object $submissions = this.getSubmissions();
        result = result * PRIME + ($submissions == null ? 43 : $submissions.hashCode());
        final Object $summaryScore = this.getSummaryScore();
        result = result * PRIME + ($summaryScore == null ? 43 : $summaryScore.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertReviewMigrationApplyRoundRequest(round=" + this.getRound() + ", submissions=" + this.getSubmissions() + ", summaryScore=" + this.getSummaryScore() + ")";
    }
}
