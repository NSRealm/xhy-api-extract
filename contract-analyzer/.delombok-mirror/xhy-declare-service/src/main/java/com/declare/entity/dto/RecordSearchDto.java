package com.declare.entity.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.dto.BaseSearchBo;
import com.shy.common.enums.DeclareRecordStageStatusEnum;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @Description 申报列表搜索
 */
public class RecordSearchDto extends BaseSearchBo {
    private Long declarationId;
    private Long sortNode;
    private Long searchNodeId;
    /**
     * 终评节点id，筛选此节点的评审结果
     */
    private Long finalNodeId;
    /**
     * 申报结果筛选 0未通过 1已通过
     */
    private Long recordStatus;
    private Long userId;
    /**
     * 评审结果类型id
     */
    private Long resultTypeId;
    private List<Long> resultTypeIds;
    /**
     * 申报类型id
     */
    private Long projectTypeId;
    /**
     * 需要过滤的状态列表 DeclareRecordStageStatusEnum
     */
    private List<Integer> statusExcludeList;
    /**
     * 流程id集合
     */
    private List<Long> processIds;
    /**
     * 申报记录d集合
     */
    private List<Long> recordIds;
    private List<Long> attachmentFieldIds;
    /**
     * 导出类型：0-默认 1-按专家列导出
     */
    private int exportType = 0;
    /**
     * 附件分组方式 1按项目 2按字段
     */
    private int attachmentGroupType = 1;
    /**
     * 审批历史记录id
     */
    private Long historyId;
    /**
     * 申报记录时间范围查询-开始时间
     */
    private Date startTime;
    /**
     * 申报记录时间范围查询-结束时间
     */
    private Date endTime;
    private String finishCompany;
    private String finishUsers;
    /**
     * 专家工作组id（申报记录列表更多搜索）
     */
    private Long expertGroupId;

    /**
     * 可排序字段：与申报记录 / 终评管理页面前端可点的列一致。
     * 评委打分的节点列不在此列 —— 前端走 sortNode 单独传节点 id，不占用 sortField。
     */
    @Override
    @JsonIgnore
    public List<String> getSortableFields() {
        return Arrays.asList("declareTime", "projectType", "recordNo", "finishCompany", "declareResult");
    }

    public RecordSearchDto() {
    }

    public Long getDeclarationId() {
        return this.declarationId;
    }

    public Long getSortNode() {
        return this.sortNode;
    }

    public Long getSearchNodeId() {
        return this.searchNodeId;
    }

    /**
     * 终评节点id，筛选此节点的评审结果
     */
    public Long getFinalNodeId() {
        return this.finalNodeId;
    }

    /**
     * 申报结果筛选 0未通过 1已通过
     */
    public Long getRecordStatus() {
        return this.recordStatus;
    }

    public Long getUserId() {
        return this.userId;
    }

    /**
     * 评审结果类型id
     */
    public Long getResultTypeId() {
        return this.resultTypeId;
    }

    public List<Long> getResultTypeIds() {
        return this.resultTypeIds;
    }

    /**
     * 申报类型id
     */
    public Long getProjectTypeId() {
        return this.projectTypeId;
    }

    /**
     * 需要过滤的状态列表 DeclareRecordStageStatusEnum
     */
    public List<Integer> getStatusExcludeList() {
        return this.statusExcludeList;
    }

    /**
     * 流程id集合
     */
    public List<Long> getProcessIds() {
        return this.processIds;
    }

    /**
     * 申报记录d集合
     */
    public List<Long> getRecordIds() {
        return this.recordIds;
    }

    public List<Long> getAttachmentFieldIds() {
        return this.attachmentFieldIds;
    }

    /**
     * 导出类型：0-默认 1-按专家列导出
     */
    public int getExportType() {
        return this.exportType;
    }

    /**
     * 附件分组方式 1按项目 2按字段
     */
    public int getAttachmentGroupType() {
        return this.attachmentGroupType;
    }

    /**
     * 审批历史记录id
     */
    public Long getHistoryId() {
        return this.historyId;
    }

    /**
     * 申报记录时间范围查询-开始时间
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 申报记录时间范围查询-结束时间
     */
    public Date getEndTime() {
        return this.endTime;
    }

    public String getFinishCompany() {
        return this.finishCompany;
    }

    public String getFinishUsers() {
        return this.finishUsers;
    }

    /**
     * 专家工作组id（申报记录列表更多搜索）
     */
    public Long getExpertGroupId() {
        return this.expertGroupId;
    }

    public void setDeclarationId(final Long declarationId) {
        this.declarationId = declarationId;
    }

    public void setSortNode(final Long sortNode) {
        this.sortNode = sortNode;
    }

    public void setSearchNodeId(final Long searchNodeId) {
        this.searchNodeId = searchNodeId;
    }

    /**
     * 终评节点id，筛选此节点的评审结果
     */
    public void setFinalNodeId(final Long finalNodeId) {
        this.finalNodeId = finalNodeId;
    }

