package com.declare.entity.dto;

import javax.validation.constraints.NotNull;

public class ProjectElectionPageRequest {
    @NotNull
    private Integer shId;
    @NotNull
    private Long declareId;
    @NotNull
    private Long nodeId;
    private Long electionId;
    private Long expertGroupId;
    private Integer page = 1;
    private Integer size = 10;
    private String keyword;
    private Long projectTypeId;
    private Long resultTypeId;
    private java.util.List<Long> resultTypeIds;
    private Boolean excludeClosed;

    public ProjectElectionPageRequest() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getDeclareId() {
        return this.declareId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    public Long getElectionId() {
        return this.electionId;
    }

    public Long getExpertGroupId() {
        return this.expertGroupId;
    }

    public Integer getPage() {
        return this.page;
    }

    public Integer getSize() {
        return this.size;
    }

    public String getKeyword() {
        return this.keyword;
    }

    public Long getProjectTypeId() {
        return this.projectTypeId;
    }

    public Long getResultTypeId() {
        return this.resultTypeId;
    }

    public java.util.List<Long> getResultTypeIds() {
        return this.resultTypeIds;
    }

    public Boolean getExcludeClosed() {
        return this.excludeClosed;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setElectionId(final Long electionId) {
        this.electionId = electionId;
    }

    public void setExpertGroupId(final Long expertGroupId) {
        this.expertGroupId = expertGroupId;
    }

    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setSize(final Integer size) {
        this.size = size;
    }

    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    public void setProjectTypeId(final Long projectTypeId) {
        this.projectTypeId = projectTypeId;
    }

    public void setResultTypeId(final Long resultTypeId) {
        this.resultTypeId = resultTypeId;
    }

    public void setResultTypeIds(final java.util.List<Long> resultTypeIds) {
        this.resultTypeIds = resultTypeIds;
    }

    public void setExcludeClosed(final Boolean excludeClosed) {
        this.excludeClosed = excludeClosed;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectElectionPageRequest)) return false;
        final ProjectElectionPageRequest other = (ProjectElectionPageRequest) o;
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
        final Object this$electionId = this.getElectionId();
        final Object other$electionId = other.getElectionId();
        if (this$electionId == null ? other$electionId != null : !this$electionId.equals(other$electionId)) return false;
        final Object this$expertGroupId = this.getExpertGroupId();
        final Object other$expertGroupId = other.getExpertGroupId();
        if (this$expertGroupId == null ? other$expertGroupId != null : !this$expertGroupId.equals(other$expertGroupId)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$projectTypeId = this.getProjectTypeId();
        final Object other$projectTypeId = other.getProjectTypeId();
        if (this$projectTypeId == null ? other$projectTypeId != null : !this$projectTypeId.equals(other$projectTypeId)) return false;
        final Object this$resultTypeId = this.getResultTypeId();
        final Object other$resultTypeId = other.getResultTypeId();
        if (this$resultTypeId == null ? other$resultTypeId != null : !this$resultTypeId.equals(other$resultTypeId)) return false;
        final Object this$excludeClosed = this.getExcludeClosed();
        final Object other$excludeClosed = other.getExcludeClosed();
        if (this$excludeClosed == null ? other$excludeClosed != null : !this$excludeClosed.equals(other$excludeClosed)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$resultTypeIds = this.getResultTypeIds();
        final Object other$resultTypeIds = other.getResultTypeIds();
        if (this$resultTypeIds == null ? other$resultTypeIds != null : !this$resultTypeIds.equals(other$resultTypeIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectElectionPageRequest;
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
        final Object $electionId = this.getElectionId();
        result = result * PRIME + ($electionId == null ? 43 : $electionId.hashCode());
        final Object $expertGroupId = this.getExpertGroupId();
        result = result * PRIME + ($expertGroupId == null ? 43 : $expertGroupId.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $projectTypeId = this.getProjectTypeId();
        result = result * PRIME + ($projectTypeId == null ? 43 : $projectTypeId.hashCode());
        final Object $resultTypeId = this.getResultTypeId();
        result = result * PRIME + ($resultTypeId == null ? 43 : $resultTypeId.hashCode());
        final Object $excludeClosed = this.getExcludeClosed();
        result = result * PRIME + ($excludeClosed == null ? 43 : $excludeClosed.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $resultTypeIds = this.getResultTypeIds();
        result = result * PRIME + ($resultTypeIds == null ? 43 : $resultTypeIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectElectionPageRequest(shId=" + this.getShId() + ", declareId=" + this.getDeclareId() + ", nodeId=" + this.getNodeId() + ", electionId=" + this.getElectionId() + ", expertGroupId=" + this.getExpertGroupId() + ", page=" + this.getPage() + ", size=" + this.getSize() + ", keyword=" + this.getKeyword() + ", projectTypeId=" + this.getProjectTypeId() + ", resultTypeId=" + this.getResultTypeId() + ", resultTypeIds=" + this.getResultTypeIds() + ", excludeClosed=" + this.getExcludeClosed() + ")";
    }
}
