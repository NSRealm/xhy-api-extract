package com.shy.open.ai.dto;

import com.shy.common.dto.ProcessApplyDigest;
import com.shy.common.dto.ProcessDetail;
import com.shy.common.process.enums.ProcessTypeEnum;

/**
 * 开放接口流程详情：类型元信息 + 申请摘要（结构化表单与 extra），无审批轨迹。
 */
public class AiProcessDetailVo {
    private Long processId;
    private Integer processType;
    private String processTypeShow;
    private ProcessApplyDigest applyDigest;

    public static AiProcessDetailVo from(ProcessDetail raw) {
        AiProcessDetailVo vo = new AiProcessDetailVo();
        ProcessTypeEnum typeEnum = ProcessTypeEnum.getByType(raw.getProcessType());
        vo.setProcessTypeShow(typeEnum.getDesc());
        vo.setProcessId(raw.getProcessId());
        vo.setProcessType(raw.getProcessType());
        vo.setApplyDigest(raw.getApplyDigest());
        return vo;
    }

    public AiProcessDetailVo() {
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Integer getProcessType() {
        return this.processType;
    }

    public String getProcessTypeShow() {
        return this.processTypeShow;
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

    public void setProcessTypeShow(final String processTypeShow) {
        this.processTypeShow = processTypeShow;
    }

    public void setApplyDigest(final ProcessApplyDigest applyDigest) {
        this.applyDigest = applyDigest;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AiProcessDetailVo)) return false;
        final AiProcessDetailVo other = (AiProcessDetailVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$processType = this.getProcessType();
        final Object other$processType = other.getProcessType();
        if (this$processType == null ? other$processType != null : !this$processType.equals(other$processType)) return false;
        final Object this$processTypeShow = this.getProcessTypeShow();
        final Object other$processTypeShow = other.getProcessTypeShow();
        if (this$processTypeShow == null ? other$processTypeShow != null : !this$processTypeShow.equals(other$processTypeShow)) return false;
        final Object this$applyDigest = this.getApplyDigest();
        final Object other$applyDigest = other.getApplyDigest();
        if (this$applyDigest == null ? other$applyDigest != null : !this$applyDigest.equals(other$applyDigest)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AiProcessDetailVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $processType = this.getProcessType();
        result = result * PRIME + ($processType == null ? 43 : $processType.hashCode());
        final Object $processTypeShow = this.getProcessTypeShow();
        result = result * PRIME + ($processTypeShow == null ? 43 : $processTypeShow.hashCode());
        final Object $applyDigest = this.getApplyDigest();
        result = result * PRIME + ($applyDigest == null ? 43 : $applyDigest.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AiProcessDetailVo(processId=" + this.getProcessId() + ", processType=" + this.getProcessType() + ", processTypeShow=" + this.getProcessTypeShow() + ", applyDigest=" + this.getApplyDigest() + ")";
    }
}
