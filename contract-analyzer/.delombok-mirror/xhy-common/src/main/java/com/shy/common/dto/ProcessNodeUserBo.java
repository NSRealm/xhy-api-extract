package com.shy.common.dto;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author lxl
 * @Description
 * @createTime 2025年09月23日 15:10:00
 */
public class ProcessNodeUserBo {
    private Long id;
    private Integer shId;
    /**
     * 流程实例ID
     */
    private Long processId;
    /**
     * 用户组ID
     */
    private Long groupId;
    private Boolean temporary;
    private Long userId;
    private String username;
    private String companyName;
    private String mobile;
    private Boolean isChecker;
    private Boolean isLeader;
    private Boolean deleted;
    private Date createTime;
    private Date updateTime;
    /**
     * 流程节点信息
     */
    private Long nodeId;
    private String nodeName;
    private Integer nodeSort;
    private String nodeType;
    private Long formId;
    /**
     * 以下为流程审批日志参数 如未提交则为空
     */
    private BigDecimal score;
    private String auditResultType;
    private String remark;
    private Long processLogId;
    private Integer nodeStatus;
    private Date auditTime;
    private Integer operateStatus;

    public ProcessNodeUserBo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 流程实例ID
     */
    public Long getProcessId() {
        return this.processId;
    }

    /**
     * 用户组ID
     */
    public Long getGroupId() {
        return this.groupId;
    }

