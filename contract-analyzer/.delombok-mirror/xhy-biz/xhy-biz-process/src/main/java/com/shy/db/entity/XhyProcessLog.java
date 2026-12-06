package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_process_log`")
public class XhyProcessLog implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 流程实例ID
     */
    @Column(name = "`process_id`")
    private Long processId;
    /**
     * 流程节点ID
     */
    @Column(name = "`node_id`")
    private Long nodeId;
    /**
     * 流程节点名称
     */
    @Column(name = "`node_name`")
    private String nodeName;
    /**
     * 流程表单ID
     */
    @Column(name = "`form_id`")
    private Long formId;
    /**
     * 本次审核上传的文件随日志保留，不依赖当前节点配置。
     */
    @Column(name = "`form_file`")
    private String formFile;
    /**
     * 流程节点状态
     */
    @Column(name = "`node_status`")
    private Integer nodeStatus;
    /**
     * 流程节点状态
     */
    @Column(name = "`is_checker`")
    private Boolean isChecker;
    /**
     * 操作人
     */
    @Column(name = "`operate_user`")
    private Long operateUser;
    /**
     * 操作单位
     */
    @Column(name = "`opreate_company`")
    private Long opreateCompany;
    /**
     * 操作状态 1 通过  -1  驳回 -2 拒绝(等价于 -1 + 结束节点)
     */
    @Column(name = "`operate_status`")
    private Integer operateStatus;
    /**
     * 审批撤回
     */
    @Column(name = "`rolled_back`")
    private Boolean rolledBack;
    /**
     * 手写签名
     */
    @Column(name = "`sign_url`")
    private String signUrl;
    /**
     * 审核人备注
     */
    @Column(name = "`remark`")
    private String remark;
    @Column(name = "`score`")
    private Double score;
    @Column(name = "`final_score`")
    private Double finalScore;
    @Column(name = "`audit_result_type`")
    private String auditResultType;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String operateUserName;
    /**
     * 操作人手机号（姓名缺失时前端用于展示）
     */
    @Transient
    private String operateUserMobile;
    @Transient
    private String nodeType;
    @Transient
    private String operateCompanyName;

    public XhyProcessLog() {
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
     * 流程节点ID
     */
    public Long getNodeId() {
        return this.nodeId;
    }

    /**
     * 流程节点名称
     */
    public String getNodeName() {
        return this.nodeName;
    }

    /**
     * 流程表单ID
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 本次审核上传的文件随日志保留，不依赖当前节点配置。
     */
    public String getFormFile() {
        return this.formFile;
    }

    /**
     * 流程节点状态
     */
    public Integer getNodeStatus() {
        return this.nodeStatus;
    }

    /**
     * 流程节点状态
     */
    public Boolean getIsChecker() {
        return this.isChecker;
    }

    /**
     * 操作人
     */
    public Long getOperateUser() {
        return this.operateUser;
    }

    /**
     * 操作单位
     */
    public Long getOpreateCompany() {
        return this.opreateCompany;
    }

    /**
     * 操作状态 1 通过  -1  驳回 -2 拒绝(等价于 -1 + 结束节点)
     */
    public Integer getOperateStatus() {
        return this.operateStatus;
    }

    /**
     * 审批撤回
     */
    public Boolean getRolledBack() {
        return this.rolledBack;
    }

    /**
     * 手写签名
     */
    public String getSignUrl() {
        return this.signUrl;
    }

    /**
     * 审核人备注
     */
    public String getRemark() {
        return this.remark;
    }

    public Double getScore() {
        return this.score;
    }

    public Double getFinalScore() {
        return this.finalScore;
    }

    public String getAuditResultType() {
        return this.auditResultType;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public String getOperateUserName() {
        return this.operateUserName;
    }

    /**
     * 操作人手机号（姓名缺失时前端用于展示）
     */
    public String getOperateUserMobile() {
        return this.operateUserMobile;
    }

    public String getNodeType() {
        return this.nodeType;
    }

    public String getOperateCompanyName() {
        return this.operateCompanyName;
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
     * 流程节点ID
     */
    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    /**
     * 流程节点名称
     */
    public void setNodeName(final String nodeName) {
        this.nodeName = nodeName;
    }

    /**
     * 流程表单ID
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 本次审核上传的文件随日志保留，不依赖当前节点配置。
     */
    public void setFormFile(final String formFile) {
        this.formFile = formFile;
    }

    /**
     * 流程节点状态
     */
    public void setNodeStatus(final Integer nodeStatus) {
        this.nodeStatus = nodeStatus;
    }

    /**
     * 流程节点状态
     */
    public void setIsChecker(final Boolean isChecker) {
        this.isChecker = isChecker;
    }

    /**
     * 操作人
     */
    public void setOperateUser(final Long operateUser) {
        this.operateUser = operateUser;
    }

    /**
     * 操作单位
     */
    public void setOpreateCompany(final Long opreateCompany) {
        this.opreateCompany = opreateCompany;
    }

    /**
     * 操作状态 1 通过  -1  驳回 -2 拒绝(等价于 -1 + 结束节点)
     */
    public void setOperateStatus(final Integer operateStatus) {
        this.operateStatus = operateStatus;
    }

    /**
     * 审批撤回
     */
    public void setRolledBack(final Boolean rolledBack) {
        this.rolledBack = rolledBack;
    }

    /**
     * 手写签名
     */
    public void setSignUrl(final String signUrl) {
        this.signUrl = signUrl;
    }

    /**
     * 审核人备注
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    public void setScore(final Double score) {
        this.score = score;
    }

    public void setFinalScore(final Double finalScore) {
        this.finalScore = finalScore;
    }

    public void setAuditResultType(final String auditResultType) {
        this.auditResultType = auditResultType;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setOperateUserName(final String operateUserName) {
        this.operateUserName = operateUserName;
    }

    /**
     * 操作人手机号（姓名缺失时前端用于展示）
     */
    public void setOperateUserMobile(final String operateUserMobile) {
        this.operateUserMobile = operateUserMobile;
    }

    public void setNodeType(final String nodeType) {
        this.nodeType = nodeType;
    }

    public void setOperateCompanyName(final String operateCompanyName) {
        this.operateCompanyName = operateCompanyName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProcessLog)) return false;
        final XhyProcessLog other = (XhyProcessLog) o;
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
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$nodeStatus = this.getNodeStatus();
        final Object other$nodeStatus = other.getNodeStatus();
        if (this$nodeStatus == null ? other$nodeStatus != null : !this$nodeStatus.equals(other$nodeStatus)) return false;
        final Object this$isChecker = this.getIsChecker();
        final Object other$isChecker = other.getIsChecker();
        if (this$isChecker == null ? other$isChecker != null : !this$isChecker.equals(other$isChecker)) return false;
        final Object this$operateUser = this.getOperateUser();
        final Object other$operateUser = other.getOperateUser();
        if (this$operateUser == null ? other$operateUser != null : !this$operateUser.equals(other$operateUser)) return false;
        final Object this$opreateCompany = this.getOpreateCompany();
        final Object other$opreateCompany = other.getOpreateCompany();
        if (this$opreateCompany == null ? other$opreateCompany != null : !this$opreateCompany.equals(other$opreateCompany)) return false;
        final Object this$operateStatus = this.getOperateStatus();
        final Object other$operateStatus = other.getOperateStatus();
        if (this$operateStatus == null ? other$operateStatus != null : !this$operateStatus.equals(other$operateStatus)) return false;
        final Object this$rolledBack = this.getRolledBack();
        final Object other$rolledBack = other.getRolledBack();
        if (this$rolledBack == null ? other$rolledBack != null : !this$rolledBack.equals(other$rolledBack)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$finalScore = this.getFinalScore();
        final Object other$finalScore = other.getFinalScore();
        if (this$finalScore == null ? other$finalScore != null : !this$finalScore.equals(other$finalScore)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$nodeName = this.getNodeName();
        final Object other$nodeName = other.getNodeName();
        if (this$nodeName == null ? other$nodeName != null : !this$nodeName.equals(other$nodeName)) return false;
        final Object this$formFile = this.getFormFile();
        final Object other$formFile = other.getFormFile();
        if (this$formFile == null ? other$formFile != null : !this$formFile.equals(other$formFile)) return false;
        final Object this$signUrl = this.getSignUrl();
        final Object other$signUrl = other.getSignUrl();
        if (this$signUrl == null ? other$signUrl != null : !this$signUrl.equals(other$signUrl)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$auditResultType = this.getAuditResultType();
        final Object other$auditResultType = other.getAuditResultType();
        if (this$auditResultType == null ? other$auditResultType != null : !this$auditResultType.equals(other$auditResultType)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$operateUserName = this.getOperateUserName();
        final Object other$operateUserName = other.getOperateUserName();
        if (this$operateUserName == null ? other$operateUserName != null : !this$operateUserName.equals(other$operateUserName)) return false;
        final Object this$operateUserMobile = this.getOperateUserMobile();
        final Object other$operateUserMobile = other.getOperateUserMobile();
        if (this$operateUserMobile == null ? other$operateUserMobile != null : !this$operateUserMobile.equals(other$operateUserMobile)) return false;
        final Object this$nodeType = this.getNodeType();
        final Object other$nodeType = other.getNodeType();
        if (this$nodeType == null ? other$nodeType != null : !this$nodeType.equals(other$nodeType)) return false;
        final Object this$operateCompanyName = this.getOperateCompanyName();
        final Object other$operateCompanyName = other.getOperateCompanyName();
        if (this$operateCompanyName == null ? other$operateCompanyName != null : !this$operateCompanyName.equals(other$operateCompanyName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProcessLog;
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
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $nodeStatus = this.getNodeStatus();
        result = result * PRIME + ($nodeStatus == null ? 43 : $nodeStatus.hashCode());
        final Object $isChecker = this.getIsChecker();
        result = result * PRIME + ($isChecker == null ? 43 : $isChecker.hashCode());
        final Object $operateUser = this.getOperateUser();
        result = result * PRIME + ($operateUser == null ? 43 : $operateUser.hashCode());
        final Object $opreateCompany = this.getOpreateCompany();
        result = result * PRIME + ($opreateCompany == null ? 43 : $opreateCompany.hashCode());
        final Object $operateStatus = this.getOperateStatus();
        result = result * PRIME + ($operateStatus == null ? 43 : $operateStatus.hashCode());
        final Object $rolledBack = this.getRolledBack();
        result = result * PRIME + ($rolledBack == null ? 43 : $rolledBack.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $finalScore = this.getFinalScore();
        result = result * PRIME + ($finalScore == null ? 43 : $finalScore.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $nodeName = this.getNodeName();
        result = result * PRIME + ($nodeName == null ? 43 : $nodeName.hashCode());
        final Object $formFile = this.getFormFile();
        result = result * PRIME + ($formFile == null ? 43 : $formFile.hashCode());
        final Object $signUrl = this.getSignUrl();
        result = result * PRIME + ($signUrl == null ? 43 : $signUrl.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $auditResultType = this.getAuditResultType();
        result = result * PRIME + ($auditResultType == null ? 43 : $auditResultType.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $operateUserName = this.getOperateUserName();
        result = result * PRIME + ($operateUserName == null ? 43 : $operateUserName.hashCode());
        final Object $operateUserMobile = this.getOperateUserMobile();
        result = result * PRIME + ($operateUserMobile == null ? 43 : $operateUserMobile.hashCode());
        final Object $nodeType = this.getNodeType();
        result = result * PRIME + ($nodeType == null ? 43 : $nodeType.hashCode());
        final Object $operateCompanyName = this.getOperateCompanyName();
        result = result * PRIME + ($operateCompanyName == null ? 43 : $operateCompanyName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProcessLog(id=" + this.getId() + ", shId=" + this.getShId() + ", processId=" + this.getProcessId() + ", nodeId=" + this.getNodeId() + ", nodeName=" + this.getNodeName() + ", formId=" + this.getFormId() + ", formFile=" + this.getFormFile() + ", nodeStatus=" + this.getNodeStatus() + ", isChecker=" + this.getIsChecker() + ", operateUser=" + this.getOperateUser() + ", opreateCompany=" + this.getOpreateCompany() + ", operateStatus=" + this.getOperateStatus() + ", rolledBack=" + this.getRolledBack() + ", signUrl=" + this.getSignUrl() + ", remark=" + this.getRemark() + ", score=" + this.getScore() + ", finalScore=" + this.getFinalScore() + ", auditResultType=" + this.getAuditResultType() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", operateUserName=" + this.getOperateUserName() + ", operateUserMobile=" + this.getOperateUserMobile() + ", nodeType=" + this.getNodeType() + ", operateCompanyName=" + this.getOperateCompanyName() + ")";
    }
}
