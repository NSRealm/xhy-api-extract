package com.declare.entity.dto;

import java.io.Serializable;

/**
 * 批量提交专家评审结果。failMessage 为空表示全部成功。
 */
public class BatchExpertSubmitResult implements Serializable {
    /**
     * 已成功条数。失败时是失败那条之前的条数
     */
    private Integer successCount;
    /**
     * 失败原因。全部成功时为空
     */
    private String failMessage;

    public BatchExpertSubmitResult() {
    }

    /**
     * 已成功条数。失败时是失败那条之前的条数
     */
    public Integer getSuccessCount() {
        return this.successCount;
    }

    /**
     * 失败原因。全部成功时为空
     */
    public String getFailMessage() {
        return this.failMessage;
    }

    /**
     * 已成功条数。失败时是失败那条之前的条数
     */
    public void setSuccessCount(final Integer successCount) {
        this.successCount = successCount;
    }

    /**
     * 失败原因。全部成功时为空
     */
    public void setFailMessage(final String failMessage) {
        this.failMessage = failMessage;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BatchExpertSubmitResult)) return false;
        final BatchExpertSubmitResult other = (BatchExpertSubmitResult) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$successCount = this.getSuccessCount();
        final Object other$successCount = other.getSuccessCount();
        if (this$successCount == null ? other$successCount != null : !this$successCount.equals(other$successCount)) return false;
        final Object this$failMessage = this.getFailMessage();
        final Object other$failMessage = other.getFailMessage();
        if (this$failMessage == null ? other$failMessage != null : !this$failMessage.equals(other$failMessage)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BatchExpertSubmitResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $successCount = this.getSuccessCount();
        result = result * PRIME + ($successCount == null ? 43 : $successCount.hashCode());
        final Object $failMessage = this.getFailMessage();
        result = result * PRIME + ($failMessage == null ? 43 : $failMessage.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BatchExpertSubmitResult(successCount=" + this.getSuccessCount() + ", failMessage=" + this.getFailMessage() + ")";
    }
}
