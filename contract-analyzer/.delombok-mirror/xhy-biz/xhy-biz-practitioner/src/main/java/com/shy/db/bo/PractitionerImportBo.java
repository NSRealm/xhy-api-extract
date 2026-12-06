package com.shy.db.bo;

import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.PractitionerFormDto;
import com.shy.common.dto.bizForm.UserFormDto;

/**
 * @author lxl
 * @Description
 * @createTime 2024年12月05日 09:47:00
 */
public class PractitionerImportBo {
    private Integer rowIndex;
    private PractitionerFormDto practitioner;
    private UserFormDto user;
    private CompanyFormDto company;
    private Long subjectId;
    private Long practitionerId;

    public PractitionerImportBo() {
    }

    public Integer getRowIndex() {
        return this.rowIndex;
    }

    public PractitionerFormDto getPractitioner() {
        return this.practitioner;
    }

    public UserFormDto getUser() {
        return this.user;
    }

    public CompanyFormDto getCompany() {
        return this.company;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Long getPractitionerId() {
        return this.practitionerId;
    }

    public void setRowIndex(final Integer rowIndex) {
        this.rowIndex = rowIndex;
    }

    public void setPractitioner(final PractitionerFormDto practitioner) {
        this.practitioner = practitioner;
    }

    public void setUser(final UserFormDto user) {
        this.user = user;
    }

    public void setCompany(final CompanyFormDto company) {
        this.company = company;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setPractitionerId(final Long practitionerId) {
        this.practitionerId = practitionerId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PractitionerImportBo)) return false;
        final PractitionerImportBo other = (PractitionerImportBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$rowIndex = this.getRowIndex();
        final Object other$rowIndex = other.getRowIndex();
        if (this$rowIndex == null ? other$rowIndex != null : !this$rowIndex.equals(other$rowIndex)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$practitionerId = this.getPractitionerId();
        final Object other$practitionerId = other.getPractitionerId();
        if (this$practitionerId == null ? other$practitionerId != null : !this$practitionerId.equals(other$practitionerId)) return false;
        final Object this$practitioner = this.getPractitioner();
        final Object other$practitioner = other.getPractitioner();
        if (this$practitioner == null ? other$practitioner != null : !this$practitioner.equals(other$practitioner)) return false;
        final Object this$user = this.getUser();
        final Object other$user = other.getUser();
        if (this$user == null ? other$user != null : !this$user.equals(other$user)) return false;
        final Object this$company = this.getCompany();
        final Object other$company = other.getCompany();
        if (this$company == null ? other$company != null : !this$company.equals(other$company)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PractitionerImportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $rowIndex = this.getRowIndex();
        result = result * PRIME + ($rowIndex == null ? 43 : $rowIndex.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $practitionerId = this.getPractitionerId();
        result = result * PRIME + ($practitionerId == null ? 43 : $practitionerId.hashCode());
        final Object $practitioner = this.getPractitioner();
        result = result * PRIME + ($practitioner == null ? 43 : $practitioner.hashCode());
        final Object $user = this.getUser();
        result = result * PRIME + ($user == null ? 43 : $user.hashCode());
        final Object $company = this.getCompany();
        result = result * PRIME + ($company == null ? 43 : $company.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PractitionerImportBo(rowIndex=" + this.getRowIndex() + ", practitioner=" + this.getPractitioner() + ", user=" + this.getUser() + ", company=" + this.getCompany() + ", subjectId=" + this.getSubjectId() + ", practitionerId=" + this.getPractitionerId() + ")";
    }
}
