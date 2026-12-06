package com.shy.common.process.vo;

import cn.hutool.core.date.DateUtil;
import com.shy.common.enums.Constants;
import com.shy.common.process.ProcessLogBo;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessStatusEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.vo.ProcessLogVo;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;
import java.util.List;

public class ProcessToDoVo {
    private Long id;
    private Integer shId;
    private Long subjectId;
    /**
     * 证书审核记录ID
     */
    private Long auditId;
    private Integer processTemplateId;
    private Integer processType;
    /**
     * 证书审核操作类型
     */
    private Integer operateType;
    private Integer operateStatus;
    private Integer processStatus;
    /**
     * 当前审核节点ID
     */
    private Long nodeId;
    private Long logId;
    private Boolean canRollback;
    private String nodeType;
    private String remark;
    private String nodeName;
    private Long nodeFormId;
    private List<Long> operateUserIds;
    /**
     * 申请人ID
     */
    private Long applyUser;
    /**
     * 申请人姓名
     */
    private String applyUserName;
    private String applyUserCompany;
    private String applyUserMobile;
    /**
     * 申请人身份（商会职务）
     */
    private String applyUserJobName;
    /**
     * 申请主题
     */
    private String applySubject;
    /**
     * 申请时间
     */
    private Date createTime;
    //驳回原因
    private String rejectRemark;
    private String operateStatusShow;
    private String processTypeShow;
    private String processTemplateName;
    private String processStatusShow;
    private String createTimeStr;
    private List<ProcessLogVo> logs;
    private ProcessUserBo processUserBo;

    public String getProcessStatusShow() {
        ProcessStatusEnum statusEnum = ProcessStatusEnum.getByType(processStatus);
        if (statusEnum == ProcessStatusEnum.AUDITING && ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC.getCode().equals(nodeType)) {
            return ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC.getDesc();
        }
        return statusEnum == null ? "" : statusEnum.getDesc();
    }

    public String getOperateStatusShow() {
        return operateStatus == null ? "" : operateStatus == 1 ? "通过" : "驳回";
    }

    public String getProcessTypeShow() {
        if (processTemplateName != null && !processTemplateName.trim().isEmpty()) {
            return processTemplateName.trim();
        }
        ProcessTypeEnum typeEnum = ProcessTypeEnum.findByType(processType);
        return typeEnum == null ? "" : typeEnum.getDesc();
    }

    public String getCreateTimeStr() {
        if (createTime == null) {
            return "";
        }
        return DateUtil.format(createTime, Constants.STANDARD_DATE_TIME_FORMAT);
    }

    public ProcessToDoVo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 证书审核记录ID
     */
    public Long getAuditId() {
        return this.auditId;
    }

    public Integer getProcessTemplateId() {
        return this.processTemplateId;
    }

    public Integer getProcessType() {
        return this.processType;
    }

    /**
     * 证书审核操作类型
     */
    public Integer getOperateType() {
        return this.operateType;
    }

    public Integer getOperateStatus() {
        return this.operateStatus;
    }

    public Integer getProcessStatus() {
        return this.processStatus;
    }

    /**
     * 当前审核节点ID
     */
    public Long getNodeId() {
        return this.nodeId;
    }

    public Long getLogId() {
        return this.logId;
    }

    public Boolean getCanRollback() {
        return this.canRollback;
    }

    public String getNodeType() {
        return this.nodeType;
    }

    public String getRemark() {
        return this.remark;
    }

    public String getNodeName() {
        return this.nodeName;
    }

    public Long getNodeFormId() {
        return this.nodeFormId;
    }

    public List<Long> getOperateUserIds() {
        return this.operateUserIds;
    }

    /**
     * 申请人ID
     */
    public Long getApplyUser() {
        return this.applyUser;
    }

    /**
     * 申请人姓名
     */
    public String getApplyUserName() {
        return this.applyUserName;
    }

    public String getApplyUserCompany() {
        return this.applyUserCompany;
    }

    public String getApplyUserMobile() {
        return this.applyUserMobile;
    }

    /**
     * 申请人身份（商会职务）
     */
    public String getApplyUserJobName() {
        return this.applyUserJobName;
    }

    /**
     * 申请主题
     */
    public String getApplySubject() {
        return this.applySubject;
    }

    /**
     * 申请时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    public String getRejectRemark() {
        return this.rejectRemark;
    }

    public String getProcessTemplateName() {
        return this.processTemplateName;
    }

    public List<ProcessLogVo> getLogs() {
        return this.logs;
    }

    public ProcessUserBo getProcessUserBo() {
        return this.processUserBo;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 证书审核记录ID
     */
    public void setAuditId(final Long auditId) {
        this.auditId = auditId;
    }

    public void setProcessTemplateId(final Integer processTemplateId) {
        this.processTemplateId = processTemplateId;
    }

