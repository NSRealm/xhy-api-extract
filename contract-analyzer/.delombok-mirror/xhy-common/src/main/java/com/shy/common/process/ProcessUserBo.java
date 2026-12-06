package com.shy.common.process;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class ProcessUserBo {
    /**
     * 操作人ID
     */
    private Long id;
    /**
     * 流程实例ID
     */
    private Long processId;
    private Long subjectId;
    /**
     * 审批人姓名
     */
    private String name;
    private String mobile;
    /**
     * 审批人类型
     */
    private String type;
    private Boolean isLeader;
    private Boolean isChecker;
    private Boolean reSubmit;
    private Boolean canRevoke;
    /**
     * 流程状态
     */
    private Integer processStatus;
    /**
     * 当前节点类型
     */
    private String nodeType;
    /**
     * 当前节点名称
     */
    private String nodeName;
    private String auditResultType;
    private Long nodeId;
    /**
     * 当前节点审批表单ID
     */
    private Long formId;
    /**
     * 当前节点填报开始时间（材料补充节点的时间窗，未配置为 null）
     */
    private Date startTime;
    /**
     * 当前节点填报结束时间（材料补充节点的时间窗，未配置为 null）
     */
    private Date endTime;
    private Map<String, Long> nodeFormIds;
    private Boolean canAudit;
    /**
     * 通过节点ID
     */
    private ProcessNodeBo passNode;
    /**
     * 驳回节点ID
     */
    private ProcessNodeBo rejectNode;
    //驳回原因
    private String rejectRemark;
    /**
     * 如果type是group，存放group下面的用户ID
     */
    private List<Long> userIds = new ArrayList<>();
    /**
     * 如果type是group，存放group下面的用户信息
     */
    private List<ProcessUserBo> groupUsers = new ArrayList<>();
    //已经处理了的userIds
    private List<Long> logOperateUserIds = new ArrayList<>();
    /**
     * 缴费金额
     */
    private BigDecimal feeAmount;

    /**
     * 操作人ID
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 流程实例ID
     */
    public Long getProcessId() {
        return this.processId;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 审批人姓名
     */
    public String getName() {
        return this.name;
    }

    public String getMobile() {
        return this.mobile;
    }

    /**
     * 审批人类型
     */
    public String getType() {
        return this.type;
    }

    public Boolean getIsLeader() {
        return this.isLeader;
    }

    public Boolean getIsChecker() {
        return this.isChecker;
    }

    public Boolean getReSubmit() {
        return this.reSubmit;
    }

    public Boolean getCanRevoke() {
        return this.canRevoke;
    }

    /**
     * 流程状态
     */
    public Integer getProcessStatus() {
        return this.processStatus;
    }

    /**
     * 当前节点类型
     */
    public String getNodeType() {
        return this.nodeType;
    }

    /**
     * 当前节点名称
     */
    public String getNodeName() {
        return this.nodeName;
    }

    public String getAuditResultType() {
        return this.auditResultType;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    /**
     * 当前节点审批表单ID
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 当前节点填报开始时间（材料补充节点的时间窗，未配置为 null）
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 当前节点填报结束时间（材料补充节点的时间窗，未配置为 null）
     */
    public Date getEndTime() {
        return this.endTime;
    }

    public Map<String, Long> getNodeFormIds() {
        return this.nodeFormIds;
    }

    public Boolean getCanAudit() {
        return this.canAudit;
    }

    /**
     * 通过节点ID
     */
    public ProcessNodeBo getPassNode() {
        return this.passNode;
    }

    /**
     * 驳回节点ID
     */
    public ProcessNodeBo getRejectNode() {
        return this.rejectNode;
    }

    public String getRejectRemark() {
        return this.rejectRemark;
    }

    /**
     * 如果type是group，存放group下面的用户ID
     */
    public List<Long> getUserIds() {
        return this.userIds;
    }

    /**
     * 如果type是group，存放group下面的用户信息
     */
    public List<ProcessUserBo> getGroupUsers() {
        return this.groupUsers;
    }

    public List<Long> getLogOperateUserIds() {
        return this.logOperateUserIds;
    }

    /**
     * 缴费金额
     */
    public BigDecimal getFeeAmount() {
        return this.feeAmount;
    }

    /**
     * 操作人ID
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 流程实例ID
     */
    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 审批人姓名
     */
    public void setName(final String name) {
        this.name = name;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 审批人类型
     */
    public void setType(final String type) {
        this.type = type;
    }

    public void setIsLeader(final Boolean isLeader) {
        this.isLeader = isLeader;
    }

    public void setIsChecker(final Boolean isChecker) {
        this.isChecker = isChecker;
    }

    public void setReSubmit(final Boolean reSubmit) {
        this.reSubmit = reSubmit;
    }

    public void setCanRevoke(final Boolean canRevoke) {
        this.canRevoke = canRevoke;
    }

    /**
     * 流程状态
     */
    public void setProcessStatus(final Integer processStatus) {
        this.processStatus = processStatus;
    }

    /**
     * 当前节点类型
     */
    public void setNodeType(final String nodeType) {
        this.nodeType = nodeType;
    }

    /**
     * 当前节点名称
     */
    public void setNodeName(final String nodeName) {
        this.nodeName = nodeName;
    }

    public void setAuditResultType(final String auditResultType) {
        this.auditResultType = auditResultType;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    /**
     * 当前节点审批表单ID
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 当前节点填报开始时间（材料补充节点的时间窗，未配置为 null）
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 当前节点填报结束时间（材料补充节点的时间窗，未配置为 null）
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setNodeFormIds(final Map<String, Long> nodeFormIds) {
        this.nodeFormIds = nodeFormIds;
    }

    public void setCanAudit(final Boolean canAudit) {
        this.canAudit = canAudit;
    }

    /**
     * 通过节点ID
     */
    public void setPassNode(final ProcessNodeBo passNode) {
        this.passNode = passNode;
    }

    /**
     * 驳回节点ID
     */
    public void setRejectNode(final ProcessNodeBo rejectNode) {
        this.rejectNode = rejectNode;
    }

    public void setRejectRemark(final String rejectRemark) {
        this.rejectRemark = rejectRemark;
    }

    /**
     * 如果type是group，存放group下面的用户ID
     */
    public void setUserIds(final List<Long> userIds) {
        this.userIds = userIds;
    }

    /**
     * 如果type是group，存放group下面的用户信息
     */
    public void setGroupUsers(final List<ProcessUserBo> groupUsers) {
        this.groupUsers = groupUsers;
    }

    public void setLogOperateUserIds(final List<Long> logOperateUserIds) {
        this.logOperateUserIds = logOperateUserIds;
    }

    /**
     * 缴费金额
     */
    public void setFeeAmount(final BigDecimal feeAmount) {
        this.feeAmount = feeAmount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessUserBo)) return false;
        final ProcessUserBo other = (ProcessUserBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$isLeader = this.getIsLeader();
        final Object other$isLeader = other.getIsLeader();
        if (this$isLeader == null ? other$isLeader != null : !this$isLeader.equals(other$isLeader)) return false;
        final Object this$isChecker = this.getIsChecker();
        final Object other$isChecker = other.getIsChecker();
        if (this$isChecker == null ? other$isChecker != null : !this$isChecker.equals(other$isChecker)) return false;
        final Object this$reSubmit = this.getReSubmit();
        final Object other$reSubmit = other.getReSubmit();
        if (this$reSubmit == null ? other$reSubmit != null : !this$reSubmit.equals(other$reSubmit)) return false;
        final Object this$canRevoke = this.getCanRevoke();
        final Object other$canRevoke = other.getCanRevoke();
        if (this$canRevoke == null ? other$canRevoke != null : !this$canRevoke.equals(other$canRevoke)) return false;
        final Object this$processStatus = this.getProcessStatus();
        final Object other$processStatus = other.getProcessStatus();
        if (this$processStatus == null ? other$processStatus != null : !this$processStatus.equals(other$processStatus)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$canAudit = this.getCanAudit();
        final Object other$canAudit = other.getCanAudit();
        if (this$canAudit == null ? other$canAudit != null : !this$canAudit.equals(other$canAudit)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$nodeType = this.getNodeType();
        final Object other$nodeType = other.getNodeType();
        if (this$nodeType == null ? other$nodeType != null : !this$nodeType.equals(other$nodeType)) return false;
        final Object this$nodeName = this.getNodeName();
        final Object other$nodeName = other.getNodeName();
        if (this$nodeName == null ? other$nodeName != null : !this$nodeName.equals(other$nodeName)) return false;
        final Object this$auditResultType = this.getAuditResultType();
        final Object other$auditResultType = other.getAuditResultType();
        if (this$auditResultType == null ? other$auditResultType != null : !this$auditResultType.equals(other$auditResultType)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$nodeFormIds = this.getNodeFormIds();
        final Object other$nodeFormIds = other.getNodeFormIds();
        if (this$nodeFormIds == null ? other$nodeFormIds != null : !this$nodeFormIds.equals(other$nodeFormIds)) return false;
        final Object this$passNode = this.getPassNode();
        final Object other$passNode = other.getPassNode();
        if (this$passNode == null ? other$passNode != null : !this$passNode.equals(other$passNode)) return false;
        final Object this$rejectNode = this.getRejectNode();
        final Object other$rejectNode = other.getRejectNode();
        if (this$rejectNode == null ? other$rejectNode != null : !this$rejectNode.equals(other$rejectNode)) return false;
        final Object this$rejectRemark = this.getRejectRemark();
        final Object other$rejectRemark = other.getRejectRemark();
        if (this$rejectRemark == null ? other$rejectRemark != null : !this$rejectRemark.equals(other$rejectRemark)) return false;
        final Object this$userIds = this.getUserIds();
        final Object other$userIds = other.getUserIds();
        if (this$userIds == null ? other$userIds != null : !this$userIds.equals(other$userIds)) return false;
        final Object this$groupUsers = this.getGroupUsers();
        final Object other$groupUsers = other.getGroupUsers();
        if (this$groupUsers == null ? other$groupUsers != null : !this$groupUsers.equals(other$groupUsers)) return false;
        final Object this$logOperateUserIds = this.getLogOperateUserIds();
        final Object other$logOperateUserIds = other.getLogOperateUserIds();
        if (this$logOperateUserIds == null ? other$logOperateUserIds != null : !this$logOperateUserIds.equals(other$logOperateUserIds)) return false;
        final Object this$feeAmount = this.getFeeAmount();
        final Object other$feeAmount = other.getFeeAmount();
        if (this$feeAmount == null ? other$feeAmount != null : !this$feeAmount.equals(other$feeAmount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessUserBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $isLeader = this.getIsLeader();
        result = result * PRIME + ($isLeader == null ? 43 : $isLeader.hashCode());
        final Object $isChecker = this.getIsChecker();
        result = result * PRIME + ($isChecker == null ? 43 : $isChecker.hashCode());
        final Object $reSubmit = this.getReSubmit();
        result = result * PRIME + ($reSubmit == null ? 43 : $reSubmit.hashCode());
        final Object $canRevoke = this.getCanRevoke();
        result = result * PRIME + ($canRevoke == null ? 43 : $canRevoke.hashCode());
        final Object $processStatus = this.getProcessStatus();
        result = result * PRIME + ($processStatus == null ? 43 : $processStatus.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $canAudit = this.getCanAudit();
        result = result * PRIME + ($canAudit == null ? 43 : $canAudit.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $nodeType = this.getNodeType();
        result = result * PRIME + ($nodeType == null ? 43 : $nodeType.hashCode());
        final Object $nodeName = this.getNodeName();
        result = result * PRIME + ($nodeName == null ? 43 : $nodeName.hashCode());
        final Object $auditResultType = this.getAuditResultType();
        result = result * PRIME + ($auditResultType == null ? 43 : $auditResultType.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $nodeFormIds = this.getNodeFormIds();
        result = result * PRIME + ($nodeFormIds == null ? 43 : $nodeFormIds.hashCode());
        final Object $passNode = this.getPassNode();
        result = result * PRIME + ($passNode == null ? 43 : $passNode.hashCode());
        final Object $rejectNode = this.getRejectNode();
        result = result * PRIME + ($rejectNode == null ? 43 : $rejectNode.hashCode());
        final Object $rejectRemark = this.getRejectRemark();
        result = result * PRIME + ($rejectRemark == null ? 43 : $rejectRemark.hashCode());
        final Object $userIds = this.getUserIds();
        result = result * PRIME + ($userIds == null ? 43 : $userIds.hashCode());
        final Object $groupUsers = this.getGroupUsers();
        result = result * PRIME + ($groupUsers == null ? 43 : $groupUsers.hashCode());
        final Object $logOperateUserIds = this.getLogOperateUserIds();
        result = result * PRIME + ($logOperateUserIds == null ? 43 : $logOperateUserIds.hashCode());
        final Object $feeAmount = this.getFeeAmount();
        result = result * PRIME + ($feeAmount == null ? 43 : $feeAmount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessUserBo(id=" + this.getId() + ", processId=" + this.getProcessId() + ", subjectId=" + this.getSubjectId() + ", name=" + this.getName() + ", mobile=" + this.getMobile() + ", type=" + this.getType() + ", isLeader=" + this.getIsLeader() + ", isChecker=" + this.getIsChecker() + ", reSubmit=" + this.getReSubmit() + ", canRevoke=" + this.getCanRevoke() + ", processStatus=" + this.getProcessStatus() + ", nodeType=" + this.getNodeType() + ", nodeName=" + this.getNodeName() + ", auditResultType=" + this.getAuditResultType() + ", nodeId=" + this.getNodeId() + ", formId=" + this.getFormId() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", nodeFormIds=" + this.getNodeFormIds() + ", canAudit=" + this.getCanAudit() + ", passNode=" + this.getPassNode() + ", rejectNode=" + this.getRejectNode() + ", rejectRemark=" + this.getRejectRemark() + ", userIds=" + this.getUserIds() + ", groupUsers=" + this.getGroupUsers() + ", logOperateUserIds=" + this.getLogOperateUserIds() + ", feeAmount=" + this.getFeeAmount() + ")";
    }

    public ProcessUserBo() {
    }
}
