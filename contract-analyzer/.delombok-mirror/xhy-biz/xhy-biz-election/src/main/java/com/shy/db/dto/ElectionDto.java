package com.shy.db.dto;

import com.shy.common.dto.TenantShIdBody;
import com.shy.db.entity.XhyElection;
import com.shy.db.entity.XhyElectionOptions;
import com.shy.db.entity.XhyElectionSubject;
import java.util.List;

public class ElectionDto implements TenantShIdBody {
    private Integer shId;
    private XhyElection election;
    private List<XhyElectionOptions> options;
    private List<Long> userIds;
    private List<XhyElectionSubject> subjects;

    public ElectionDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public XhyElection getElection() {
        return this.election;
    }

    public List<XhyElectionOptions> getOptions() {
        return this.options;
    }

    public List<Long> getUserIds() {
        return this.userIds;
    }

    public List<XhyElectionSubject> getSubjects() {
        return this.subjects;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setElection(final XhyElection election) {
        this.election = election;
    }

    public void setOptions(final List<XhyElectionOptions> options) {
        this.options = options;
    }

    public void setUserIds(final List<Long> userIds) {
        this.userIds = userIds;
    }

    public void setSubjects(final List<XhyElectionSubject> subjects) {
        this.subjects = subjects;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ElectionDto)) return false;
        final ElectionDto other = (ElectionDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$election = this.getElection();
        final Object other$election = other.getElection();
        if (this$election == null ? other$election != null : !this$election.equals(other$election)) return false;
        final Object this$options = this.getOptions();
        final Object other$options = other.getOptions();
        if (this$options == null ? other$options != null : !this$options.equals(other$options)) return false;
        final Object this$userIds = this.getUserIds();
        final Object other$userIds = other.getUserIds();
        if (this$userIds == null ? other$userIds != null : !this$userIds.equals(other$userIds)) return false;
        final Object this$subjects = this.getSubjects();
        final Object other$subjects = other.getSubjects();
        if (this$subjects == null ? other$subjects != null : !this$subjects.equals(other$subjects)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ElectionDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $election = this.getElection();
        result = result * PRIME + ($election == null ? 43 : $election.hashCode());
        final Object $options = this.getOptions();
        result = result * PRIME + ($options == null ? 43 : $options.hashCode());
        final Object $userIds = this.getUserIds();
        result = result * PRIME + ($userIds == null ? 43 : $userIds.hashCode());
        final Object $subjects = this.getSubjects();
        result = result * PRIME + ($subjects == null ? 43 : $subjects.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ElectionDto(shId=" + this.getShId() + ", election=" + this.getElection() + ", options=" + this.getOptions() + ", userIds=" + this.getUserIds() + ", subjects=" + this.getSubjects() + ")";
    }
}
