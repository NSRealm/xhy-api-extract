package com.shy.common.process.dto;

import java.io.Serializable;

/**
 * 流程特殊节点处理参数dto
 * @author ：ZhaoYuhao
 * @date   ：2025/10/31 12:25
 */
public class ProcessSpecialDto implements Serializable {
    /**
     * 项目申报-结果类型id
     */
    private Long resultTypeId;

    public ProcessSpecialDto() {
    }

    /**
     * 项目申报-结果类型id
     */
    public Long getResultTypeId() {
        return this.resultTypeId;
    }

    /**
     * 项目申报-结果类型id
     */
    public void setResultTypeId(final Long resultTypeId) {
        this.resultTypeId = resultTypeId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessSpecialDto)) return false;
        final ProcessSpecialDto other = (ProcessSpecialDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$resultTypeId = this.getResultTypeId();
        final Object other$resultTypeId = other.getResultTypeId();
        if (this$resultTypeId == null ? other$resultTypeId != null : !this$resultTypeId.equals(other$resultTypeId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessSpecialDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $resultTypeId = this.getResultTypeId();
        result = result * PRIME + ($resultTypeId == null ? 43 : $resultTypeId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessSpecialDto(resultTypeId=" + this.getResultTypeId() + ")";
    }
}