    /**
     * 申报结果筛选 0未通过 1已通过
     */
    public void setRecordStatus(final Long recordStatus) {
        this.recordStatus = recordStatus;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 评审结果类型id
     */
    public void setResultTypeId(final Long resultTypeId) {
        this.resultTypeId = resultTypeId;
    }

    public void setResultTypeIds(final List<Long> resultTypeIds) {
        this.resultTypeIds = resultTypeIds;
    }

    /**
     * 申报类型id
     */
    public void setProjectTypeId(final Long projectTypeId) {
        this.projectTypeId = projectTypeId;
    }

    /**
     * 需要过滤的状态列表 DeclareRecordStageStatusEnum
     */
    public void setStatusExcludeList(final List<Integer> statusExcludeList) {
        this.statusExcludeList = statusExcludeList;
    }

    /**
     * 流程id集合
     */
    public void setProcessIds(final List<Long> processIds) {
        this.processIds = processIds;
    }

    /**
     * 申报记录d集合
     */
    public void setRecordIds(final List<Long> recordIds) {
        this.recordIds = recordIds;
    }

    public void setAttachmentFieldIds(final List<Long> attachmentFieldIds) {
        this.attachmentFieldIds = attachmentFieldIds;
    }

    /**
     * 导出类型：0-默认 1-按专家列导出
     */
    public void setExportType(final int exportType) {
        this.exportType = exportType;
    }

    /**
     * 附件分组方式 1按项目 2按字段
     */
    public void setAttachmentGroupType(final int attachmentGroupType) {
        this.attachmentGroupType = attachmentGroupType;
    }

    /**
     * 审批历史记录id
     */
    public void setHistoryId(final Long historyId) {
        this.historyId = historyId;
    }

    /**
     * 申报记录时间范围查询-开始时间
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 申报记录时间范围查询-结束时间
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setFinishCompany(final String finishCompany) {
        this.finishCompany = finishCompany;
    }

    public void setFinishUsers(final String finishUsers) {
        this.finishUsers = finishUsers;
    }

    /**
     * 专家工作组id（申报记录列表更多搜索）
     */
    public void setExpertGroupId(final Long expertGroupId) {
        this.expertGroupId = expertGroupId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof RecordSearchDto)) return false;
        final RecordSearchDto other = (RecordSearchDto) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getExportType() != other.getExportType()) return false;
        if (this.getAttachmentGroupType() != other.getAttachmentGroupType()) return false;
        final Object this$declarationId = this.getDeclarationId();
        final Object other$declarationId = other.getDeclarationId();
        if (this$declarationId == null ? other$declarationId != null : !this$declarationId.equals(other$declarationId)) return false;
        final Object this$sortNode = this.getSortNode();
        final Object other$sortNode = other.getSortNode();
        if (this$sortNode == null ? other$sortNode != null : !this$sortNode.equals(other$sortNode)) return false;
        final Object this$searchNodeId = this.getSearchNodeId();
        final Object other$searchNodeId = other.getSearchNodeId();
        if (this$searchNodeId == null ? other$searchNodeId != null : !this$searchNodeId.equals(other$searchNodeId)) return false;
        final Object this$finalNodeId = this.getFinalNodeId();
        final Object other$finalNodeId = other.getFinalNodeId();
        if (this$finalNodeId == null ? other$finalNodeId != null : !this$finalNodeId.equals(other$finalNodeId)) return false;
        final Object this$recordStatus = this.getRecordStatus();
        final Object other$recordStatus = other.getRecordStatus();
        if (this$recordStatus == null ? other$recordStatus != null : !this$recordStatus.equals(other$recordStatus)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$resultTypeId = this.getResultTypeId();
        final Object other$resultTypeId = other.getResultTypeId();
        if (this$resultTypeId == null ? other$resultTypeId != null : !this$resultTypeId.equals(other$resultTypeId)) return false;
        final Object this$projectTypeId = this.getProjectTypeId();
        final Object other$projectTypeId = other.getProjectTypeId();
        if (this$projectTypeId == null ? other$projectTypeId != null : !this$projectTypeId.equals(other$projectTypeId)) return false;
        final Object this$historyId = this.getHistoryId();
        final Object other$historyId = other.getHistoryId();
        if (this$historyId == null ? other$historyId != null : !this$historyId.equals(other$historyId)) return false;
        final Object this$expertGroupId = this.getExpertGroupId();
        final Object other$expertGroupId = other.getExpertGroupId();
        if (this$expertGroupId == null ? other$expertGroupId != null : !this$expertGroupId.equals(other$expertGroupId)) return false;
        final Object this$resultTypeIds = this.getResultTypeIds();
        final Object other$resultTypeIds = other.getResultTypeIds();
        if (this$resultTypeIds == null ? other$resultTypeIds != null : !this$resultTypeIds.equals(other$resultTypeIds)) return false;
        final Object this$statusExcludeList = this.getStatusExcludeList();
        final Object other$statusExcludeList = other.getStatusExcludeList();
        if (this$statusExcludeList == null ? other$statusExcludeList != null : !this$statusExcludeList.equals(other$statusExcludeList)) return false;
        final Object this$processIds = this.getProcessIds();
        final Object other$processIds = other.getProcessIds();
        if (this$processIds == null ? other$processIds != null : !this$processIds.equals(other$processIds)) return false;
        final Object this$recordIds = this.getRecordIds();
        final Object other$recordIds = other.getRecordIds();
        if (this$recordIds == null ? other$recordIds != null : !this$recordIds.equals(other$recordIds)) return false;
        final Object this$attachmentFieldIds = this.getAttachmentFieldIds();
        final Object other$attachmentFieldIds = other.getAttachmentFieldIds();
        if (this$attachmentFieldIds == null ? other$attachmentFieldIds != null : !this$attachmentFieldIds.equals(other$attachmentFieldIds)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$finishCompany = this.getFinishCompany();
        final Object other$finishCompany = other.getFinishCompany();
        if (this$finishCompany == null ? other$finishCompany != null : !this$finishCompany.equals(other$finishCompany)) return false;
        final Object this$finishUsers = this.getFinishUsers();
        final Object other$finishUsers = other.getFinishUsers();
        if (this$finishUsers == null ? other$finishUsers != null : !this$finishUsers.equals(other$finishUsers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof RecordSearchDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getExportType();
        result = result * PRIME + this.getAttachmentGroupType();
        final Object $declarationId = this.getDeclarationId();
        result = result * PRIME + ($declarationId == null ? 43 : $declarationId.hashCode());
        final Object $sortNode = this.getSortNode();
        result = result * PRIME + ($sortNode == null ? 43 : $sortNode.hashCode());
        final Object $searchNodeId = this.getSearchNodeId();
        result = result * PRIME + ($searchNodeId == null ? 43 : $searchNodeId.hashCode());
        final Object $finalNodeId = this.getFinalNodeId();
        result = result * PRIME + ($finalNodeId == null ? 43 : $finalNodeId.hashCode());
        final Object $recordStatus = this.getRecordStatus();
        result = result * PRIME + ($recordStatus == null ? 43 : $recordStatus.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $resultTypeId = this.getResultTypeId();
        result = result * PRIME + ($resultTypeId == null ? 43 : $resultTypeId.hashCode());
        final Object $projectTypeId = this.getProjectTypeId();
        result = result * PRIME + ($projectTypeId == null ? 43 : $projectTypeId.hashCode());
        final Object $historyId = this.getHistoryId();
        result = result * PRIME + ($historyId == null ? 43 : $historyId.hashCode());
        final Object $expertGroupId = this.getExpertGroupId();
        result = result * PRIME + ($expertGroupId == null ? 43 : $expertGroupId.hashCode());
        final Object $resultTypeIds = this.getResultTypeIds();
        result = result * PRIME + ($resultTypeIds == null ? 43 : $resultTypeIds.hashCode());
        final Object $statusExcludeList = this.getStatusExcludeList();
        result = result * PRIME + ($statusExcludeList == null ? 43 : $statusExcludeList.hashCode());
        final Object $processIds = this.getProcessIds();
        result = result * PRIME + ($processIds == null ? 43 : $processIds.hashCode());
        final Object $recordIds = this.getRecordIds();
        result = result * PRIME + ($recordIds == null ? 43 : $recordIds.hashCode());
        final Object $attachmentFieldIds = this.getAttachmentFieldIds();
        result = result * PRIME + ($attachmentFieldIds == null ? 43 : $attachmentFieldIds.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $finishCompany = this.getFinishCompany();
        result = result * PRIME + ($finishCompany == null ? 43 : $finishCompany.hashCode());
        final Object $finishUsers = this.getFinishUsers();
        result = result * PRIME + ($finishUsers == null ? 43 : $finishUsers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "RecordSearchDto(declarationId=" + this.getDeclarationId() + ", sortNode=" + this.getSortNode() + ", searchNodeId=" + this.getSearchNodeId() + ", finalNodeId=" + this.getFinalNodeId() + ", recordStatus=" + this.getRecordStatus() + ", userId=" + this.getUserId() + ", resultTypeId=" + this.getResultTypeId() + ", resultTypeIds=" + this.getResultTypeIds() + ", projectTypeId=" + this.getProjectTypeId() + ", statusExcludeList=" + this.getStatusExcludeList() + ", processIds=" + this.getProcessIds() + ", recordIds=" + this.getRecordIds() + ", attachmentFieldIds=" + this.getAttachmentFieldIds() + ", exportType=" + this.getExportType() + ", attachmentGroupType=" + this.getAttachmentGroupType() + ", historyId=" + this.getHistoryId() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", finishCompany=" + this.getFinishCompany() + ", finishUsers=" + this.getFinishUsers() + ", expertGroupId=" + this.getExpertGroupId() + ")";
    }
}
