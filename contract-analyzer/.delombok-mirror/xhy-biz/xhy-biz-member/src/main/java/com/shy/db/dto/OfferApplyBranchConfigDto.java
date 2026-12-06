package com.shy.db.dto;

import java.util.List;

public class OfferApplyBranchConfigDto {
    private Integer chamberOfferApplyMemberType;
    private Integer chamberMemberApplyMemberType;
    private List<OfferApplyBranchItemDto> branches;

    public OfferApplyBranchConfigDto() {
    }

    public Integer getChamberOfferApplyMemberType() {
        return this.chamberOfferApplyMemberType;
    }

    public Integer getChamberMemberApplyMemberType() {
        return this.chamberMemberApplyMemberType;
    }

    public List<OfferApplyBranchItemDto> getBranches() {
        return this.branches;
    }

    public void setChamberOfferApplyMemberType(final Integer chamberOfferApplyMemberType) {
        this.chamberOfferApplyMemberType = chamberOfferApplyMemberType;
    }

    public void setChamberMemberApplyMemberType(final Integer chamberMemberApplyMemberType) {
        this.chamberMemberApplyMemberType = chamberMemberApplyMemberType;
    }

    public void setBranches(final List<OfferApplyBranchItemDto> branches) {
        this.branches = branches;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OfferApplyBranchConfigDto)) return false;
        final OfferApplyBranchConfigDto other = (OfferApplyBranchConfigDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$chamberOfferApplyMemberType = this.getChamberOfferApplyMemberType();
        final Object other$chamberOfferApplyMemberType = other.getChamberOfferApplyMemberType();
        if (this$chamberOfferApplyMemberType == null ? other$chamberOfferApplyMemberType != null : !this$chamberOfferApplyMemberType.equals(other$chamberOfferApplyMemberType)) return false;
        final Object this$chamberMemberApplyMemberType = this.getChamberMemberApplyMemberType();
        final Object other$chamberMemberApplyMemberType = other.getChamberMemberApplyMemberType();
        if (this$chamberMemberApplyMemberType == null ? other$chamberMemberApplyMemberType != null : !this$chamberMemberApplyMemberType.equals(other$chamberMemberApplyMemberType)) return false;
        final Object this$branches = this.getBranches();
        final Object other$branches = other.getBranches();
        if (this$branches == null ? other$branches != null : !this$branches.equals(other$branches)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OfferApplyBranchConfigDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $chamberOfferApplyMemberType = this.getChamberOfferApplyMemberType();
        result = result * PRIME + ($chamberOfferApplyMemberType == null ? 43 : $chamberOfferApplyMemberType.hashCode());
        final Object $chamberMemberApplyMemberType = this.getChamberMemberApplyMemberType();
        result = result * PRIME + ($chamberMemberApplyMemberType == null ? 43 : $chamberMemberApplyMemberType.hashCode());
        final Object $branches = this.getBranches();
        result = result * PRIME + ($branches == null ? 43 : $branches.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OfferApplyBranchConfigDto(chamberOfferApplyMemberType=" + this.getChamberOfferApplyMemberType() + ", chamberMemberApplyMemberType=" + this.getChamberMemberApplyMemberType() + ", branches=" + this.getBranches() + ")";
    }
}
