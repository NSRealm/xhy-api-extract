package com.shy.db.vo;

/**
 * @author PC
 * @Description 单位地图返回VO
 */
public class CompanyListForMap {
    private Long id;
    private Long memberId;
    private Long companyId;
    private String companyName;
    private String address;
    private String lng;
    private String lat;
    private String mainProduct;
    private Integer industryId;
    private String industryName;
    private String companyType;
    private String workPlace;
    private String companyPhone;
    private Integer branchId;
    private String branchName;
    /**
     * 负责人姓名
     */
    private String username;
    /**
     * 负责人职务
     */
    private String companyJobName;
    /**
     * 会员职务
     */
    private String jobName;

    public CompanyListForMap() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getAddress() {
        return this.address;
    }

    public String getLng() {
        return this.lng;
    }

    public String getLat() {
        return this.lat;
    }

    public String getMainProduct() {
        return this.mainProduct;
    }

    public Integer getIndustryId() {
        return this.industryId;
    }

    public String getIndustryName() {
        return this.industryName;
    }

    public String getCompanyType() {
        return this.companyType;
    }

    public String getWorkPlace() {
        return this.workPlace;
    }

    public String getCompanyPhone() {
        return this.companyPhone;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public String getBranchName() {
        return this.branchName;
    }

    /**
     * 负责人姓名
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 负责人职务
     */
    public String getCompanyJobName() {
        return this.companyJobName;
    }

    /**
     * 会员职务
     */
    public String getJobName() {
        return this.jobName;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setAddress(final String address) {
        this.address = address;
    }

    public void setLng(final String lng) {
        this.lng = lng;
    }

    public void setLat(final String lat) {
        this.lat = lat;
    }

    public void setMainProduct(final String mainProduct) {
        this.mainProduct = mainProduct;
    }

    public void setIndustryId(final Integer industryId) {
        this.industryId = industryId;
    }

    public void setIndustryName(final String industryName) {
        this.industryName = industryName;
    }

    public void setCompanyType(final String companyType) {
        this.companyType = companyType;
    }

    public void setWorkPlace(final String workPlace) {
        this.workPlace = workPlace;
    }

    public void setCompanyPhone(final String companyPhone) {
        this.companyPhone = companyPhone;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    /**
     * 负责人姓名
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 负责人职务
     */
    public void setCompanyJobName(final String companyJobName) {
        this.companyJobName = companyJobName;
    }

    /**
     * 会员职务
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanyListForMap)) return false;
        final CompanyListForMap other = (CompanyListForMap) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$industryId = this.getIndustryId();
        final Object other$industryId = other.getIndustryId();
        if (this$industryId == null ? other$industryId != null : !this$industryId.equals(other$industryId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$lng = this.getLng();
        final Object other$lng = other.getLng();
        if (this$lng == null ? other$lng != null : !this$lng.equals(other$lng)) return false;
        final Object this$lat = this.getLat();
        final Object other$lat = other.getLat();
        if (this$lat == null ? other$lat != null : !this$lat.equals(other$lat)) return false;
        final Object this$mainProduct = this.getMainProduct();
        final Object other$mainProduct = other.getMainProduct();
        if (this$mainProduct == null ? other$mainProduct != null : !this$mainProduct.equals(other$mainProduct)) return false;
        final Object this$industryName = this.getIndustryName();
        final Object other$industryName = other.getIndustryName();
        if (this$industryName == null ? other$industryName != null : !this$industryName.equals(other$industryName)) return false;
        final Object this$companyType = this.getCompanyType();
        final Object other$companyType = other.getCompanyType();
        if (this$companyType == null ? other$companyType != null : !this$companyType.equals(other$companyType)) return false;
        final Object this$workPlace = this.getWorkPlace();
        final Object other$workPlace = other.getWorkPlace();
        if (this$workPlace == null ? other$workPlace != null : !this$workPlace.equals(other$workPlace)) return false;
        final Object this$companyPhone = this.getCompanyPhone();
        final Object other$companyPhone = other.getCompanyPhone();
        if (this$companyPhone == null ? other$companyPhone != null : !this$companyPhone.equals(other$companyPhone)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyJobName = this.getCompanyJobName();
        final Object other$companyJobName = other.getCompanyJobName();
        if (this$companyJobName == null ? other$companyJobName != null : !this$companyJobName.equals(other$companyJobName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanyListForMap;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $industryId = this.getIndustryId();
        result = result * PRIME + ($industryId == null ? 43 : $industryId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $lng = this.getLng();
        result = result * PRIME + ($lng == null ? 43 : $lng.hashCode());
        final Object $lat = this.getLat();
        result = result * PRIME + ($lat == null ? 43 : $lat.hashCode());
        final Object $mainProduct = this.getMainProduct();
        result = result * PRIME + ($mainProduct == null ? 43 : $mainProduct.hashCode());
        final Object $industryName = this.getIndustryName();
        result = result * PRIME + ($industryName == null ? 43 : $industryName.hashCode());
        final Object $companyType = this.getCompanyType();
        result = result * PRIME + ($companyType == null ? 43 : $companyType.hashCode());
        final Object $workPlace = this.getWorkPlace();
        result = result * PRIME + ($workPlace == null ? 43 : $workPlace.hashCode());
        final Object $companyPhone = this.getCompanyPhone();
        result = result * PRIME + ($companyPhone == null ? 43 : $companyPhone.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyJobName = this.getCompanyJobName();
        result = result * PRIME + ($companyJobName == null ? 43 : $companyJobName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanyListForMap(id=" + this.getId() + ", memberId=" + this.getMemberId() + ", companyId=" + this.getCompanyId() + ", companyName=" + this.getCompanyName() + ", address=" + this.getAddress() + ", lng=" + this.getLng() + ", lat=" + this.getLat() + ", mainProduct=" + this.getMainProduct() + ", industryId=" + this.getIndustryId() + ", industryName=" + this.getIndustryName() + ", companyType=" + this.getCompanyType() + ", workPlace=" + this.getWorkPlace() + ", companyPhone=" + this.getCompanyPhone() + ", branchId=" + this.getBranchId() + ", branchName=" + this.getBranchName() + ", username=" + this.getUsername() + ", companyJobName=" + this.getCompanyJobName() + ", jobName=" + this.getJobName() + ")";
    }
}
