package com.declare.entity.dto;

import java.io.Serializable;

/**
 * 专家评分列表导出参数，与列表筛选项保持一致
 */
public class ExpertScoreExportDto implements Serializable {
    private Integer shId;
    private Long declareId;
    /**
     * 当前专家节点，导出与列表同一节点数据
     */
    private Long nodeId;
    /**
     * 工作组筛选，不传表示全部
     */
    private Long groupId;
    /**
     * 项目申报类型筛选
     */
    private Long projectTypeId;
    /**
     * 关键字筛选（项目名称、编号等）
     */
    private String keyword;
    /**
     * 会审节点评审结果筛选
     */
    private Long resultTypeId;

    public Integer getShId() {
        return this.shId;
    }

    public Long getDeclareId() {
        return this.declareId;
    }

    /**
     * 当前专家节点，导出与列表同一节点数据
     */
    public Long getNodeId() {
        return this.nodeId;
    }

    /**
     * 工作组筛选，不传表示全部
     */
    public Long getGroupId() {
        return this.groupId;
    }

    /**
     * 项目申报类型筛选
     */
    public Long getProjectTypeId() {
        return this.projectTypeId;
    }

    /**
     * 关键字筛选（项目名称、编号等）
     */
    public String getKeyword() {
        return this.keyword;
    }

    /**
     * 会审节点评审结果筛选
     */
    public Long getResultTypeId() {
        return this.resultTypeId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    /**
     * 当前专家节点，导出与列表同一节点数据
     */
    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    /**
     * 工作组筛选，不传表示全部
     */
    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    /**
     * 项目申报类型筛选
     */
    public void setProjectTypeId(final Long projectTypeId) {
        this.projectTypeId = projectTypeId;
    }

    /**
     * 关键字筛选（项目名称、编号等）
     */
    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    /**
     * 会审节点评审结果筛选
     */
    public void setResultTypeId(final Long resultTypeId) {
        this.resultTypeId = resultTypeId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertScoreExportDto)) return false;
        final ExpertScoreExportDto other = (ExpertScoreExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$declareId = this.getDeclareId();
        final Object other$declareId = other.getDeclareId();
        if (this$declareId == null ? other$declareId != null : !this$declareId.equals(other$declareId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$projectTypeId = this.getProjectTypeId();
        final Object other$projectTypeId = other.getProjectTypeId();
        if (this$projectTypeId == null ? other$projectTypeId != null : !this$projectTypeId.equals(other$projectTypeId)) return false;
        final Object this$resultTypeId = this.getResultTypeId();
        final Object other$resultTypeId = other.getResultTypeId();
        if (this$resultTypeId == null ? other$resultTypeId != null : !this$resultTypeId.equals(other$resultTypeId)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertScoreExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $declareId = this.getDeclareId();
        result = result * PRIME + ($declareId == null ? 43 : $declareId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $projectTypeId = this.getProjectTypeId();
        result = result * PRIME + ($projectTypeId == null ? 43 : $projectTypeId.hashCode());
        final Object $resultTypeId = this.getResultTypeId();
        result = result * PRIME + ($resultTypeId == null ? 43 : $resultTypeId.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertScoreExportDto(shId=" + this.getShId() + ", declareId=" + this.getDeclareId() + ", nodeId=" + this.getNodeId() + ", groupId=" + this.getGroupId() + ", projectTypeId=" + this.getProjectTypeId() + ", keyword=" + this.getKeyword() + ", resultTypeId=" + this.getResultTypeId() + ")";
    }

    public ExpertScoreExportDto() {
    }

    public ExpertScoreExportDto(final Integer shId, final Long declareId, final Long nodeId, final Long groupId, final Long projectTypeId, final String keyword, final Long resultTypeId) {
        this.shId = shId;
        this.declareId = declareId;
        this.nodeId = nodeId;
        this.groupId = groupId;
        this.projectTypeId = projectTypeId;
        this.keyword = keyword;
        this.resultTypeId = resultTypeId;
    }
}
