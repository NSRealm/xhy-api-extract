package com.shy.common.dto;

import java.util.Date;
import java.util.List;
import java.util.Map;

public class ProjectElectionResultDto {
    private Long electionId;
    private String title;
    private Date startTime;
    private Date endTime;
    private Boolean handSigned;
    private List<ProjectElectionOptionDto> options;
    private Integer submittedCount;
    private Integer totalVoterCount;
    private Map<Long, Map<Long, Integer>> optionCountBySubjectId;
    private Map<Long, Integer> totalVoteCountBySubjectId;
    /**
     * userId -> (subjectId -> optionId).
     */
    private Map<Long, Map<Long, Long>> optionIdByUserAndSubjectId;

    public ProjectElectionResultDto() {
    }

    public Long getElectionId() {
        return this.electionId;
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

    public Integer getSubmittedCount() {
        return this.submittedCount;
    }

    public Integer getTotalVoterCount() {
        return this.totalVoterCount;
    }

    public Map<Long, Map<Long, Integer>> getOptionCountBySubjectId() {
        return this.optionCountBySubjectId;
    }

    public Map<Long, Integer> getTotalVoteCountBySubjectId() {
        return this.totalVoteCountBySubjectId;
    }

    /**
     * userId -> (subjectId -> optionId).
     */
    public Map<Long, Map<Long, Long>> getOptionIdByUserAndSubjectId() {
        return this.optionIdByUserAndSubjectId;
    }

    public void setElectionId(final Long electionId) {
        this.electionId = electionId;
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

    public void setSubmittedCount(final Integer submittedCount) {
        this.submittedCount = submittedCount;
    }

    public void setTotalVoterCount(final Integer totalVoterCount) {
        this.totalVoterCount = totalVoterCount;
    }

    public void setOptionCountBySubjectId(final Map<Long, Map<Long, Integer>> optionCountBySubjectId) {
        this.optionCountBySubjectId = optionCountBySubjectId;
    }

    public void setTotalVoteCountBySubjectId(final Map<Long, Integer> totalVoteCountBySubjectId) {
        this.totalVoteCountBySubjectId = totalVoteCountBySubjectId;
    }

    /**
     * userId -> (subjectId -> optionId).
     */
    public void setOptionIdByUserAndSubjectId(final Map<Long, Map<Long, Long>> optionIdByUserAndSubjectId) {
        this.optionIdByUserAndSubjectId = optionIdByUserAndSubjectId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectElectionResultDto)) return false;
        final ProjectElectionResultDto other = (ProjectElectionResultDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$electionId = this.getElectionId();
        final Object other$electionId = other.getElectionId();
        if (this$electionId == null ? other$electionId != null : !this$electionId.equals(other$electionId)) return false;
        final Object this$handSigned = this.getHandSigned();
        final Object other$handSigned = other.getHandSigned();
        if (this$handSigned == null ? other$handSigned != null : !this$handSigned.equals(other$handSigned)) return false;
        final Object this$submittedCount = this.getSubmittedCount();
        final Object other$submittedCount = other.getSubmittedCount();
        if (this$submittedCount == null ? other$submittedCount != null : !this$submittedCount.equals(other$submittedCount)) return false;
        final Object this$totalVoterCount = this.getTotalVoterCount();
        final Object other$totalVoterCount = other.getTotalVoterCount();
        if (this$totalVoterCount == null ? other$totalVoterCount != null : !this$totalVoterCount.equals(other$totalVoterCount)) return false;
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
        final Object this$optionCountBySubjectId = this.getOptionCountBySubjectId();
        final Object other$optionCountBySubjectId = other.getOptionCountBySubjectId();
        if (this$optionCountBySubjectId == null ? other$optionCountBySubjectId != null : !this$optionCountBySubjectId.equals(other$optionCountBySubjectId)) return false;
        final Object this$totalVoteCountBySubjectId = this.getTotalVoteCountBySubjectId();
        final Object other$totalVoteCountBySubjectId = other.getTotalVoteCountBySubjectId();
        if (this$totalVoteCountBySubjectId == null ? other$totalVoteCountBySubjectId != null : !this$totalVoteCountBySubjectId.equals(other$totalVoteCountBySubjectId)) return false;
        final Object this$optionIdByUserAndSubjectId = this.getOptionIdByUserAndSubjectId();
        final Object other$optionIdByUserAndSubjectId = other.getOptionIdByUserAndSubjectId();
        if (this$optionIdByUserAndSubjectId == null ? other$optionIdByUserAndSubjectId != null : !this$optionIdByUserAndSubjectId.equals(other$optionIdByUserAndSubjectId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectElectionResultDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $electionId = this.getElectionId();
        result = result * PRIME + ($electionId == null ? 43 : $electionId.hashCode());
        final Object $handSigned = this.getHandSigned();
        result = result * PRIME + ($handSigned == null ? 43 : $handSigned.hashCode());
        final Object $submittedCount = this.getSubmittedCount();
        result = result * PRIME + ($submittedCount == null ? 43 : $submittedCount.hashCode());
        final Object $totalVoterCount = this.getTotalVoterCount();
        result = result * PRIME + ($totalVoterCount == null ? 43 : $totalVoterCount.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $options = this.getOptions();
        result = result * PRIME + ($options == null ? 43 : $options.hashCode());
        final Object $optionCountBySubjectId = this.getOptionCountBySubjectId();
        result = result * PRIME + ($optionCountBySubjectId == null ? 43 : $optionCountBySubjectId.hashCode());
        final Object $totalVoteCountBySubjectId = this.getTotalVoteCountBySubjectId();
        result = result * PRIME + ($totalVoteCountBySubjectId == null ? 43 : $totalVoteCountBySubjectId.hashCode());
        final Object $optionIdByUserAndSubjectId = this.getOptionIdByUserAndSubjectId();
        result = result * PRIME + ($optionIdByUserAndSubjectId == null ? 43 : $optionIdByUserAndSubjectId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectElectionResultDto(electionId=" + this.getElectionId() + ", title=" + this.getTitle() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", handSigned=" + this.getHandSigned() + ", options=" + this.getOptions() + ", submittedCount=" + this.getSubmittedCount() + ", totalVoterCount=" + this.getTotalVoterCount() + ", optionCountBySubjectId=" + this.getOptionCountBySubjectId() + ", totalVoteCountBySubjectId=" + this.getTotalVoteCountBySubjectId() + ", optionIdByUserAndSubjectId=" + this.getOptionIdByUserAndSubjectId() + ")";
    }
}
