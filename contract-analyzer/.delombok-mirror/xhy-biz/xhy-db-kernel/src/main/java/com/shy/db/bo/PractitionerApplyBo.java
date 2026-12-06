package com.shy.db.bo;

/**
 * Cross-domain BO for creating practitioner records from a member application.
 * Avoids circular dependency between xhy-biz-member and xhy-biz-practitioner.
 */
public class PractitionerApplyBo {
    private Long practitionerType;
    private Integer shId;
    private Long subjectId;

    public PractitionerApplyBo() {
    }

    public Long getPractitionerType() {
        return this.practitionerType;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public void setPractitionerType(final Long practitionerType) {
        this.practitionerType = practitionerType;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PractitionerApplyBo)) return false;
        final PractitionerApplyBo other = (PractitionerApplyBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$practitionerType = this.getPractitionerType();
        final Object other$practitionerType = other.getPractitionerType();
        if (this$practitionerType == null ? other$practitionerType != null : !this$practitionerType.equals(other$practitionerType)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PractitionerApplyBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $practitionerType = this.getPractitionerType();
        result = result * PRIME + ($practitionerType == null ? 43 : $practitionerType.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PractitionerApplyBo(practitionerType=" + this.getPractitionerType() + ", shId=" + this.getShId() + ", subjectId=" + this.getSubjectId() + ")";
    }
}
