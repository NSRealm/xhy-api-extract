package com.shy.common.process;

import com.shy.common.bo.FormPageBo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 流程提交信息 携带节点的表单数据
 * @author ：ZhaoYuhao
 * @date   ：2025/11/12 10:12
 */
public class ProcessLogBo implements Serializable {
    @Schema(description = "流程记录id")
    private Long id;
    @Schema(description = "协会id")
    private Integer shId;
    @Schema(description = "流程实例ID")
    private Long processId;
    @Schema(description = "流程节点ID")
    private Long nodeId;
    @Schema(description = "流程节点名称")
    private String nodeName;
    private String nodeType;
    private String operateUserName;
    private String operateCompanyName;
    @Schema(description = "流程表单ID")
    private Long formId;
    @Schema(description = "本次审核上传的表单文件COS地址")
    private String formFile;
    @Schema(description = "流程节点状态")
    private Integer nodeStatus;
    @Schema(description = "是否为专家评审校对")
    private Boolean isChecker;
    @Schema(description = "操作人")
    private Long operateUser;
    @Schema(description = "审核单位")
    private Long opreateCompany;
    @Schema(description = "操作状态 1 通过  -1  驳回 -2 拒绝")
    private Integer operateStatus;
    @Schema(description = "手写签名")
    private String signUrl;
    @Schema(description = "审核人备注")
    private String remark;
    @Schema(description = "评审分数")
    private Double score;
    @Schema(description = "评审结果")
    private String auditResultType;
    @Schema(description = "提交时间")
    private Date createTime;
    @Schema(description = "更新时间")
    private Date updateTime;
    @Schema(description = "表单数据")
    private List<FormPageBo> formPages;

    public ProcessLogBo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    public String getNodeName() {
        return this.nodeName;
    }

    public String getNodeType() {
        return this.nodeType;
    }

    public String getOperateUserName() {
        return this.operateUserName;
    }

    public String getOperateCompanyName() {
        return this.operateCompanyName;
    }

    public Long getFormId() {
        return this.formId;
    }

    public String getFormFile() {
        return this.formFile;
    }

    public Integer getNodeStatus() {
        return this.nodeStatus;
    }

    public Boolean getIsChecker() {
        return this.isChecker;
    }

    public Long getOperateUser() {
        return this.operateUser;
    }

    public Long getOpreateCompany() {
        return this.opreateCompany;
    }

    public Integer getOperateStatus() {
        return this.operateStatus;
    }

    public String getSignUrl() {
        return this.signUrl;
    }

    public String getRemark() {
        return this.remark;
    }

    public Double getScore() {
        return this.score;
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

    public List<FormPageBo> getFormPages() {
        return this.formPages;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setNodeName(final String nodeName) {
        this.nodeName = nodeName;
    }

    public void setNodeType(final String nodeType) {
        this.nodeType = nodeType;
    }

    public void setOperateUserName(final String operateUserName) {
        this.operateUserName = operateUserName;
    }

    public void setOperateCompanyName(final String operateCompanyName) {
        this.operateCompanyName = operateCompanyName;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setFormFile(final String formFile) {
        this.formFile = formFile;
    }

    public void setNodeStatus(final Integer nodeStatus) {
        this.nodeStatus = nodeStatus;
    }

    public void setIsChecker(final Boolean isChecker) {
        this.isChecker = isChecker;
    }

    public void setOperateUser(final Long operateUser) {
        this.operateUser = operateUser;
    }

    public void setOpreateCompany(final Long opreateCompany) {
        this.opreateCompany = opreateCompany;
    }

    public void setOperateStatus(final Integer operateStatus) {
        this.operateStatus = operateStatus;
    }

    public void setSignUrl(final String signUrl) {
        this.signUrl = signUrl;
    }

    public void setRemark(final String remark) {
        this.remark = remark;
    }

    public void setScore(final Double score) {
        this.score = score;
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

    public void setFormPages(final List<FormPageBo> formPages) {
        this.formPages = formPages;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessLogBo)) return false;
        final ProcessLogBo other = (ProcessLogBo) o;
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
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$nodeName = this.getNodeName();
        final Object other$nodeName = other.getNodeName();
        if (this$nodeName == null ? other$nodeName != null : !this$nodeName.equals(other$nodeName)) return false;
        final Object this$nodeType = this.getNodeType();
        final Object other$nodeType = other.getNodeType();
        if (this$nodeType == null ? other$nodeType != null : !this$nodeType.equals(other$nodeType)) return false;
        final Object this$operateUserName = this.getOperateUserName();
        final Object other$operateUserName = other.getOperateUserName();
        if (this$operateUserName == null ? other$operateUserName != null : !this$operateUserName.equals(other$operateUserName)) return false;
        final Object this$operateCompanyName = this.getOperateCompanyName();
        final Object other$operateCompanyName = other.getOperateCompanyName();
        if (this$operateCompanyName == null ? other$operateCompanyName != null : !this$operateCompanyName.equals(other$operateCompanyName)) return false;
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
        final Object this$formPages = this.getFormPages();
        final Object other$formPages = other.getFormPages();
        if (this$formPages == null ? other$formPages != null : !this$formPages.equals(other$formPages)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessLogBo;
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
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $nodeName = this.getNodeName();
        result = result * PRIME + ($nodeName == null ? 43 : $nodeName.hashCode());
        final Object $nodeType = this.getNodeType();
        result = result * PRIME + ($nodeType == null ? 43 : $nodeType.hashCode());
        final Object $operateUserName = this.getOperateUserName();
        result = result * PRIME + ($operateUserName == null ? 43 : $operateUserName.hashCode());
        final Object $operateCompanyName = this.getOperateCompanyName();
        result = result * PRIME + ($operateCompanyName == null ? 43 : $operateCompanyName.hashCode());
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
        final Object $formPages = this.getFormPages();
        result = result * PRIME + ($formPages == null ? 43 : $formPages.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessLogBo(id=" + this.getId() + ", shId=" + this.getShId() + ", processId=" + this.getProcessId() + ", nodeId=" + this.getNodeId() + ", nodeName=" + this.getNodeName() + ", nodeType=" + this.getNodeType() + ", operateUserName=" + this.getOperateUserName() + ", operateCompanyName=" + this.getOperateCompanyName() + ", formId=" + this.getFormId() + ", formFile=" + this.getFormFile() + ", nodeStatus=" + this.getNodeStatus() + ", isChecker=" + this.getIsChecker() + ", operateUser=" + this.getOperateUser() + ", opreateCompany=" + this.getOpreateCompany() + ", operateStatus=" + this.getOperateStatus() + ", signUrl=" + this.getSignUrl() + ", remark=" + this.getRemark() + ", score=" + this.getScore() + ", auditResultType=" + this.getAuditResultType() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", formPages=" + this.getFormPages() + ")";
    }
}
