package com.shy.common.process;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class ProcessNodeBo {
    private Long id;
    private Integer shId;
    private String name;
    //参考ProcessNodeTypeEnum
    private String type;
    private Integer templateId;
    @Schema(description = "会签类型： and 所有人审批才流转到下一个节点 ，or 只要有一个人审批就流转到下一个节点")
    private String auditType;
    private Boolean sendMessage;
    private List<ProcessUserBo> approvers;
    private Long passId;
    private Long rejectId;
    @Schema(description = "流程节点关联的表单ID")
    private Long formId;
    /**
     * 服务端维护的暂存表单编号，不参与运行期表单选择。
     */
    private Long backupFormId;
    @Schema(description = "节点审核开始时间")
    private Date startTime;
    @Schema(description = "节点审核结束时间")
    private Date endTime;
    @Schema(description = "前端操作人选择参数")
    private List<String> operatorId;
    private Integer sortOrder;
    @Schema(description = "用于判断是新增还是编辑")
    private Boolean isAdd;
    @Schema(description = "判断流程图上是否显示")
    private Boolean onShow;
    @Schema(description = "仅供流程进度查看使用 节点审核时间")
    private Date auditTime;
    @Schema(description = "仅供流程进度查看使用 审核状态 -1 拒绝 0 待审核 1 已通过 2 审核中")
    private Integer auditStatus;
    @Schema(description = "流程关联的业务id")
    private Long subjectId;
    @Schema(description = "是否为一次性节点")
    private Boolean onceNode;
    @Schema(description = "缴费金额")
    private BigDecimal feeAmount;

    public ProcessNodeBo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getName() {
        return this.name;
    }

    public String getType() {
        return this.type;
    }

    public Integer getTemplateId() {
        return this.templateId;
    }

    public String getAuditType() {
        return this.auditType;
    }

    public Boolean getSendMessage() {
        return this.sendMessage;
    }

    public List<ProcessUserBo> getApprovers() {
        return this.approvers;
    }

    public Long getPassId() {
        return this.passId;
    }

    public Long getRejectId() {
        return this.rejectId;
    }

    public Long getFormId() {
        return this.formId;
    }

    /**
     * 服务端维护的暂存表单编号，不参与运行期表单选择。
     */
    public Long getBackupFormId() {
        return this.backupFormId;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public List<String> getOperatorId() {
        return this.operatorId;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Boolean getIsAdd() {
        return this.isAdd;
    }

    public Boolean getOnShow() {
        return this.onShow;
    }

    public Date getAuditTime() {
        return this.auditTime;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Boolean getOnceNode() {
        return this.onceNode;
    }

    public BigDecimal getFeeAmount() {
        return this.feeAmount;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setType(final String type) {
        this.type = type;
    }

    public void setTemplateId(final Integer templateId) {
        this.templateId = templateId;
    }

    public void setAuditType(final String auditType) {
        this.auditType = auditType;
    }

    public void setSendMessage(final Boolean sendMessage) {
        this.sendMessage = sendMessage;
    }

    public void setApprovers(final List<ProcessUserBo> approvers) {
        this.approvers = approvers;
    }

    public void setPassId(final Long passId) {
        this.passId = passId;
    }

    public void setRejectId(final Long rejectId) {
        this.rejectId = rejectId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 服务端维护的暂存表单编号，不参与运行期表单选择。
     */
    public void setBackupFormId(final Long backupFormId) {
        this.backupFormId = backupFormId;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setOperatorId(final List<String> operatorId) {
        this.operatorId = operatorId;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setIsAdd(final Boolean isAdd) {
        this.isAdd = isAdd;
    }

    public void setOnShow(final Boolean onShow) {
        this.onShow = onShow;
    }

    public void setAuditTime(final Date auditTime) {
        this.auditTime = auditTime;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setOnceNode(final Boolean onceNode) {
        this.onceNode = onceNode;
    }

    public void setFeeAmount(final BigDecimal feeAmount) {
        this.feeAmount = feeAmount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessNodeBo)) return false;
        final ProcessNodeBo other = (ProcessNodeBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$templateId = this.getTemplateId();
        final Object other$templateId = other.getTemplateId();
        if (this$templateId == null ? other$templateId != null : !this$templateId.equals(other$templateId)) return false;
        final Object this$sendMessage = this.getSendMessage();
        final Object other$sendMessage = other.getSendMessage();
        if (this$sendMessage == null ? other$sendMessage != null : !this$sendMessage.equals(other$sendMessage)) return false;
        final Object this$passId = this.getPassId();
        final Object other$passId = other.getPassId();
        if (this$passId == null ? other$passId != null : !this$passId.equals(other$passId)) return false;
        final Object this$rejectId = this.getRejectId();
        final Object other$rejectId = other.getRejectId();
        if (this$rejectId == null ? other$rejectId != null : !this$rejectId.equals(other$rejectId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$backupFormId = this.getBackupFormId();
        final Object other$backupFormId = other.getBackupFormId();
        if (this$backupFormId == null ? other$backupFormId != null : !this$backupFormId.equals(other$backupFormId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$isAdd = this.getIsAdd();
        final Object other$isAdd = other.getIsAdd();
        if (this$isAdd == null ? other$isAdd != null : !this$isAdd.equals(other$isAdd)) return false;
        final Object this$onShow = this.getOnShow();
        final Object other$onShow = other.getOnShow();
        if (this$onShow == null ? other$onShow != null : !this$onShow.equals(other$onShow)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$onceNode = this.getOnceNode();
        final Object other$onceNode = other.getOnceNode();
        if (this$onceNode == null ? other$onceNode != null : !this$onceNode.equals(other$onceNode)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$auditType = this.getAuditType();
        final Object other$auditType = other.getAuditType();
        if (this$auditType == null ? other$auditType != null : !this$auditType.equals(other$auditType)) return false;
        final Object this$approvers = this.getApprovers();
        final Object other$approvers = other.getApprovers();
        if (this$approvers == null ? other$approvers != null : !this$approvers.equals(other$approvers)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$operatorId = this.getOperatorId();
        final Object other$operatorId = other.getOperatorId();
        if (this$operatorId == null ? other$operatorId != null : !this$operatorId.equals(other$operatorId)) return false;
        final Object this$auditTime = this.getAuditTime();
        final Object other$auditTime = other.getAuditTime();
        if (this$auditTime == null ? other$auditTime != null : !this$auditTime.equals(other$auditTime)) return false;
        final Object this$feeAmount = this.getFeeAmount();
        final Object other$feeAmount = other.getFeeAmount();
        if (this$feeAmount == null ? other$feeAmount != null : !this$feeAmount.equals(other$feeAmount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessNodeBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $templateId = this.getTemplateId();
        result = result * PRIME + ($templateId == null ? 43 : $templateId.hashCode());
        final Object $sendMessage = this.getSendMessage();
        result = result * PRIME + ($sendMessage == null ? 43 : $sendMessage.hashCode());
        final Object $passId = this.getPassId();
        result = result * PRIME + ($passId == null ? 43 : $passId.hashCode());
        final Object $rejectId = this.getRejectId();
        result = result * PRIME + ($rejectId == null ? 43 : $rejectId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $backupFormId = this.getBackupFormId();
        result = result * PRIME + ($backupFormId == null ? 43 : $backupFormId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $isAdd = this.getIsAdd();
        result = result * PRIME + ($isAdd == null ? 43 : $isAdd.hashCode());
        final Object $onShow = this.getOnShow();
        result = result * PRIME + ($onShow == null ? 43 : $onShow.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $onceNode = this.getOnceNode();
        result = result * PRIME + ($onceNode == null ? 43 : $onceNode.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $auditType = this.getAuditType();
        result = result * PRIME + ($auditType == null ? 43 : $auditType.hashCode());
        final Object $approvers = this.getApprovers();
        result = result * PRIME + ($approvers == null ? 43 : $approvers.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $operatorId = this.getOperatorId();
        result = result * PRIME + ($operatorId == null ? 43 : $operatorId.hashCode());
        final Object $auditTime = this.getAuditTime();
        result = result * PRIME + ($auditTime == null ? 43 : $auditTime.hashCode());
        final Object $feeAmount = this.getFeeAmount();
        result = result * PRIME + ($feeAmount == null ? 43 : $feeAmount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessNodeBo(id=" + this.getId() + ", shId=" + this.getShId() + ", name=" + this.getName() + ", type=" + this.getType() + ", templateId=" + this.getTemplateId() + ", auditType=" + this.getAuditType() + ", sendMessage=" + this.getSendMessage() + ", approvers=" + this.getApprovers() + ", passId=" + this.getPassId() + ", rejectId=" + this.getRejectId() + ", formId=" + this.getFormId() + ", backupFormId=" + this.getBackupFormId() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", operatorId=" + this.getOperatorId() + ", sortOrder=" + this.getSortOrder() + ", isAdd=" + this.getIsAdd() + ", onShow=" + this.getOnShow() + ", auditTime=" + this.getAuditTime() + ", auditStatus=" + this.getAuditStatus() + ", subjectId=" + this.getSubjectId() + ", onceNode=" + this.getOnceNode() + ", feeAmount=" + this.getFeeAmount() + ")";
    }
}
