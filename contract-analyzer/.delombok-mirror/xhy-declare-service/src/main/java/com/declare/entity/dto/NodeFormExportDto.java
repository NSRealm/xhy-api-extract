package com.declare.entity.dto;

import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.FormFieldBo;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 下载节点模板时只接受当前页面答案，模板地址与申报主表由服务端确定。
 */
public class NodeFormExportDto {
    @NotNull
    private Long processId;
    @NotNull
    private Long curNodeId;
    private List<FormPageBo> formPages;
    private List<FormFieldBo> answer;

    public NodeFormExportDto() {
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Long getCurNodeId() {
        return this.curNodeId;
    }

    public List<FormPageBo> getFormPages() {
        return this.formPages;
    }

    public List<FormFieldBo> getAnswer() {
        return this.answer;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setCurNodeId(final Long curNodeId) {
        this.curNodeId = curNodeId;
    }

    public void setFormPages(final List<FormPageBo> formPages) {
        this.formPages = formPages;
    }

    public void setAnswer(final List<FormFieldBo> answer) {
        this.answer = answer;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof NodeFormExportDto)) return false;
        final NodeFormExportDto other = (NodeFormExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$curNodeId = this.getCurNodeId();
        final Object other$curNodeId = other.getCurNodeId();
        if (this$curNodeId == null ? other$curNodeId != null : !this$curNodeId.equals(other$curNodeId)) return false;
        final Object this$formPages = this.getFormPages();
        final Object other$formPages = other.getFormPages();
        if (this$formPages == null ? other$formPages != null : !this$formPages.equals(other$formPages)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof NodeFormExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $curNodeId = this.getCurNodeId();
        result = result * PRIME + ($curNodeId == null ? 43 : $curNodeId.hashCode());
        final Object $formPages = this.getFormPages();
        result = result * PRIME + ($formPages == null ? 43 : $formPages.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "NodeFormExportDto(processId=" + this.getProcessId() + ", curNodeId=" + this.getCurNodeId() + ", formPages=" + this.getFormPages() + ", answer=" + this.getAnswer() + ")";
    }
}