    public void setProcessType(final Integer processType) {
        this.processType = processType;
    }

    /**
     * 证书审核操作类型
     */
    public void setOperateType(final Integer operateType) {
        this.operateType = operateType;
    }

    public void setOperateStatus(final Integer operateStatus) {
        this.operateStatus = operateStatus;
    }

    public void setProcessStatus(final Integer processStatus) {
        this.processStatus = processStatus;
    }

    /**
     * 当前审核节点ID
     */
    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setLogId(final Long logId) {
        this.logId = logId;
    }

    public void setCanRollback(final Boolean canRollback) {
        this.canRollback = canRollback;
    }

    public void setNodeType(final String nodeType) {
        this.nodeType = nodeType;
    }

    public void setRemark(final String remark) {
        this.remark = remark;
    }

    public void setNodeName(final String nodeName) {
        this.nodeName = nodeName;
    }

    public void setNodeFormId(final Long nodeFormId) {
        this.nodeFormId = nodeFormId;
    }

    public void setOperateUserIds(final List<Long> operateUserIds) {
        this.operateUserIds = operateUserIds;
    }

    /**
     * 申请人ID
     */
    public void setApplyUser(final Long applyUser) {
        this.applyUser = applyUser;
    }

    /**
     * 申请人姓名
     */
    public void setApplyUserName(final String applyUserName) {
        this.applyUserName = applyUserName;
    }

    public void setApplyUserCompany(final String applyUserCompany) {
        this.applyUserCompany = applyUserCompany;
    }

    public void setApplyUserMobile(final String applyUserMobile) {
        this.applyUserMobile = applyUserMobile;
    }

    /**
     * 申请人身份（商会职务）
     */
    public void setApplyUserJobName(final String applyUserJobName) {
        this.applyUserJobName = applyUserJobName;
    }

    /**
     * 申请主题
     */
    public void setApplySubject(final String applySubject) {
        this.applySubject = applySubject;
    }

