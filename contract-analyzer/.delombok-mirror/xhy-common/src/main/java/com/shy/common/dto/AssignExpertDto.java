package com.shy.common.dto;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description 分配流程节点审批组dto
 * @createTime 2025年08月22日 11:39:00
 */
public class AssignExpertDto extends ProcessGroupDto {
    @NotEmpty(message = "processIds不能为空")
    private List<Long> processIds;
    @NotNull(message = "nodeId不能为空")
    private Long nodeId;

    public AssignExpertDto() {
    }

    public List<Long> getProcessIds() {
        return this.processIds;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    public void setProcessIds(final List<Long> processIds) {
        this.processIds = processIds;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AssignExpertDto)) return false;
        final AssignExpertDto other = (AssignExpertDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$processIds = this.getProcessIds();
        final Object other$processIds = other.getProcessIds();
        if (this$processIds == null ? other$processIds != null : !this$processIds.equals(other$processIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AssignExpertDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $processIds = this.getProcessIds();
        result = result * PRIME + ($processIds == null ? 43 : $processIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AssignExpertDto(processIds=" + this.getProcessIds() + ", nodeId=" + this.getNodeId() + ")";
    }
}
