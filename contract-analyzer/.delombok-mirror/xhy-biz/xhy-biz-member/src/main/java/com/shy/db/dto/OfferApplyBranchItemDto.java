package com.shy.db.dto;

public class OfferApplyBranchItemDto {
    private Integer id;
    private String branchName;
    private Integer branchType;
    private Integer offerApplyMemberType;
    private Integer memberApplyMemberType;

    public OfferApplyBranchItemDto() {
    }

    public Integer getId() {
        return this.id;
    }

    public String getBranchName() {
        return this.branchName;
    }

    public Integer getBranchType() {
        return this.branchType;
    }

    public Integer getOfferApplyMemberType() {
        return this.offerApplyMemberType;
    }

    public Integer getMemberApplyMemberType() {
        return this.memberApplyMemberType;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setBranchType(final Integer branchType) {
        this.branchType = branchType;
    }

    public void setOfferApplyMemberType(final Integer offerApplyMemberType) {
        this.offerApplyMemberType = offerApplyMemberType;
    }

    public void setMemberApplyMemberType(final Integer memberApplyMemberType) {
        this.memberApplyMemberType = memberApplyMemberType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OfferApplyBranchItemDto)) return false;
        final OfferApplyBranchItemDto other = (OfferApplyBranchItemDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$branchType = this.getBranchType();
        final Object other$branchType = other.getBranchType();
        if (this$branchType == null ? other$branchType != null : !this$branchType.equals(other$branchType)) return false;
        final Object this$offerApplyMemberType = this.getOfferApplyMemberType();
        final Object other$offerApplyMemberType = other.getOfferApplyMemberType();
        if (this$offerApplyMemberType == null ? other$offerApplyMemberType != null : !this$offerApplyMemberType.equals(other$offerApplyMemberType)) return false;
        final Object this$memberApplyMemberType = this.getMemberApplyMemberType();
        final Object other$memberApplyMemberType = other.getMemberApplyMemberType();
        if (this$memberApplyMemberType == null ? other$memberApplyMemberType != null : !this$memberApplyMemberType.equals(other$memberApplyMemberType)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OfferApplyBranchItemDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $branchType = this.getBranchType();
        result = result * PRIME + ($branchType == null ? 43 : $branchType.hashCode());
        final Object $offerApplyMemberType = this.getOfferApplyMemberType();
        result = result * PRIME + ($offerApplyMemberType == null ? 43 : $offerApplyMemberType.hashCode());
        final Object $memberApplyMemberType = this.getMemberApplyMemberType();
        result = result * PRIME + ($memberApplyMemberType == null ? 43 : $memberApplyMemberType.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OfferApplyBranchItemDto(id=" + this.getId() + ", branchName=" + this.getBranchName() + ", branchType=" + this.getBranchType() + ", offerApplyMemberType=" + this.getOfferApplyMemberType() + ", memberApplyMemberType=" + this.getMemberApplyMemberType() + ")";
    }
}
