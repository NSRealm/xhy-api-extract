package com.shy.common.dto;

import java.util.List;
import java.util.Map;

public class ProjectElectionCreateResult {
    private Long electionId;
    private Long taskId;
    private List<Long> optionIds;
    private Integer candidateCount;
    private Integer voterCount;
    private Map<Long, Long> subjectIdByBizId;

    public ProjectElectionCreateResult() {
    }

    public Long getElectionId() {
        return this.electionId;
    }

    public Long getTaskId() {
        return this.taskId;
    }

    public List<Long> getOptionIds() {
        return this.optionIds;
    }

    public Integer getCandidateCount() {
        return this.candidateCount;
    }

    public Integer getVoterCount() {
        return this.voterCount;
    }

    public Map<Long, Long> getSubjectIdByBizId() {
        return this.subjectIdByBizId;
    }

    public void setElectionId(final Long electionId) {
        this.electionId = electionId;
    }

    public void setTaskId(final Long taskId) {
        this.taskId = taskId;
    }

    public void setOptionIds(final List<Long> optionIds) {
        this.optionIds = optionIds;
    }

    public void setCandidateCount(final Integer candidateCount) {
        this.candidateCount = candidateCount;
    }

    public void setVoterCount(final Integer voterCount) {
        this.voterCount = voterCount;
    }

    public void setSubjectIdByBizId(final Map<Long, Long> subjectIdByBizId) {
        this.subjectIdByBizId = subjectIdByBizId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectElectionCreateResult)) return false;
        final ProjectElectionCreateResult other = (ProjectElectionCreateResult) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$electionId = this.getElectionId();
        final Object other$electionId = other.getElectionId();
        if (this$electionId == null ? other$electionId != null : !this$electionId.equals(other$electionId)) return false;
        final Object this$taskId = this.getTaskId();
        final Object other$taskId = other.getTaskId();
        if (this$taskId == null ? other$taskId != null : !this$taskId.equals(other$taskId)) return false;
        final Object this$candidateCount = this.getCandidateCount();
        final Object other$candidateCount = other.getCandidateCount();
        if (this$candidateCount == null ? other$candidateCount != null : !this$candidateCount.equals(other$candidateCount)) return false;
        final Object this$voterCount = this.getVoterCount();
        final Object other$voterCount = other.getVoterCount();
        if (this$voterCount == null ? other$voterCount != null : !this$voterCount.equals(other$voterCount)) return false;
        final Object this$optionIds = this.getOptionIds();
        final Object other$optionIds = other.getOptionIds();
        if (this$optionIds == null ? other$optionIds != null : !this$optionIds.equals(other$optionIds)) return false;
        final Object this$subjectIdByBizId = this.getSubjectIdByBizId();
        final Object other$subjectIdByBizId = other.getSubjectIdByBizId();
        if (this$subjectIdByBizId == null ? other$subjectIdByBizId != null : !this$subjectIdByBizId.equals(other$subjectIdByBizId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectElectionCreateResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $electionId = this.getElectionId();
        result = result * PRIME + ($electionId == null ? 43 : $electionId.hashCode());
        final Object $taskId = this.getTaskId();
        result = result * PRIME + ($taskId == null ? 43 : $taskId.hashCode());
        final Object $candidateCount = this.getCandidateCount();
        result = result * PRIME + ($candidateCount == null ? 43 : $candidateCount.hashCode());
        final Object $voterCount = this.getVoterCount();
        result = result * PRIME + ($voterCount == null ? 43 : $voterCount.hashCode());
        final Object $optionIds = this.getOptionIds();
        result = result * PRIME + ($optionIds == null ? 43 : $optionIds.hashCode());
        final Object $subjectIdByBizId = this.getSubjectIdByBizId();
        result = result * PRIME + ($subjectIdByBizId == null ? 43 : $subjectIdByBizId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectElectionCreateResult(electionId=" + this.getElectionId() + ", taskId=" + this.getTaskId() + ", optionIds=" + this.getOptionIds() + ", candidateCount=" + this.getCandidateCount() + ", voterCount=" + this.getVoterCount() + ", subjectIdByBizId=" + this.getSubjectIdByBizId() + ")";
    }
}
