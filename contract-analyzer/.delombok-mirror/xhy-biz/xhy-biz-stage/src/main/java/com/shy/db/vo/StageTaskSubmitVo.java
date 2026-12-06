package com.shy.db.vo;

import java.io.Serializable;

/**
 * 提交任务出参（POST /admin/stage/instance/task/submit）。
 * <p>
 * 出参带 seq 的原因：可多份任务提交成功后，前端要提示「已提交第 N 份」并据此进入下一份；
 * 份号由后端在任务行锁内取 `submit_count + 1` 得出，前端无法可靠推算（并发下会重号）。
 */
public class StageTaskSubmitVo implements Serializable {
    /**
     * 提交记录id（xhy_stage_task_submit.id，也是表单答案的 recordId）
     */
    private Long recordId;
    /**
     * 本次是第几份（从 1 开始；重提时返回原份号）
     */
    private Integer seq;
    private static final long serialVersionUID = 1L;

    public StageTaskSubmitVo() {
    }

    /**
     * 提交记录id（xhy_stage_task_submit.id，也是表单答案的 recordId）
     */
    public Long getRecordId() {
        return this.recordId;
    }

    /**
     * 本次是第几份（从 1 开始；重提时返回原份号）
     */
    public Integer getSeq() {
        return this.seq;
    }

    /**
     * 提交记录id（xhy_stage_task_submit.id，也是表单答案的 recordId）
     */
    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    /**
     * 本次是第几份（从 1 开始；重提时返回原份号）
     */
    public void setSeq(final Integer seq) {
        this.seq = seq;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageTaskSubmitVo)) return false;
        final StageTaskSubmitVo other = (StageTaskSubmitVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$seq = this.getSeq();
        final Object other$seq = other.getSeq();
        if (this$seq == null ? other$seq != null : !this$seq.equals(other$seq)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageTaskSubmitVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $seq = this.getSeq();
        result = result * PRIME + ($seq == null ? 43 : $seq.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageTaskSubmitVo(recordId=" + this.getRecordId() + ", seq=" + this.getSeq() + ")";
    }
}
