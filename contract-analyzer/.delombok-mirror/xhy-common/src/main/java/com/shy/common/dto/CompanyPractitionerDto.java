package com.shy.common.dto;

import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description 个人信息 带从业信息
 * @createTime 2024年06月21日 14:42:00
 */
public class CompanyPractitionerDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "company不能为空")
    private CompanyFormDto company;
    private List<PractitionerInfo> practitionerInfos;
    private Integer rowIndex;

    public CompanyPractitionerDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public CompanyFormDto getCompany() {
        return this.company;
    }

    public List<PractitionerInfo> getPractitionerInfos() {
        return this.practitionerInfos;
    }

    public Integer getRowIndex() {
        return this.rowIndex;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCompany(final CompanyFormDto company) {
        this.company = company;
    }

    public void setPractitionerInfos(final List<PractitionerInfo> practitionerInfos) {
        this.practitionerInfos = practitionerInfos;
    }

    public void setRowIndex(final Integer rowIndex) {
        this.rowIndex = rowIndex;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanyPractitionerDto)) return false;
        final CompanyPractitionerDto other = (CompanyPractitionerDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$rowIndex = this.getRowIndex();
        final Object other$rowIndex = other.getRowIndex();
        if (this$rowIndex == null ? other$rowIndex != null : !this$rowIndex.equals(other$rowIndex)) return false;
        final Object this$company = this.getCompany();
        final Object other$company = other.getCompany();
        if (this$company == null ? other$company != null : !this$company.equals(other$company)) return false;
        final Object this$practitionerInfos = this.getPractitionerInfos();
        final Object other$practitionerInfos = other.getPractitionerInfos();
        if (this$practitionerInfos == null ? other$practitionerInfos != null : !this$practitionerInfos.equals(other$practitionerInfos)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanyPractitionerDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $rowIndex = this.getRowIndex();
        result = result * PRIME + ($rowIndex == null ? 43 : $rowIndex.hashCode());
        final Object $company = this.getCompany();
        result = result * PRIME + ($company == null ? 43 : $company.hashCode());
        final Object $practitionerInfos = this.getPractitionerInfos();
        result = result * PRIME + ($practitionerInfos == null ? 43 : $practitionerInfos.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanyPractitionerDto(shId=" + this.getShId() + ", company=" + this.getCompany() + ", practitionerInfos=" + this.getPractitionerInfos() + ", rowIndex=" + this.getRowIndex() + ")";
    }
}
