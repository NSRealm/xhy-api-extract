package com.shy.db.vo;

import com.shy.common.dto.TenantShIdBody;
import com.shy.db.entity.XhyFormAnswer;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

public class ProcessFormSubmitVo implements Serializable, TenantShIdBody {
    private Integer shId;
    private Long applyId;
    private Long auditNodeId;
    /**
     * 申请用户ID
     */
    @NotNull(message = "userId不能为空！")
    private Long userId;
    /**
     * 表单ID
     */
    @NotNull(message = "表单Id不能为空！")
    private Long processFormId;
    /**
     * 发起分会id：由 Controller 从登录身份的当前机构填入，前端不可指定。
     */
    private Integer applyBranchId;
    private XhyFormAnswer formAnswers;

    public ProcessFormSubmitVo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getApplyId() {
        return this.applyId;
    }

    public Long getAuditNodeId() {
        return this.auditNodeId;
    }

    /**
     * 申请用户ID
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 表单ID
     */
    public Long getProcessFormId() {
        return this.processFormId;
    }

    /**
     * 发起分会id：由 Controller 从登录身份的当前机构填入，前端不可指定。
     */
    public Integer getApplyBranchId() {
        return this.applyBranchId;
    }

    public XhyFormAnswer getFormAnswers() {
        return this.formAnswers;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setApplyId(final Long applyId) {
        this.applyId = applyId;
    }

    public void setAuditNodeId(final Long auditNodeId) {
        this.auditNodeId = auditNodeId;
    }

    /**
     * 申请用户ID
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 表单ID
     */
    public void setProcessFormId(final Long processFormId) {
        this.processFormId = processFormId;
    }

    /**
     * 发起分会id：由 Controller 从登录身份的当前机构填入，前端不可指定。
     */
    public void setApplyBranchId(final Integer applyBranchId) {
        this.applyBranchId = applyBranchId;
    }

    public void setFormAnswers(final XhyFormAnswer formAnswers) {
        this.formAnswers = formAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessFormSubmitVo)) return false;
        final ProcessFormSubmitVo other = (ProcessFormSubmitVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$applyId = this.getApplyId();
        final Object other$applyId = other.getApplyId();
        if (this$applyId == null ? other$applyId != null : !this$applyId.equals(other$applyId)) return false;
        final Object this$auditNodeId = this.getAuditNodeId();
        final Object other$auditNodeId = other.getAuditNodeId();
        if (this$auditNodeId == null ? other$auditNodeId != null : !this$auditNodeId.equals(other$auditNodeId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$processFormId = this.getProcessFormId();
        final Object other$processFormId = other.getProcessFormId();
        if (this$processFormId == null ? other$processFormId != null : !this$processFormId.equals(other$processFormId)) return false;
        final Object this$applyBranchId = this.getApplyBranchId();
        final Object other$applyBranchId = other.getApplyBranchId();
        if (this$applyBranchId == null ? other$applyBranchId != null : !this$applyBranchId.equals(other$applyBranchId)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessFormSubmitVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $applyId = this.getApplyId();
        result = result * PRIME + ($applyId == null ? 43 : $applyId.hashCode());
        final Object $auditNodeId = this.getAuditNodeId();
        result = result * PRIME + ($auditNodeId == null ? 43 : $auditNodeId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $processFormId = this.getProcessFormId();
        result = result * PRIME + ($processFormId == null ? 43 : $processFormId.hashCode());
        final Object $applyBranchId = this.getApplyBranchId();
        result = result * PRIME + ($applyBranchId == null ? 43 : $applyBranchId.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessFormSubmitVo(shId=" + this.getShId() + ", applyId=" + this.getApplyId() + ", auditNodeId=" + this.getAuditNodeId() + ", userId=" + this.getUserId() + ", processFormId=" + this.getProcessFormId() + ", applyBranchId=" + this.getApplyBranchId() + ", formAnswers=" + this.getFormAnswers() + ")";
    }
}
