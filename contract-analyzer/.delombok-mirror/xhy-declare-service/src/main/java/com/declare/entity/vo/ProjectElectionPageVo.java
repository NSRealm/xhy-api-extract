package com.declare.entity.vo;

import com.shy.common.dto.ProjectElectionResultDto;
import com.shy.common.vo.TaskExecutorVo;
import java.util.List;

public class ProjectElectionPageVo {
    private List<ProjectElectionCandidateVo> list;
    private long total;
    private ProjectElectionResultDto election;
    private Integer submittedCount;
    private Integer totalVoterCount;
    private List<TaskExecutorVo> voters;

    public ProjectElectionPageVo() {
    }

    public List<ProjectElectionCandidateVo> getList() {
        return this.list;
    }

    public long getTotal() {
        return this.total;
    }

    public ProjectElectionResultDto getElection() {
        return this.election;
    }

    public Integer getSubmittedCount() {
        return this.submittedCount;
    }

    public Integer getTotalVoterCount() {
        return this.totalVoterCount;
    }

    public List<TaskExecutorVo> getVoters() {
        return this.voters;
    }

    public void setList(final List<ProjectElectionCandidateVo> list) {
        this.list = list;
    }

    public void setTotal(final long total) {
        this.total = total;
    }

    public void setElection(final ProjectElectionResultDto election) {
        this.election = election;
    }

    public void setSubmittedCount(final Integer submittedCount) {
        this.submittedCount = submittedCount;
    }

    public void setTotalVoterCount(final Integer totalVoterCount) {
        this.totalVoterCount = totalVoterCount;
    }

    public void setVoters(final List<TaskExecutorVo> voters) {
        this.voters = voters;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectElectionPageVo)) return false;
        final ProjectElectionPageVo other = (ProjectElectionPageVo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getTotal() != other.getTotal()) return false;
        final Object this$submittedCount = this.getSubmittedCount();
        final Object other$submittedCount = other.getSubmittedCount();
        if (this$submittedCount == null ? other$submittedCount != null : !this$submittedCount.equals(other$submittedCount)) return false;
        final Object this$totalVoterCount = this.getTotalVoterCount();
        final Object other$totalVoterCount = other.getTotalVoterCount();
        if (this$totalVoterCount == null ? other$totalVoterCount != null : !this$totalVoterCount.equals(other$totalVoterCount)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        final Object this$election = this.getElection();
        final Object other$election = other.getElection();
        if (this$election == null ? other$election != null : !this$election.equals(other$election)) return false;
        final Object this$voters = this.getVoters();
        final Object other$voters = other.getVoters();
        if (this$voters == null ? other$voters != null : !this$voters.equals(other$voters)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectElectionPageVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final long $total = this.getTotal();
        result = result * PRIME + (int) ($total >>> 32 ^ $total);
        final Object $submittedCount = this.getSubmittedCount();
        result = result * PRIME + ($submittedCount == null ? 43 : $submittedCount.hashCode());
        final Object $totalVoterCount = this.getTotalVoterCount();
        result = result * PRIME + ($totalVoterCount == null ? 43 : $totalVoterCount.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        final Object $election = this.getElection();
        result = result * PRIME + ($election == null ? 43 : $election.hashCode());
        final Object $voters = this.getVoters();
        result = result * PRIME + ($voters == null ? 43 : $voters.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectElectionPageVo(list=" + this.getList() + ", total=" + this.getTotal() + ", election=" + this.getElection() + ", submittedCount=" + this.getSubmittedCount() + ", totalVoterCount=" + this.getTotalVoterCount() + ", voters=" + this.getVoters() + ")";
    }
}
