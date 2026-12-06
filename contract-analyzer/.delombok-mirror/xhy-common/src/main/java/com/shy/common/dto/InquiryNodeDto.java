package com.shy.common.dto;

import com.shy.common.process.ProcessLogBo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import java.io.Serializable;

/**
 * 问询节点 dto
 * @author ：ZhaoYuhao
 * @date   ：2025/12/16 16:30
 */
public class InquiryNodeDto implements Serializable {
    @Schema(description = "问询节点id")
    private Long askNodeId;
    @Schema(description = "问询节点")
    private ProcessLogBo askLogBo;
    @Schema(description = "回复节点id")
    private Long answerNodeId;
    @Schema(description = "回复节点")
    private ProcessLogBo answerLogBo;

    public InquiryNodeDto(Long askNodeId, Long answerNodeId) {
        this.askNodeId = askNodeId;
        this.answerNodeId = answerNodeId;
    }

    public Long getAskNodeId() {
        return this.askNodeId;
    }

    public ProcessLogBo getAskLogBo() {
        return this.askLogBo;
    }

    public Long getAnswerNodeId() {
        return this.answerNodeId;
    }

    public ProcessLogBo getAnswerLogBo() {
        return this.answerLogBo;
    }

    public void setAskNodeId(final Long askNodeId) {
        this.askNodeId = askNodeId;
    }

    public void setAskLogBo(final ProcessLogBo askLogBo) {
        this.askLogBo = askLogBo;
    }

    public void setAnswerNodeId(final Long answerNodeId) {
        this.answerNodeId = answerNodeId;
    }

    public void setAnswerLogBo(final ProcessLogBo answerLogBo) {
        this.answerLogBo = answerLogBo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof InquiryNodeDto)) return false;
        final InquiryNodeDto other = (InquiryNodeDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$askNodeId = this.getAskNodeId();
        final Object other$askNodeId = other.getAskNodeId();
        if (this$askNodeId == null ? other$askNodeId != null : !this$askNodeId.equals(other$askNodeId)) return false;
        final Object this$answerNodeId = this.getAnswerNodeId();
        final Object other$answerNodeId = other.getAnswerNodeId();
        if (this$answerNodeId == null ? other$answerNodeId != null : !this$answerNodeId.equals(other$answerNodeId)) return false;
        final Object this$askLogBo = this.getAskLogBo();
        final Object other$askLogBo = other.getAskLogBo();
        if (this$askLogBo == null ? other$askLogBo != null : !this$askLogBo.equals(other$askLogBo)) return false;
        final Object this$answerLogBo = this.getAnswerLogBo();
        final Object other$answerLogBo = other.getAnswerLogBo();
        if (this$answerLogBo == null ? other$answerLogBo != null : !this$answerLogBo.equals(other$answerLogBo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof InquiryNodeDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $askNodeId = this.getAskNodeId();
        result = result * PRIME + ($askNodeId == null ? 43 : $askNodeId.hashCode());
        final Object $answerNodeId = this.getAnswerNodeId();
        result = result * PRIME + ($answerNodeId == null ? 43 : $answerNodeId.hashCode());
        final Object $askLogBo = this.getAskLogBo();
        result = result * PRIME + ($askLogBo == null ? 43 : $askLogBo.hashCode());
        final Object $answerLogBo = this.getAnswerLogBo();
        result = result * PRIME + ($answerLogBo == null ? 43 : $answerLogBo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "InquiryNodeDto(askNodeId=" + this.getAskNodeId() + ", askLogBo=" + this.getAskLogBo() + ", answerNodeId=" + this.getAnswerNodeId() + ", answerLogBo=" + this.getAnswerLogBo() + ")";
    }

    public InquiryNodeDto() {
    }
}
