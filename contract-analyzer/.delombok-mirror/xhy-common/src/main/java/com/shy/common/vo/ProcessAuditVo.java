package com.shy.common.vo;

public class ProcessAuditVo {
    private Long processLogId;
    private Double score;

    public ProcessAuditVo() {
    }

    public Long getProcessLogId() {
        return this.processLogId;
    }

    public Double getScore() {
        return this.score;
    }

    public void setProcessLogId(final Long processLogId) {
        this.processLogId = processLogId;
    }

    public void setScore(final Double score) {
        this.score = score;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessAuditVo)) return false;
        final ProcessAuditVo other = (ProcessAuditVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$processLogId = this.getProcessLogId();
        final Object other$processLogId = other.getProcessLogId();
        if (this$processLogId == null ? other$processLogId != null : !this$processLogId.equals(other$processLogId)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessAuditVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $processLogId = this.getProcessLogId();
        result = result * PRIME + ($processLogId == null ? 43 : $processLogId.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessAuditVo(processLogId=" + this.getProcessLogId() + ", score=" + this.getScore() + ")";
    }
}
