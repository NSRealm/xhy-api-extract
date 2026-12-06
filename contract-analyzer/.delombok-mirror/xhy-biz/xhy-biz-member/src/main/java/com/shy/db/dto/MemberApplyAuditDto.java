package com.shy.db.dto;

import com.shy.common.bo.FormFieldBo;
import com.shy.db.entity.XhyMemberApply;
import javax.validation.Valid;
import java.util.List;

/**
 * @author lxl
 * @Description 入会审核dto
 * @createTime 2023年05月11日 10:36:00
 */
public class MemberApplyAuditDto {
    @Valid
    private XhyMemberApply memberApply;
    //申请表单
    private List<FormFieldBo> formAnswers;
    /**
     * 页面打开时的流程节点 ID：审核时用于校验流程是否已被其它页面/设备推进，
     * 避免停留的旧页面把当前节点（可能是下一个审核节点）再审批一次
     */
    private Long nodeId;

    public MemberApplyAuditDto() {
    }

    public XhyMemberApply getMemberApply() {
        return this.memberApply;
    }

    public List<FormFieldBo> getFormAnswers() {
        return this.formAnswers;
    }

    /**
     * 页面打开时的流程节点 ID：审核时用于校验流程是否已被其它页面/设备推进，
     * 避免停留的旧页面把当前节点（可能是下一个审核节点）再审批一次
     */
    public Long getNodeId() {
        return this.nodeId;
    }

    public void setMemberApply(final XhyMemberApply memberApply) {
        this.memberApply = memberApply;
    }

    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    /**
     * 页面打开时的流程节点 ID：审核时用于校验流程是否已被其它页面/设备推进，
     * 避免停留的旧页面把当前节点（可能是下一个审核节点）再审批一次
     */
    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberApplyAuditDto)) return false;
        final MemberApplyAuditDto other = (MemberApplyAuditDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$memberApply = this.getMemberApply();
        final Object other$memberApply = other.getMemberApply();
        if (this$memberApply == null ? other$memberApply != null : !this$memberApply.equals(other$memberApply)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberApplyAuditDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $memberApply = this.getMemberApply();
        result = result * PRIME + ($memberApply == null ? 43 : $memberApply.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberApplyAuditDto(memberApply=" + this.getMemberApply() + ", formAnswers=" + this.getFormAnswers() + ", nodeId=" + this.getNodeId() + ")";
    }
}
