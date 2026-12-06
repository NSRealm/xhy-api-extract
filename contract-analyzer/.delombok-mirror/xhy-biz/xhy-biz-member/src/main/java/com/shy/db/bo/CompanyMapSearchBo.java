package com.shy.db.bo;

import com.shy.common.dto.BaseSearchBo;
import java.util.List;

/**
 * @author lxl
 * @Description 单位地图搜索bo
 * @createTime 2024年03月18日 11:13:00
 */
public class CompanyMapSearchBo extends BaseSearchBo {
    private String keyword;
    private String companyPhone;
    private String companyType;
    private String workPlace;
    private Integer branchId;
    private List<Integer> industryIds;
    private List<Integer> tagIds;
    private List<Integer> regionCodes;

    public CompanyMapSearchBo() {
    }

    public String getKeyword() {
        return this.keyword;
    }

    public String getCompanyPhone() {
        return this.companyPhone;
    }

    public String getCompanyType() {
        return this.companyType;
    }

    public String getWorkPlace() {
        return this.workPlace;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public List<Integer> getIndustryIds() {
        return this.industryIds;
    }

    public List<Integer> getTagIds() {
        return this.tagIds;
    }

    public List<Integer> getRegionCodes() {
        return this.regionCodes;
    }

    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    public void setCompanyPhone(final String companyPhone) {
        this.companyPhone = companyPhone;
    }

    public void setCompanyType(final String companyType) {
        this.companyType = companyType;
    }

    public void setWorkPlace(final String workPlace) {
        this.workPlace = workPlace;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setIndustryIds(final List<Integer> industryIds) {
        this.industryIds = industryIds;
    }

    public void setTagIds(final List<Integer> tagIds) {
        this.tagIds = tagIds;
    }

    public void setRegionCodes(final List<Integer> regionCodes) {
        this.regionCodes = regionCodes;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanyMapSearchBo)) return false;
        final CompanyMapSearchBo other = (CompanyMapSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$companyPhone = this.getCompanyPhone();
        final Object other$companyPhone = other.getCompanyPhone();
        if (this$companyPhone == null ? other$companyPhone != null : !this$companyPhone.equals(other$companyPhone)) return false;
        final Object this$companyType = this.getCompanyType();
        final Object other$companyType = other.getCompanyType();
        if (this$companyType == null ? other$companyType != null : !this$companyType.equals(other$companyType)) return false;
        final Object this$workPlace = this.getWorkPlace();
        final Object other$workPlace = other.getWorkPlace();
        if (this$workPlace == null ? other$workPlace != null : !this$workPlace.equals(other$workPlace)) return false;
        final Object this$industryIds = this.getIndustryIds();
        final Object other$industryIds = other.getIndustryIds();
        if (this$industryIds == null ? other$industryIds != null : !this$industryIds.equals(other$industryIds)) return false;
        final Object this$tagIds = this.getTagIds();
        final Object other$tagIds = other.getTagIds();
        if (this$tagIds == null ? other$tagIds != null : !this$tagIds.equals(other$tagIds)) return false;
        final Object this$regionCodes = this.getRegionCodes();
        final Object other$regionCodes = other.getRegionCodes();
        if (this$regionCodes == null ? other$regionCodes != null : !this$regionCodes.equals(other$regionCodes)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanyMapSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $companyPhone = this.getCompanyPhone();
        result = result * PRIME + ($companyPhone == null ? 43 : $companyPhone.hashCode());
        final Object $companyType = this.getCompanyType();
        result = result * PRIME + ($companyType == null ? 43 : $companyType.hashCode());
        final Object $workPlace = this.getWorkPlace();
        result = result * PRIME + ($workPlace == null ? 43 : $workPlace.hashCode());
        final Object $industryIds = this.getIndustryIds();
        result = result * PRIME + ($industryIds == null ? 43 : $industryIds.hashCode());
        final Object $tagIds = this.getTagIds();
        result = result * PRIME + ($tagIds == null ? 43 : $tagIds.hashCode());
        final Object $regionCodes = this.getRegionCodes();
        result = result * PRIME + ($regionCodes == null ? 43 : $regionCodes.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanyMapSearchBo(keyword=" + this.getKeyword() + ", companyPhone=" + this.getCompanyPhone() + ", companyType=" + this.getCompanyType() + ", workPlace=" + this.getWorkPlace() + ", branchId=" + this.getBranchId() + ", industryIds=" + this.getIndustryIds() + ", tagIds=" + this.getTagIds() + ", regionCodes=" + this.getRegionCodes() + ")";
    }
}
