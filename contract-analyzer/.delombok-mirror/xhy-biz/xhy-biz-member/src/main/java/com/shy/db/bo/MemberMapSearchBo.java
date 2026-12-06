package com.shy.db.bo;

import com.shy.common.dto.BaseSearchBo;
import com.shy.common.dto.TenantShIdBody;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @Description 会员地图搜索bo
 * @createTime 2024年03月18日 11:13:00
 */
public class MemberMapSearchBo extends BaseSearchBo implements TenantShIdBody {
    private String keyword;
    private String companyPhone;
    private String companyType;
    private String workPlace;
    //为了兼容老的小程序搜索
    private Integer industryId;
    private Integer branchId;
    private List<Integer> industryIds;
    private List<Integer> tagIds;
    private Boolean expired;
    private Boolean needPay;
    private Date joinStartTime;
    private Date joinEndTime;
    private List<Integer> regionCodes;
    private Long adminId;

    public MemberMapSearchBo() {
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

    public Integer getIndustryId() {
        return this.industryId;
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

    public Boolean getExpired() {
        return this.expired;
    }

    public Boolean getNeedPay() {
        return this.needPay;
    }

    public Date getJoinStartTime() {
        return this.joinStartTime;
    }

    public Date getJoinEndTime() {
        return this.joinEndTime;
    }

    public List<Integer> getRegionCodes() {
        return this.regionCodes;
    }

    public Long getAdminId() {
        return this.adminId;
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

    public void setIndustryId(final Integer industryId) {
        this.industryId = industryId;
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

    public void setExpired(final Boolean expired) {
        this.expired = expired;
    }

    public void setNeedPay(final Boolean needPay) {
        this.needPay = needPay;
    }

    public void setJoinStartTime(final Date joinStartTime) {
        this.joinStartTime = joinStartTime;
    }

    public void setJoinEndTime(final Date joinEndTime) {
        this.joinEndTime = joinEndTime;
    }

    public void setRegionCodes(final List<Integer> regionCodes) {
        this.regionCodes = regionCodes;
    }

    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberMapSearchBo)) return false;
        final MemberMapSearchBo other = (MemberMapSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$industryId = this.getIndustryId();
        final Object other$industryId = other.getIndustryId();
        if (this$industryId == null ? other$industryId != null : !this$industryId.equals(other$industryId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$expired = this.getExpired();
        final Object other$expired = other.getExpired();
        if (this$expired == null ? other$expired != null : !this$expired.equals(other$expired)) return false;
        final Object this$needPay = this.getNeedPay();
        final Object other$needPay = other.getNeedPay();
        if (this$needPay == null ? other$needPay != null : !this$needPay.equals(other$needPay)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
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
        final Object this$joinStartTime = this.getJoinStartTime();
        final Object other$joinStartTime = other.getJoinStartTime();
        if (this$joinStartTime == null ? other$joinStartTime != null : !this$joinStartTime.equals(other$joinStartTime)) return false;
        final Object this$joinEndTime = this.getJoinEndTime();
        final Object other$joinEndTime = other.getJoinEndTime();
        if (this$joinEndTime == null ? other$joinEndTime != null : !this$joinEndTime.equals(other$joinEndTime)) return false;
        final Object this$regionCodes = this.getRegionCodes();
        final Object other$regionCodes = other.getRegionCodes();
        if (this$regionCodes == null ? other$regionCodes != null : !this$regionCodes.equals(other$regionCodes)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberMapSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $industryId = this.getIndustryId();
        result = result * PRIME + ($industryId == null ? 43 : $industryId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $expired = this.getExpired();
        result = result * PRIME + ($expired == null ? 43 : $expired.hashCode());
        final Object $needPay = this.getNeedPay();
        result = result * PRIME + ($needPay == null ? 43 : $needPay.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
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
        final Object $joinStartTime = this.getJoinStartTime();
        result = result * PRIME + ($joinStartTime == null ? 43 : $joinStartTime.hashCode());
        final Object $joinEndTime = this.getJoinEndTime();
        result = result * PRIME + ($joinEndTime == null ? 43 : $joinEndTime.hashCode());
        final Object $regionCodes = this.getRegionCodes();
        result = result * PRIME + ($regionCodes == null ? 43 : $regionCodes.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberMapSearchBo(keyword=" + this.getKeyword() + ", companyPhone=" + this.getCompanyPhone() + ", companyType=" + this.getCompanyType() + ", workPlace=" + this.getWorkPlace() + ", industryId=" + this.getIndustryId() + ", branchId=" + this.getBranchId() + ", industryIds=" + this.getIndustryIds() + ", tagIds=" + this.getTagIds() + ", expired=" + this.getExpired() + ", needPay=" + this.getNeedPay() + ", joinStartTime=" + this.getJoinStartTime() + ", joinEndTime=" + this.getJoinEndTime() + ", regionCodes=" + this.getRegionCodes() + ", adminId=" + this.getAdminId() + ")";
    }
}
