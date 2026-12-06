package com.shy.common.dto;

/**
 * 用户身份信息dto
 */
public class UserIdentityDto {
    /**
     * identityType为1和4时 存放memberId
     * identityType为2时 存放expertId
     * identityType为5时 存放practitionerId
     */
    private Long subjectId;
    /**
     * 1:member 2:expert 4:staff 5:practitioner
     */
    private Integer identityType;
    private Boolean isOffer;
    /**
     * 身份信息： 职位名称+单位名称
     */
    private String identity;
    /**
     * 协会id：  0：总会  其它：分会
     */
    private Integer branchId;
    /**
     * 协会名称
     */
    private String branchName;

    public UserIdentityDto() {
    }

    /**
     * identityType为1和4时 存放memberId
     * identityType为2时 存放expertId
     * identityType为5时 存放practitionerId
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 1:member 2:expert 4:staff 5:practitioner
     */
    public Integer getIdentityType() {
        return this.identityType;
    }

    public Boolean getIsOffer() {
        return this.isOffer;
    }

    /**
     * 身份信息： 职位名称+单位名称
     */
    public String getIdentity() {
        return this.identity;
    }

    /**
     * 协会id：  0：总会  其它：分会
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 协会名称
     */
    public String getBranchName() {
        return this.branchName;
    }

    /**
     * identityType为1和4时 存放memberId
     * identityType为2时 存放expertId
     * identityType为5时 存放practitionerId
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 1:member 2:expert 4:staff 5:practitioner
     */
    public void setIdentityType(final Integer identityType) {
        this.identityType = identityType;
    }

    public void setIsOffer(final Boolean isOffer) {
        this.isOffer = isOffer;
    }

    /**
     * 身份信息： 职位名称+单位名称
     */
    public void setIdentity(final String identity) {
        this.identity = identity;
    }

    /**
     * 协会id：  0：总会  其它：分会
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 协会名称
     */
    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserIdentityDto)) return false;
        final UserIdentityDto other = (UserIdentityDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$identityType = this.getIdentityType();
        final Object other$identityType = other.getIdentityType();
        if (this$identityType == null ? other$identityType != null : !this$identityType.equals(other$identityType)) return false;
        final Object this$isOffer = this.getIsOffer();
        final Object other$isOffer = other.getIsOffer();
        if (this$isOffer == null ? other$isOffer != null : !this$isOffer.equals(other$isOffer)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$identity = this.getIdentity();
        final Object other$identity = other.getIdentity();
        if (this$identity == null ? other$identity != null : !this$identity.equals(other$identity)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserIdentityDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $identityType = this.getIdentityType();
        result = result * PRIME + ($identityType == null ? 43 : $identityType.hashCode());
        final Object $isOffer = this.getIsOffer();
        result = result * PRIME + ($isOffer == null ? 43 : $isOffer.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $identity = this.getIdentity();
        result = result * PRIME + ($identity == null ? 43 : $identity.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserIdentityDto(subjectId=" + this.getSubjectId() + ", identityType=" + this.getIdentityType() + ", isOffer=" + this.getIsOffer() + ", identity=" + this.getIdentity() + ", branchId=" + this.getBranchId() + ", branchName=" + this.getBranchName() + ")";
    }
}