    /**
     * 申请时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setRejectRemark(final String rejectRemark) {
        this.rejectRemark = rejectRemark;
    }

    public void setOperateStatusShow(final String operateStatusShow) {
        this.operateStatusShow = operateStatusShow;
    }

    public void setProcessTypeShow(final String processTypeShow) {
        this.processTypeShow = processTypeShow;
    }

    public void setProcessTemplateName(final String processTemplateName) {
        this.processTemplateName = processTemplateName;
    }

    public void setProcessStatusShow(final String processStatusShow) {
        this.processStatusShow = processStatusShow;
    }

    public void setCreateTimeStr(final String createTimeStr) {
        this.createTimeStr = createTimeStr;
    }

    public void setLogs(final List<ProcessLogVo> logs) {
        this.logs = logs;
    }

    public void setProcessUserBo(final ProcessUserBo processUserBo) {
        this.processUserBo = processUserBo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessToDoVo)) return false;
        final ProcessToDoVo other = (ProcessToDoVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$auditId = this.getAuditId();
        final Object other$auditId = other.getAuditId();
        if (this$auditId == null ? other$auditId != null : !this$auditId.equals(other$auditId)) return false;
        final Object this$processTemplateId = this.getProcessTemplateId();
        final Object other$processTemplateId = other.getProcessTemplateId();
        if (this$processTemplateId == null ? other$processTemplateId != null : !this$processTemplateId.equals(other$processTemplateId)) return false;
        final Object this$processType = this.getProcessType();
        final Object other$processType = other.getProcessType();
        if (this$processType == null ? other$processType != null : !this$processType.equals(other$processType)) return false;
        final Object this$operateType = this.getOperateType();
        final Object other$operateType = other.getOperateType();
        if (this$operateType == null ? other$operateType != null : !this$operateType.equals(other$operateType)) return false;
        final Object this$operateStatus = this.getOperateStatus();
        final Object other$operateStatus = other.getOperateStatus();
        if (this$operateStatus == null ? other$operateStatus != null : !this$operateStatus.equals(other$operateStatus)) return false;
        final Object this$processStatus = this.getProcessStatus();
        final Object other$processStatus = other.getProcessStatus();
        if (this$processStatus == null ? other$processStatus != null : !this$processStatus.equals(other$processStatus)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$logId = this.getLogId();
        final Object other$logId = other.getLogId();
        if (this$logId == null ? other$logId != null : !this$logId.equals(other$logId)) return false;
        final Object this$canRollback = this.getCanRollback();
        final Object other$canRollback = other.getCanRollback();
        if (this$canRollback == null ? other$canRollback != null : !this$canRollback.equals(other$canRollback)) return false;
        final Object this$nodeFormId = this.getNodeFormId();
        final Object other$nodeFormId = other.getNodeFormId();
        if (this$nodeFormId == null ? other$nodeFormId != null : !this$nodeFormId.equals(other$nodeFormId)) return false;
        final Object this$applyUser = this.getApplyUser();
        final Object other$applyUser = other.getApplyUser();
        if (this$applyUser == null ? other$applyUser != null : !this$applyUser.equals(other$applyUser)) return false;
        final Object this$nodeType = this.getNodeType();
        final Object other$nodeType = other.getNodeType();
        if (this$nodeType == null ? other$nodeType != null : !this$nodeType.equals(other$nodeType)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$nodeName = this.getNodeName();
        final Object other$nodeName = other.getNodeName();
        if (this$nodeName == null ? other$nodeName != null : !this$nodeName.equals(other$nodeName)) return false;
        final Object this$operateUserIds = this.getOperateUserIds();
        final Object other$operateUserIds = other.getOperateUserIds();
        if (this$operateUserIds == null ? other$operateUserIds != null : !this$operateUserIds.equals(other$operateUserIds)) return false;
        final Object this$applyUserName = this.getApplyUserName();
        final Object other$applyUserName = other.getApplyUserName();
        if (this$applyUserName == null ? other$applyUserName != null : !this$applyUserName.equals(other$applyUserName)) return false;
        final Object this$applyUserCompany = this.getApplyUserCompany();
        final Object other$applyUserCompany = other.getApplyUserCompany();
        if (this$applyUserCompany == null ? other$applyUserCompany != null : !this$applyUserCompany.equals(other$applyUserCompany)) return false;
        final Object this$applyUserMobile = this.getApplyUserMobile();
        final Object other$applyUserMobile = other.getApplyUserMobile();
        if (this$applyUserMobile == null ? other$applyUserMobile != null : !this$applyUserMobile.equals(other$applyUserMobile)) return false;
        final Object this$applyUserJobName = this.getApplyUserJobName();
        final Object other$applyUserJobName = other.getApplyUserJobName();
        if (this$applyUserJobName == null ? other$applyUserJobName != null : !this$applyUserJobName.equals(other$applyUserJobName)) return false;
        final Object this$applySubject = this.getApplySubject();
        final Object other$applySubject = other.getApplySubject();
        if (this$applySubject == null ? other$applySubject != null : !this$applySubject.equals(other$applySubject)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$rejectRemark = this.getRejectRemark();
        final Object other$rejectRemark = other.getRejectRemark();
        if (this$rejectRemark == null ? other$rejectRemark != null : !this$rejectRemark.equals(other$rejectRemark)) return false;
        final Object this$operateStatusShow = this.getOperateStatusShow();
        final Object other$operateStatusShow = other.getOperateStatusShow();
        if (this$operateStatusShow == null ? other$operateStatusShow != null : !this$operateStatusShow.equals(other$operateStatusShow)) return false;
        final Object this$processTypeShow = this.getProcessTypeShow();
        final Object other$processTypeShow = other.getProcessTypeShow();
        if (this$processTypeShow == null ? other$processTypeShow != null : !this$processTypeShow.equals(other$processTypeShow)) return false;
        final Object this$processTemplateName = this.getProcessTemplateName();
        final Object other$processTemplateName = other.getProcessTemplateName();
        if (this$processTemplateName == null ? other$processTemplateName != null : !this$processTemplateName.equals(other$processTemplateName)) return false;
        final Object this$processStatusShow = this.getProcessStatusShow();
        final Object other$processStatusShow = other.getProcessStatusShow();
        if (this$processStatusShow == null ? other$processStatusShow != null : !this$processStatusShow.equals(other$processStatusShow)) return false;
        final Object this$createTimeStr = this.getCreateTimeStr();
        final Object other$createTimeStr = other.getCreateTimeStr();
        if (this$createTimeStr == null ? other$createTimeStr != null : !this$createTimeStr.equals(other$createTimeStr)) return false;
        final Object this$logs = this.getLogs();
        final Object other$logs = other.getLogs();
        if (this$logs == null ? other$logs != null : !this$logs.equals(other$logs)) return false;
        final Object this$processUserBo = this.getProcessUserBo();
        final Object other$processUserBo = other.getProcessUserBo();
        if (this$processUserBo == null ? other$processUserBo != null : !this$processUserBo.equals(other$processUserBo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessToDoVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $auditId = this.getAuditId();
        result = result * PRIME + ($auditId == null ? 43 : $auditId.hashCode());
        final Object $processTemplateId = this.getProcessTemplateId();
        result = result * PRIME + ($processTemplateId == null ? 43 : $processTemplateId.hashCode());
        final Object $processType = this.getProcessType();
        result = result * PRIME + ($processType == null ? 43 : $processType.hashCode());
        final Object $operateType = this.getOperateType();
        result = result * PRIME + ($operateType == null ? 43 : $operateType.hashCode());
        final Object $operateStatus = this.getOperateStatus();
        result = result * PRIME + ($operateStatus == null ? 43 : $operateStatus.hashCode());
        final Object $processStatus = this.getProcessStatus();
        result = result * PRIME + ($processStatus == null ? 43 : $processStatus.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $logId = this.getLogId();
        result = result * PRIME + ($logId == null ? 43 : $logId.hashCode());
        final Object $canRollback = this.getCanRollback();
        result = result * PRIME + ($canRollback == null ? 43 : $canRollback.hashCode());
        final Object $nodeFormId = this.getNodeFormId();
        result = result * PRIME + ($nodeFormId == null ? 43 : $nodeFormId.hashCode());
        final Object $applyUser = this.getApplyUser();
        result = result * PRIME + ($applyUser == null ? 43 : $applyUser.hashCode());
        final Object $nodeType = this.getNodeType();
        result = result * PRIME + ($nodeType == null ? 43 : $nodeType.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $nodeName = this.getNodeName();
        result = result * PRIME + ($nodeName == null ? 43 : $nodeName.hashCode());
        final Object $operateUserIds = this.getOperateUserIds();
        result = result * PRIME + ($operateUserIds == null ? 43 : $operateUserIds.hashCode());
        final Object $applyUserName = this.getApplyUserName();
        result = result * PRIME + ($applyUserName == null ? 43 : $applyUserName.hashCode());
        final Object $applyUserCompany = this.getApplyUserCompany();
        result = result * PRIME + ($applyUserCompany == null ? 43 : $applyUserCompany.hashCode());
        final Object $applyUserMobile = this.getApplyUserMobile();
        result = result * PRIME + ($applyUserMobile == null ? 43 : $applyUserMobile.hashCode());
        final Object $applyUserJobName = this.getApplyUserJobName();
        result = result * PRIME + ($applyUserJobName == null ? 43 : $applyUserJobName.hashCode());
        final Object $applySubject = this.getApplySubject();
        result = result * PRIME + ($applySubject == null ? 43 : $applySubject.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $rejectRemark = this.getRejectRemark();
        result = result * PRIME + ($rejectRemark == null ? 43 : $rejectRemark.hashCode());
        final Object $operateStatusShow = this.getOperateStatusShow();
        result = result * PRIME + ($operateStatusShow == null ? 43 : $operateStatusShow.hashCode());
        final Object $processTypeShow = this.getProcessTypeShow();
        result = result * PRIME + ($processTypeShow == null ? 43 : $processTypeShow.hashCode());
        final Object $processTemplateName = this.getProcessTemplateName();
        result = result * PRIME + ($processTemplateName == null ? 43 : $processTemplateName.hashCode());
        final Object $processStatusShow = this.getProcessStatusShow();
        result = result * PRIME + ($processStatusShow == null ? 43 : $processStatusShow.hashCode());
        final Object $createTimeStr = this.getCreateTimeStr();
        result = result * PRIME + ($createTimeStr == null ? 43 : $createTimeStr.hashCode());
        final Object $logs = this.getLogs();
        result = result * PRIME + ($logs == null ? 43 : $logs.hashCode());
        final Object $processUserBo = this.getProcessUserBo();
        result = result * PRIME + ($processUserBo == null ? 43 : $processUserBo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessToDoVo(id=" + this.getId() + ", shId=" + this.getShId() + ", subjectId=" + this.getSubjectId() + ", auditId=" + this.getAuditId() + ", processTemplateId=" + this.getProcessTemplateId() + ", processType=" + this.getProcessType() + ", operateType=" + this.getOperateType() + ", operateStatus=" + this.getOperateStatus() + ", processStatus=" + this.getProcessStatus() + ", nodeId=" + this.getNodeId() + ", logId=" + this.getLogId() + ", canRollback=" + this.getCanRollback() + ", nodeType=" + this.getNodeType() + ", remark=" + this.getRemark() + ", nodeName=" + this.getNodeName() + ", nodeFormId=" + this.getNodeFormId() + ", operateUserIds=" + this.getOperateUserIds() + ", applyUser=" + this.getApplyUser() + ", applyUserName=" + this.getApplyUserName() + ", applyUserCompany=" + this.getApplyUserCompany() + ", applyUserMobile=" + this.getApplyUserMobile() + ", applyUserJobName=" + this.getApplyUserJobName() + ", applySubject=" + this.getApplySubject() + ", createTime=" + this.getCreateTime() + ", rejectRemark=" + this.getRejectRemark() + ", operateStatusShow=" + this.getOperateStatusShow() + ", processTypeShow=" + this.getProcessTypeShow() + ", processTemplateName=" + this.getProcessTemplateName() + ", processStatusShow=" + this.getProcessStatusShow() + ", createTimeStr=" + this.getCreateTimeStr() + ", logs=" + this.getLogs() + ", processUserBo=" + this.getProcessUserBo() + ")";
    }
}
