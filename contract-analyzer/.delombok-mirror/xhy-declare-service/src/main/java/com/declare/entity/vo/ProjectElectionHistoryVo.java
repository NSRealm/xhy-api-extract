package com.declare.entity.vo;

import java.util.Date;

public class ProjectElectionHistoryVo {
    private Long nodeVoteId;
    private Long electionId;
    private String title;
    private Date startTime;
    private Date endTime;
    private Integer totalElectionNum;
    private Integer candidateCount;
    private Integer submittedCount;
    private Integer totalVoterCount;
    private Boolean active;
    private String statusText;
    /**
     * 表决人（发起时选择的专家组/用户组名称），与等额表决历史口径一致
     */
    private String voterGroupName;

    public ProjectElectionHistoryVo() {
    }

    public Long getNodeVoteId() {
        return this.nodeVoteId;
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

    public Integer getTotalElectionNum() {
        return this.totalElectionNum;
    }

    public Integer getCandidateCount() {
        return this.candidateCount;
    }

    public Integer getSubmittedCount() {
        return this.submittedCount;
    }

    public Integer getTotalVoterCount() {
        return this.totalVoterCount;
    }

    public Boolean getActive() {
        return this.active;
    }

    public String getStatusText() {
        return this.statusText;
    }

    /**
     * 表决人（发起时选择的专家组/用户组名称），与等额表决历史口径一致
     */
    public String getVoterGroupName() {
        return this.voterGroupName;
    }

    public void setNodeVoteId(final Long nodeVoteId) {
        this.nodeVoteId = nodeVoteId;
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

    public void setTotalElectionNum(final Integer totalElectionNum) {
        this.totalElectionNum = totalElectionNum;
    }

    public void setCandidateCount(final Integer candidateCount) {
        this.candidateCount = candidateCount;
    }

    public void setSubmittedCount(final Integer submittedCount) {
        this.submittedCount = submittedCount;
    }

    public void setTotalVoterCount(final Integer totalVoterCount) {
        this.totalVoterCount = totalVoterCount;
    }

    public void setActive(final Boolean active) {
        this.active = active;
    }

    public void setStatusText(final String statusText) {
        this.statusText = statusText;
    }

    /**
     * 表决人（发起时选择的专家组/用户组名称），与等额表决历史口径一致
     */
    public void setVoterGroupName(final String voterGroupName) {
        this.voterGroupName = voterGroupName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectElectionHistoryVo)) return false;
        final ProjectElectionHistoryVo other = (ProjectElectionHistoryVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$nodeVoteId = this.getNodeVoteId();
        final Object other$nodeVoteId = other.getNodeVoteId();
        if (this$nodeVoteId == null ? other$nodeVoteId != null : !this$nodeVoteId.equals(other$nodeVoteId)) return false;
        final Object this$electionId = this.getElectionId();
        final Object other$electionId = other.getElectionId();
        if (this$electionId == null ? other$electionId != null : !this$electionId.equals(other$electionId)) return false;
        final Object this$totalElectionNum = this.getTotalElectionNum();
        final Object other$totalElectionNum = other.getTotalElectionNum();
        if (this$totalElectionNum == null ? other$totalElectionNum != null : !this$totalElectionNum.equals(other$totalElectionNum)) return false;
        final Object this$candidateCount = this.getCandidateCount();
        final Object other$candidateCount = other.getCandidateCount();
        if (this$candidateCount == null ? other$candidateCount != null : !this$candidateCount.equals(other$candidateCount)) return false;
        final Object this$submittedCount = this.getSubmittedCount();
        final Object other$submittedCount = other.getSubmittedCount();
        if (this$submittedCount == null ? other$submittedCount != null : !this$submittedCount.equals(other$submittedCount)) return false;
        final Object this$totalVoterCount = this.getTotalVoterCount();
        final Object other$totalVoterCount = other.getTotalVoterCount();
        if (this$totalVoterCount == null ? other$totalVoterCount != null : !this$totalVoterCount.equals(other$totalVoterCount)) return false;
        final Object this$active = this.getActive();
        final Object other$active = other.getActive();
        if (this$active == null ? other$active != null : !this$active.equals(other$active)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$statusText = this.getStatusText();
        final Object other$statusText = other.getStatusText();
        if (this$statusText == null ? other$statusText != null : !this$statusText.equals(other$statusText)) return false;
        final Object this$voterGroupName = this.getVoterGroupName();
        final Object other$voterGroupName = other.getVoterGroupName();
        if (this$voterGroupName == null ? other$voterGroupName != null : !this$voterGroupName.equals(other$voterGroupName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectElectionHistoryVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $nodeVoteId = this.getNodeVoteId();
        result = result * PRIME + ($nodeVoteId == null ? 43 : $nodeVoteId.hashCode());
        final Object $electionId = this.getElectionId();
        result = result * PRIME + ($electionId == null ? 43 : $electionId.hashCode());
        final Object $totalElectionNum = this.getTotalElectionNum();
        result = result * PRIME + ($totalElectionNum == null ? 43 : $totalElectionNum.hashCode());
        final Object $candidateCount = this.getCandidateCount();
        result = result * PRIME + ($candidateCount == null ? 43 : $candidateCount.hashCode());
        final Object $submittedCount = this.getSubmittedCount();
        result = result * PRIME + ($submittedCount == null ? 43 : $submittedCount.hashCode());
        final Object $totalVoterCount = this.getTotalVoterCount();
        result = result * PRIME + ($totalVoterCount == null ? 43 : $totalVoterCount.hashCode());
        final Object $active = this.getActive();
        result = result * PRIME + ($active == null ? 43 : $active.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $statusText = this.getStatusText();
        result = result * PRIME + ($statusText == null ? 43 : $statusText.hashCode());
        final Object $voterGroupName = this.getVoterGroupName();
        result = result * PRIME + ($voterGroupName == null ? 43 : $voterGroupName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectElectionHistoryVo(nodeVoteId=" + this.getNodeVoteId() + ", electionId=" + this.getElectionId() + ", title=" + this.getTitle() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", totalElectionNum=" + this.getTotalElectionNum() + ", candidateCount=" + this.getCandidateCount() + ", submittedCount=" + this.getSubmittedCount() + ", totalVoterCount=" + this.getTotalVoterCount() + ", active=" + this.getActive() + ", statusText=" + this.getStatusText() + ", voterGroupName=" + this.getVoterGroupName() + ")";
    }
}
