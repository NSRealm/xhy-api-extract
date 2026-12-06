package com.shy.db.vo;

import java.util.List;
import java.util.Map;

public class ElectionResultVo {
    private List<IdNameVo> electionSubjects;
    private List<IdNameVo> electionOptions;
    private List<IdNameVo> electionUsers;
    private Map<String, IdNameVo> userSubjectMap;
    private Map<String, Integer> optionSubjectMap;

    public ElectionResultVo() {
    }

    public List<IdNameVo> getElectionSubjects() {
        return this.electionSubjects;
    }

    public List<IdNameVo> getElectionOptions() {
        return this.electionOptions;
    }

    public List<IdNameVo> getElectionUsers() {
        return this.electionUsers;
    }

    public Map<String, IdNameVo> getUserSubjectMap() {
        return this.userSubjectMap;
    }

    public Map<String, Integer> getOptionSubjectMap() {
        return this.optionSubjectMap;
    }

    public void setElectionSubjects(final List<IdNameVo> electionSubjects) {
        this.electionSubjects = electionSubjects;
    }

    public void setElectionOptions(final List<IdNameVo> electionOptions) {
        this.electionOptions = electionOptions;
    }

    public void setElectionUsers(final List<IdNameVo> electionUsers) {
        this.electionUsers = electionUsers;
    }

    public void setUserSubjectMap(final Map<String, IdNameVo> userSubjectMap) {
        this.userSubjectMap = userSubjectMap;
    }

    public void setOptionSubjectMap(final Map<String, Integer> optionSubjectMap) {
        this.optionSubjectMap = optionSubjectMap;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ElectionResultVo)) return false;
        final ElectionResultVo other = (ElectionResultVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$electionSubjects = this.getElectionSubjects();
        final Object other$electionSubjects = other.getElectionSubjects();
        if (this$electionSubjects == null ? other$electionSubjects != null : !this$electionSubjects.equals(other$electionSubjects)) return false;
        final Object this$electionOptions = this.getElectionOptions();
        final Object other$electionOptions = other.getElectionOptions();
        if (this$electionOptions == null ? other$electionOptions != null : !this$electionOptions.equals(other$electionOptions)) return false;
        final Object this$electionUsers = this.getElectionUsers();
        final Object other$electionUsers = other.getElectionUsers();
        if (this$electionUsers == null ? other$electionUsers != null : !this$electionUsers.equals(other$electionUsers)) return false;
        final Object this$userSubjectMap = this.getUserSubjectMap();
        final Object other$userSubjectMap = other.getUserSubjectMap();
        if (this$userSubjectMap == null ? other$userSubjectMap != null : !this$userSubjectMap.equals(other$userSubjectMap)) return false;
        final Object this$optionSubjectMap = this.getOptionSubjectMap();
        final Object other$optionSubjectMap = other.getOptionSubjectMap();
        if (this$optionSubjectMap == null ? other$optionSubjectMap != null : !this$optionSubjectMap.equals(other$optionSubjectMap)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ElectionResultVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $electionSubjects = this.getElectionSubjects();
        result = result * PRIME + ($electionSubjects == null ? 43 : $electionSubjects.hashCode());
        final Object $electionOptions = this.getElectionOptions();
        result = result * PRIME + ($electionOptions == null ? 43 : $electionOptions.hashCode());
        final Object $electionUsers = this.getElectionUsers();
        result = result * PRIME + ($electionUsers == null ? 43 : $electionUsers.hashCode());
        final Object $userSubjectMap = this.getUserSubjectMap();
        result = result * PRIME + ($userSubjectMap == null ? 43 : $userSubjectMap.hashCode());
        final Object $optionSubjectMap = this.getOptionSubjectMap();
        result = result * PRIME + ($optionSubjectMap == null ? 43 : $optionSubjectMap.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ElectionResultVo(electionSubjects=" + this.getElectionSubjects() + ", electionOptions=" + this.getElectionOptions() + ", electionUsers=" + this.getElectionUsers() + ", userSubjectMap=" + this.getUserSubjectMap() + ", optionSubjectMap=" + this.getOptionSubjectMap() + ")";
    }
}
