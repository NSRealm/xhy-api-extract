package com.shy.common.dto;

import java.io.Serializable;

/**
 * 项目申报审批结果dto
 * @author ：ZhaoYuhao
 * @date   ：2025/12/1 11:12
 */
public class DeclareResultTypeDto implements Serializable {
    private Long processId;
    private Long resultTypeId;
    private String resultTypeName;

    public DeclareResultTypeDto() {
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Long getResultTypeId() {
        return this.resultTypeId;
    }

    public String getResultTypeName() {
        return this.resultTypeName;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setResultTypeId(final Long resultTypeId) {
        this.resultTypeId = resultTypeId;
    }

    public void setResultTypeName(final String resultTypeName) {
        this.resultTypeName = resultTypeName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareResultTypeDto)) return false;
        final DeclareResultTypeDto other = (DeclareResultTypeDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$resultTypeId = this.getResultTypeId();
        final Object other$resultTypeId = other.getResultTypeId();
        if (this$resultTypeId == null ? other$resultTypeId != null : !this$resultTypeId.equals(other$resultTypeId)) return false;
        final Object this$resultTypeName = this.getResultTypeName();
        final Object other$resultTypeName = other.getResultTypeName();
        if (this$resultTypeName == null ? other$resultTypeName != null : !this$resultTypeName.equals(other$resultTypeName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareResultTypeDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $resultTypeId = this.getResultTypeId();
        result = result * PRIME + ($resultTypeId == null ? 43 : $resultTypeId.hashCode());
        final Object $resultTypeName = this.getResultTypeName();
        result = result * PRIME + ($resultTypeName == null ? 43 : $resultTypeName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareResultTypeDto(processId=" + this.getProcessId() + ", resultTypeId=" + this.getResultTypeId() + ", resultTypeName=" + this.getResultTypeName() + ")";
    }
}
