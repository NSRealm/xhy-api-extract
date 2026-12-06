package com.shy.db.vo;

import com.shy.db.entity.XhyElection;
import com.shy.db.entity.XhyElectionOptions;
import com.shy.db.entity.XhyElectionSubject;
import java.util.List;

public class ElectionVo {
    private XhyElection election;
    private List<XhyElectionSubject> electionSubjects;
    private List<XhyElectionOptions> electionOptions;
    private List<Long> userIds;

    public ElectionVo() {
    }

    public XhyElection getElection() {
        return this.election;
    }

    public List<XhyElectionSubject> getElectionSubjects() {
        return this.electionSubjects;
    }

    public List<XhyElectionOptions> getElectionOptions() {
        return this.electionOptions;
    }

    public List<Long> getUserIds() {
        return this.userIds;
    }

    public void setElection(final XhyElection election) {
        this.election = election;
    }

    public void setElectionSubjects(final List<XhyElectionSubject> electionSubjects) {
        this.electionSubjects = electionSubjects;
    }

    public void setElectionOptions(final List<XhyElectionOptions> electionOptions) {
        this.electionOptions = electionOptions;
    }

    public void setUserIds(final List<Long> userIds) {
        this.userIds = userIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ElectionVo)) return false;
        final ElectionVo other = (ElectionVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$election = this.getElection();
        final Object other$election = other.getElection();
        if (this$election == null ? other$election != null : !this$election.equals(other$election)) return false;
        final Object this$electionSubjects = this.getElectionSubjects();
        final Object other$electionSubjects = other.getElectionSubjects();
        if (this$electionSubjects == null ? other$electionSubjects != null : !this$electionSubjects.equals(other$electionSubjects)) return false;
        final Object this$electionOptions = this.getElectionOptions();
        final Object other$electionOptions = other.getElectionOptions();
        if (this$electionOptions == null ? other$electionOptions != null : !this$electionOptions.equals(other$electionOptions)) return false;
        final Object this$userIds = this.getUserIds();
        final Object other$userIds = other.getUserIds();
        if (this$userIds == null ? other$userIds != null : !this$userIds.equals(other$userIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ElectionVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $election = this.getElection();
        result = result * PRIME + ($election == null ? 43 : $election.hashCode());
        final Object $electionSubjects = this.getElectionSubjects();
        result = result * PRIME + ($electionSubjects == null ? 43 : $electionSubjects.hashCode());
        final Object $electionOptions = this.getElectionOptions();
        result = result * PRIME + ($electionOptions == null ? 43 : $electionOptions.hashCode());
        final Object $userIds = this.getUserIds();
        result = result * PRIME + ($userIds == null ? 43 : $userIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ElectionVo(election=" + this.getElection() + ", electionSubjects=" + this.getElectionSubjects() + ", electionOptions=" + this.getElectionOptions() + ", userIds=" + this.getUserIds() + ")";
    }
}
