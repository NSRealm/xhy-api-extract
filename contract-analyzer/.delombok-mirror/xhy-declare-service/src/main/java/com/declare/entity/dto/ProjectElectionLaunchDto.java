package com.declare.entity.dto;

import com.shy.common.dto.ProjectElectionOptionDto;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

public class ProjectElectionLaunchDto {
    @NotNull
    private Integer shId;
    @NotNull
    private Long declareId;
    @NotNull
    private Long nodeId;
    @NotNull
    private String scene;
    private Long expertGroupId;
    private Long voterOrgId;
    @NotBlank
    @Size(max = 200)
    private String title;
    private Date startTime;
    @NotNull
    private Date endTime;
    private Boolean handSigned;
    @NotEmpty
    private List<ProjectElectionOptionDto> options;
    private RecordSearchDto recordQuery;

    public ProjectElectionLaunchDto() {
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

    public String getScene() {
        return this.scene;
    }

    public Long getExpertGroupId() {
        return this.expertGroupId;
    }

    public Long getVoterOrgId() {
        return this.voterOrgId;
    }

    public String getTitle() {
        return this.title;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public Boolean getHandSigned() {
        return this.handSigned;
    }

    public List<ProjectElectionOptionDto> getOptions() {
        return this.options;
    }

    public RecordSearchDto getRecordQuery() {
        return this.recordQuery;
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

    public void setScene(final String scene) {
        this.scene = scene;
    }

    public void setExpertGroupId(final Long expertGroupId) {
        this.expertGroupId = expertGroupId;
    }

    public void setVoterOrgId(final Long voterOrgId) {
        this.voterOrgId = voterOrgId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setHandSigned(final Boolean handSigned) {
        this.handSigned = handSigned;
    }

    public void setOptions(final List<ProjectElectionOptionDto> options) {
        this.options = options;
    }

    public void setRecordQuery(final RecordSearchDto recordQuery) {
        this.recordQuery = recordQuery;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectElectionLaunchDto)) return false;
        final ProjectElectionLaunchDto other = (ProjectElectionLaunchDto) o;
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
        final Object this$expertGroupId = this.getExpertGroupId();
        final Object other$expertGroupId = other.getExpertGroupId();
        if (this$expertGroupId == null ? other$expertGroupId != null : !this$expertGroupId.equals(other$expertGroupId)) return false;
        final Object this$voterOrgId = this.getVoterOrgId();
        final Object other$voterOrgId = other.getVoterOrgId();
        if (this$voterOrgId == null ? other$voterOrgId != null : !this$voterOrgId.equals(other$voterOrgId)) return false;
        final Object this$handSigned = this.getHandSigned();
        final Object other$handSigned = other.getHandSigned();
        if (this$handSigned == null ? other$handSigned != null : !this$handSigned.equals(other$handSigned)) return false;
        final Object this$scene = this.getScene();
        final Object other$scene = other.getScene();
        if (this$scene == null ? other$scene != null : !this$scene.equals(other$scene)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$options = this.getOptions();
        final Object other$options = other.getOptions();
        if (this$options == null ? other$options != null : !this$options.equals(other$options)) return false;
        final Object this$recordQuery = this.getRecordQuery();
        final Object other$recordQuery = other.getRecordQuery();
        if (this$recordQuery == null ? other$recordQuery != null : !this$recordQuery.equals(other$recordQuery)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectElectionLaunchDto;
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
        final Object $expertGroupId = this.getExpertGroupId();
        result = result * PRIME + ($expertGroupId == null ? 43 : $expertGroupId.hashCode());
        final Object $voterOrgId = this.getVoterOrgId();
        result = result * PRIME + ($voterOrgId == null ? 43 : $voterOrgId.hashCode());
        final Object $handSigned = this.getHandSigned();
        result = result * PRIME + ($handSigned == null ? 43 : $handSigned.hashCode());
        final Object $scene = this.getScene();
        result = result * PRIME + ($scene == null ? 43 : $scene.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $options = this.getOptions();
        result = result * PRIME + ($options == null ? 43 : $options.hashCode());
        final Object $recordQuery = this.getRecordQuery();
        result = result * PRIME + ($recordQuery == null ? 43 : $recordQuery.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectElectionLaunchDto(shId=" + this.getShId() + ", declareId=" + this.getDeclareId() + ", nodeId=" + this.getNodeId() + ", scene=" + this.getScene() + ", expertGroupId=" + this.getExpertGroupId() + ", voterOrgId=" + this.getVoterOrgId() + ", title=" + this.getTitle() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", handSigned=" + this.getHandSigned() + ", options=" + this.getOptions() + ", recordQuery=" + this.getRecordQuery() + ")";
    }
}
