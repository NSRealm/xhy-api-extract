package com.shy.db.vo;

import java.io.Serializable;

/**
 * 短信批次的结果计数（聚合查询返回）：一次把当页批次的各发送状态条数取回，避免按批次循环查库。
 *
 * @author task4086
 */
public class SmsBatchResultCountVo implements Serializable {
    /**
     * 批次id（zp_sms_record.batch_id）
     */
    private Long batchId;
    /**
     * 发送状态：1 成功 0 失败 -1 推送中
     */
    private Integer result;
    /**
     * 该状态下的条数
     */
    private Integer total;
    private static final long serialVersionUID = 1L;

    public SmsBatchResultCountVo() {
    }

    /**
     * 批次id（zp_sms_record.batch_id）
     */
    public Long getBatchId() {
        return this.batchId;
    }

    /**
     * 发送状态：1 成功 0 失败 -1 推送中
     */
    public Integer getResult() {
        return this.result;
    }

    /**
     * 该状态下的条数
     */
    public Integer getTotal() {
        return this.total;
    }

    /**
     * 批次id（zp_sms_record.batch_id）
     */
    public void setBatchId(final Long batchId) {
        this.batchId = batchId;
    }

    /**
     * 发送状态：1 成功 0 失败 -1 推送中
     */
    public void setResult(final Integer result) {
        this.result = result;
    }

    /**
     * 该状态下的条数
     */
    public void setTotal(final Integer total) {
        this.total = total;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SmsBatchResultCountVo)) return false;
        final SmsBatchResultCountVo other = (SmsBatchResultCountVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$batchId = this.getBatchId();
        final Object other$batchId = other.getBatchId();
        if (this$batchId == null ? other$batchId != null : !this$batchId.equals(other$batchId)) return false;
        final Object this$result = this.getResult();
        final Object other$result = other.getResult();
        if (this$result == null ? other$result != null : !this$result.equals(other$result)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SmsBatchResultCountVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $batchId = this.getBatchId();
        result = result * PRIME + ($batchId == null ? 43 : $batchId.hashCode());
        final Object $result = this.getResult();
        result = result * PRIME + ($result == null ? 43 : $result.hashCode());
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SmsBatchResultCountVo(batchId=" + this.getBatchId() + ", result=" + this.getResult() + ", total=" + this.getTotal() + ")";
    }
}
