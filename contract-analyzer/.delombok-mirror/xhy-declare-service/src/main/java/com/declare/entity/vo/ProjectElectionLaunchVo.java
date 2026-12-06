package com.declare.entity.vo;

public class ProjectElectionLaunchVo {
    private Long nodeVoteId;
    private Long electionId;
    private Long taskId;
    private Integer candidateCount;
    private Integer voterCount;

    public ProjectElectionLaunchVo() {
    }

    public Long getNodeVoteId() {
        return this.nodeVoteId;
    }

    public Long getElectionId() {
        return this.electionId;
    }

    public Long getTaskId() {
        return this.taskId;
    }

    public Integer getCandidateCount() {
        return this.candidateCount;
    }

    public Integer getVoterCount() {
        return this.voterCount;
    }

    public void setNodeVoteId(final Long nodeVoteId) {
        this.nodeVoteId = nodeVoteId;
    }

    public void setElectionId(final Long electionId) {
        this.electionId = electionId;
    }

    public void setTaskId(final Long taskId) {
        this.taskId = taskId;
    }

    public void setCandidateCount(final Integer candidateCount) {
        this.candidateCount = candidateCount;
    }

    public void setVoterCount(final Integer voterCount) {
        this.voterCount = voterCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectElectionLaunchVo)) return false;
        final ProjectElectionLaunchVo other = (ProjectElectionLaunchVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$nodeVoteId = this.getNodeVoteId();
        final Object other$nodeVoteId = other.getNodeVoteId();
        if (this$nodeVoteId == null ? other$nodeVoteId != null : !this$nodeVoteId.equals(other$nodeVoteId)) return false;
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
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectElectionLaunchVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $nodeVoteId = this.getNodeVoteId();
        result = result * PRIME + ($nodeVoteId == null ? 43 : $nodeVoteId.hashCode());
        final Object $electionId = this.getElectionId();
        result = result * PRIME + ($electionId == null ? 43 : $electionId.hashCode());
        final Object $taskId = this.getTaskId();
        result = result * PRIME + ($taskId == null ? 43 : $taskId.hashCode());
        final Object $candidateCount = this.getCandidateCount();
        result = result * PRIME + ($candidateCount == null ? 43 : $candidateCount.hashCode());
        final Object $voterCount = this.getVoterCount();
        result = result * PRIME + ($voterCount == null ? 43 : $voterCount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectElectionLaunchVo(nodeVoteId=" + this.getNodeVoteId() + ", electionId=" + this.getElectionId() + ", taskId=" + this.getTaskId() + ", candidateCount=" + this.getCandidateCount() + ", voterCount=" + this.getVoterCount() + ")";
    }
}
