package com.shy.db.dto;

import com.shy.common.dto.TenantShIdBody;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

public class ElectionUserDto implements TenantShIdBody {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "electionId不能为空")
    private Long electionId;
    @NotNull(message = "userIds不能为空")
    private List<Long> userIds = new ArrayList<>();

    public ElectionUserDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getElectionId() {
        return this.electionId;
    }

    public List<Long> getUserIds() {
        return this.userIds;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setElectionId(final Long electionId) {
        this.electionId = electionId;
    }

    public void setUserIds(final List<Long> userIds) {
        this.userIds = userIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ElectionUserDto)) return false;
        final ElectionUserDto other = (ElectionUserDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$electionId = this.getElectionId();
        final Object other$electionId = other.getElectionId();
        if (this$electionId == null ? other$electionId != null : !this$electionId.equals(other$electionId)) return false;
        final Object this$userIds = this.getUserIds();
        final Object other$userIds = other.getUserIds();
        if (this$userIds == null ? other$userIds != null : !this$userIds.equals(other$userIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ElectionUserDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $electionId = this.getElectionId();
        result = result * PRIME + ($electionId == null ? 43 : $electionId.hashCode());
        final Object $userIds = this.getUserIds();
        result = result * PRIME + ($userIds == null ? 43 : $userIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ElectionUserDto(shId=" + this.getShId() + ", electionId=" + this.getElectionId() + ", userIds=" + this.getUserIds() + ")";
    }
}