    public Boolean getTemporary() {
        return this.temporary;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getMobile() {
        return this.mobile;
    }

    public Boolean getIsChecker() {
        return this.isChecker;
    }

    public Boolean getIsLeader() {
        return this.isLeader;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 流程节点信息
     */
    public Long getNodeId() {
        return this.nodeId;
    }

    public String getNodeName() {
        return this.nodeName;
    }

    public Integer getNodeSort() {
        return this.nodeSort;
    }

    public String getNodeType() {
        return this.nodeType;
    }

    public Long getFormId() {
        return this.formId;
    }

    /**
     * 以下为流程审批日志参数 如未提交则为空
     */
    public BigDecimal getScore() {
        return this.score;
    }

    public String getAuditResultType() {
        return this.auditResultType;
    }

    public String getRemark() {
        return this.remark;
    }

    public Long getProcessLogId() {
        return this.processLogId;
    }

    public Integer getNodeStatus() {
        return this.nodeStatus;
    }

    public Date getAuditTime() {
        return this.auditTime;
    }

    public Integer getOperateStatus() {
        return this.operateStatus;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 流程实例ID
     */
    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    /**
     * 用户组ID
     */
    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    public void setTemporary(final Boolean temporary) {
        this.temporary = temporary;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setIsChecker(final Boolean isChecker) {
        this.isChecker = isChecker;
    }

    public void setIsLeader(final Boolean isLeader) {
        this.isLeader = isLeader;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 流程节点信息
     */
    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setNodeName(final String nodeName) {
        this.nodeName = nodeName;
    }

    public void setNodeSort(final Integer nodeSort) {
        this.nodeSort = nodeSort;
    }

    public void setNodeType(final String nodeType) {
        this.nodeType = nodeType;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 以下为流程审批日志参数 如未提交则为空
     */
    public void setScore(final BigDecimal score) {
        this.score = score;
    }

    public void setAuditResultType(final String auditResultType) {
        this.auditResultType = auditResultType;
    }

    public void setRemark(final String remark) {
        this.remark = remark;
    }

    public void setProcessLogId(final Long processLogId) {
        this.processLogId = processLogId;
    }

    public void setNodeStatus(final Integer nodeStatus) {
        this.nodeStatus = nodeStatus;
    }

    public void setAuditTime(final Date auditTime) {
        this.auditTime = auditTime;
    }

    public void setOperateStatus(final Integer operateStatus) {
        this.operateStatus = operateStatus;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessNodeUserBo)) return false;
        final ProcessNodeUserBo other = (ProcessNodeUserBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$temporary = this.getTemporary();
        final Object other$temporary = other.getTemporary();
        if (this$temporary == null ? other$temporary != null : !this$temporary.equals(other$temporary)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$isChecker = this.getIsChecker();
        final Object other$isChecker = other.getIsChecker();
        if (this$isChecker == null ? other$isChecker != null : !this$isChecker.equals(other$isChecker)) return false;
        final Object this$isLeader = this.getIsLeader();
        final Object other$isLeader = other.getIsLeader();
        if (this$isLeader == null ? other$isLeader != null : !this$isLeader.equals(other$isLeader)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$nodeSort = this.getNodeSort();
        final Object other$nodeSort = other.getNodeSort();
        if (this$nodeSort == null ? other$nodeSort != null : !this$nodeSort.equals(other$nodeSort)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$processLogId = this.getProcessLogId();
        final Object other$processLogId = other.getProcessLogId();
        if (this$processLogId == null ? other$processLogId != null : !this$processLogId.equals(other$processLogId)) return false;
        final Object this$nodeStatus = this.getNodeStatus();
        final Object other$nodeStatus = other.getNodeStatus();
        if (this$nodeStatus == null ? other$nodeStatus != null : !this$nodeStatus.equals(other$nodeStatus)) return false;
        final Object this$operateStatus = this.getOperateStatus();
        final Object other$operateStatus = other.getOperateStatus();
        if (this$operateStatus == null ? other$operateStatus != null : !this$operateStatus.equals(other$operateStatus)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$nodeName = this.getNodeName();
        final Object other$nodeName = other.getNodeName();
        if (this$nodeName == null ? other$nodeName != null : !this$nodeName.equals(other$nodeName)) return false;
        final Object this$nodeType = this.getNodeType();
        final Object other$nodeType = other.getNodeType();
        if (this$nodeType == null ? other$nodeType != null : !this$nodeType.equals(other$nodeType)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$auditResultType = this.getAuditResultType();
        final Object other$auditResultType = other.getAuditResultType();
        if (this$auditResultType == null ? other$auditResultType != null : !this$auditResultType.equals(other$auditResultType)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$auditTime = this.getAuditTime();
        final Object other$auditTime = other.getAuditTime();
        if (this$auditTime == null ? other$auditTime != null : !this$auditTime.equals(other$auditTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessNodeUserBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $temporary = this.getTemporary();
        result = result * PRIME + ($temporary == null ? 43 : $temporary.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $isChecker = this.getIsChecker();
        result = result * PRIME + ($isChecker == null ? 43 : $isChecker.hashCode());
        final Object $isLeader = this.getIsLeader();
        result = result * PRIME + ($isLeader == null ? 43 : $isLeader.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $nodeSort = this.getNodeSort();
        result = result * PRIME + ($nodeSort == null ? 43 : $nodeSort.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $processLogId = this.getProcessLogId();
        result = result * PRIME + ($processLogId == null ? 43 : $processLogId.hashCode());
        final Object $nodeStatus = this.getNodeStatus();
        result = result * PRIME + ($nodeStatus == null ? 43 : $nodeStatus.hashCode());
        final Object $operateStatus = this.getOperateStatus();
        result = result * PRIME + ($operateStatus == null ? 43 : $operateStatus.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $nodeName = this.getNodeName();
        result = result * PRIME + ($nodeName == null ? 43 : $nodeName.hashCode());
        final Object $nodeType = this.getNodeType();
        result = result * PRIME + ($nodeType == null ? 43 : $nodeType.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $auditResultType = this.getAuditResultType();
        result = result * PRIME + ($auditResultType == null ? 43 : $auditResultType.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $auditTime = this.getAuditTime();
        result = result * PRIME + ($auditTime == null ? 43 : $auditTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessNodeUserBo(id=" + this.getId() + ", shId=" + this.getShId() + ", processId=" + this.getProcessId() + ", groupId=" + this.getGroupId() + ", temporary=" + this.getTemporary() + ", userId=" + this.getUserId() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", mobile=" + this.getMobile() + ", isChecker=" + this.getIsChecker() + ", isLeader=" + this.getIsLeader() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", nodeId=" + this.getNodeId() + ", nodeName=" + this.getNodeName() + ", nodeSort=" + this.getNodeSort() + ", nodeType=" + this.getNodeType() + ", formId=" + this.getFormId() + ", score=" + this.getScore() + ", auditResultType=" + this.getAuditResultType() + ", remark=" + this.getRemark() + ", processLogId=" + this.getProcessLogId() + ", nodeStatus=" + this.getNodeStatus() + ", auditTime=" + this.getAuditTime() + ", operateStatus=" + this.getOperateStatus() + ")";
    }
}
