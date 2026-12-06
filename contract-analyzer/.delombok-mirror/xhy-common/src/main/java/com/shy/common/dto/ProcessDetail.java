package com.shy.common.dto;

/**
 * 流程详情：申请摘要（由各流程 Handler 的 fillApplyDigest 填充），不含审批轨迹。
 */
public class ProcessDetail {
    private Long processId;
    private Integer processType;
    private ProcessApplyDigest applyDigest;

    public ProcessDetail() {
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Integer getProcessType() {
        return this.processType;
    }

    public ProcessApplyDigest getApplyDigest() {
        return this.applyDigest;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setProcessType(final Integer processType) {
        this.processType = processType;
    }

    public void setApplyDigest(final ProcessApplyDigest applyDigest) {
        this.applyDigest = applyDigest;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessDetail)) return false;
        final ProcessDetail other = (ProcessDetail) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$processType = this.getProcessType();
        final Object other$processType = other.getProcessType();
        if (this$processType == null ? other$processType != null : !this$processType.equals(other$processType)) return false;
        final Object this$applyDigest = this.getApplyDigest();
        final Object other$applyDigest = other.getApplyDigest();
        if (this$applyDigest == null ? other$applyDigest != null : !this$applyDigest.equals(other$applyDigest)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessDetail;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $processType = this.getProcessType();
        result = result * PRIME + ($processType == null ? 43 : $processType.hashCode());
        final Object $applyDigest = this.getApplyDigest();
        result = result * PRIME + ($applyDigest == null ? 43 : $applyDigest.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessDetail(processId=" + this.getProcessId() + ", processType=" + this.getProcessType() + ", applyDigest=" + this.getApplyDigest() + ")";
    }
}
