package com.shy.common.process;

public class ProcessUserGroupExtBo extends ProcessUserGroupBo {
    private Long processId;
    private Long nodeId;
    //已处理的用户ID
    private String processLogUserIds;

    public ProcessUserGroupExtBo() {
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    public String getProcessLogUserIds() {
        return this.processLogUserIds;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setProcessLogUserIds(final String processLogUserIds) {
        this.processLogUserIds = processLogUserIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessUserGroupExtBo)) return false;
        final ProcessUserGroupExtBo other = (ProcessUserGroupExtBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$processLogUserIds = this.getProcessLogUserIds();
        final Object other$processLogUserIds = other.getProcessLogUserIds();
        if (this$processLogUserIds == null ? other$processLogUserIds != null : !this$processLogUserIds.equals(other$processLogUserIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessUserGroupExtBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $processLogUserIds = this.getProcessLogUserIds();
        result = result * PRIME + ($processLogUserIds == null ? 43 : $processLogUserIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessUserGroupExtBo(processId=" + this.getProcessId() + ", nodeId=" + this.getNodeId() + ", processLogUserIds=" + this.getProcessLogUserIds() + ")";
    }
}
