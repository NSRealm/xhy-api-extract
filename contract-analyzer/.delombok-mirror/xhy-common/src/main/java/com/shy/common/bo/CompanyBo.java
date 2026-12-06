package com.shy.common.bo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class CompanyBo implements Serializable {
    private Long id;
    /**
     * 商会id
     */
    private Integer shId;
    /**
     * 单位密码
     */
    @JsonIgnore
    private String password;
    /**
     * 单位管理员id,user表主键id
     */
    private Long adminId;
    /**
     * 企业名称
     */
    private String companyName;
    /**
     * 单位电话
     */
    private String companyPhone;
    /**
     * 单位性质
     */
    private String companyType;
    /**
     * 法人身份证号
     */
    private String corpIdCard;
    /**
     * 法人电话
     */
    private String corpMobile;
    /**
     * 法人姓名
     */
    private String corpName;
    /**
     * 注册时间
     */
    private Date registerTime;
    /**
     * 注册资金
     */
    private String registerFund;
    /**
     * 统一社会信用代码
     */
    private String creditCode;
    /**
     * 注册地址
     */
    private String registerPlace;
    /**
     * 办公地址
     */
    private String workPlace;
    /**
     * 办公地行政编码
     */
    private String regionCode;
    /**
     * 公司经度
     */
    private String lng;
    /**
     * 公司维度
     */
    private String lat;
    /**
     * 所属行业
     */
    private String trade;
    /**
     * 上市代码
     */
    private String listedCode;
    /**
     * 主要产品
     */
    private String mainProduct;
    /**
     * 销售地区
     */
    private String salePlace;
    /**
     * 投资方向
     */
    private String investDirection;
    /**
     * 回乡投资
     */
    private String investBack;
    /**
     * 总资产额
     */
    private String totalAssets;
    /**
     * 年销售额
     */
    private String yearSale;
    /**
     * 年纳税额
     */
    private String yearTaxes;
    /**
     * 员工总数
     */
    private String totalStaff;
    /**
     * 公益事业
     */
    private String publicCharity;
    /**
     * 企业网址
     */
    private String companyWebsite;
    /**
     * 官方微信公众号
     */
    private String wxPublicAccount;
    /**
     * 营业执照图片
     */
    private String businessLicense;
    /**
     * 企业logo图片
     */
    private String logoPic;
    private Date createTime;
    private Date updateTime;
    private Boolean deleted;
    private String tagNames;
    private Float average;
    /**
     * 企业简介
     */
    private String companyBrief;
    /**
     * 企业宣传资料
     */
    private String publicityMaterial;
    /**
     * 公司产品介绍，用于名片
     */
    private String companyProduct;
    private Long memberId;
    private Map<String, String> companyExpandFieldValue;
    private List<Integer> industryIds;
    private String jobName;
    /**
     * 用于计算与当前坐标的距离
     */
    private BigDecimal distance;
    private static final long serialVersionUID = 1L;

    public CompanyBo() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 单位密码
     */
    public String getPassword() {
        return this.password;
    }

    /**
     * 单位管理员id,user表主键id
     */
    public Long getAdminId() {
        return this.adminId;
    }

    /**
     * 企业名称
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 单位电话
     */
    public String getCompanyPhone() {
        return this.companyPhone;
    }

    /**
     * 单位性质
     */
    public String getCompanyType() {
        return this.companyType;
    }

    /**
     * 法人身份证号
     */
    public String getCorpIdCard() {
        return this.corpIdCard;
    }

    /**
     * 法人电话
     */
    public String getCorpMobile() {
        return this.corpMobile;
    }

    /**
     * 法人姓名
     */
    public String getCorpName() {
        return this.corpName;
    }

    /**
     * 注册时间
     */
    public Date getRegisterTime() {
        return this.registerTime;
    }

    /**
     * 注册资金
     */
    public String getRegisterFund() {
        return this.registerFund;
    }

    /**
     * 统一社会信用代码
     */
    public String getCreditCode() {
        return this.creditCode;
    }

    /**
     * 注册地址
     */
    public String getRegisterPlace() {
        return this.registerPlace;
    }

    /**
     * 办公地址
     */
    public String getWorkPlace() {
        return this.workPlace;
    }

    /**
     * 办公地行政编码
     */
    public String getRegionCode() {
        return this.regionCode;
    }

    /**
     * 公司经度
     */
    public String getLng() {
        return this.lng;
    }

    /**
     * 公司维度
     */
    public String getLat() {
        return this.lat;
    }

    /**
     * 所属行业
     */
    public String getTrade() {
        return this.trade;
    }

    /**
     * 上市代码
     */
    public String getListedCode() {
        return this.listedCode;
    }

    /**
     * 主要产品
     */
    public String getMainProduct() {
        return this.mainProduct;
    }

    /**
     * 销售地区
     */
    public String getSalePlace() {
        return this.salePlace;
    }

    /**
     * 投资方向
     */
    public String getInvestDirection() {
        return this.investDirection;
    }

    /**
     * 回乡投资
     */
    public String getInvestBack() {
        return this.investBack;
    }

    /**
     * 总资产额
     */
    public String getTotalAssets() {
        return this.totalAssets;
    }

    /**
     * 年销售额
     */
    public String getYearSale() {
        return this.yearSale;
    }

    /**
     * 年纳税额
     */
    public String getYearTaxes() {
        return this.yearTaxes;
    }

    /**
     * 员工总数
     */
    public String getTotalStaff() {
        return this.totalStaff;
    }

    /**
     * 公益事业
     */
    public String getPublicCharity() {
        return this.publicCharity;
    }

    /**
     * 企业网址
     */
    public String getCompanyWebsite() {
        return this.companyWebsite;
    }

    /**
     * 官方微信公众号
     */
    public String getWxPublicAccount() {
        return this.wxPublicAccount;
    }

    /**
     * 营业执照图片
     */
    public String getBusinessLicense() {
        return this.businessLicense;
    }

    /**
     * 企业logo图片
     */
    public String getLogoPic() {
        return this.logoPic;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public String getTagNames() {
        return this.tagNames;
    }

    public Float getAverage() {
        return this.average;
    }

    /**
     * 企业简介
     */
    public String getCompanyBrief() {
        return this.companyBrief;
    }

    /**
     * 企业宣传资料
     */
    public String getPublicityMaterial() {
        return this.publicityMaterial;
    }

    /**
     * 公司产品介绍，用于名片
     */
    public String getCompanyProduct() {
        return this.companyProduct;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Map<String, String> getCompanyExpandFieldValue() {
        return this.companyExpandFieldValue;
    }

    public List<Integer> getIndustryIds() {
        return this.industryIds;
    }

    public String getJobName() {
        return this.jobName;
    }

    /**
     * 用于计算与当前坐标的距离
     */
    public BigDecimal getDistance() {
        return this.distance;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 单位密码
     */
    @JsonIgnore
    public void setPassword(final String password) {
        this.password = password;
    }

    /**
     * 单位管理员id,user表主键id
     */
    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    /**
     * 企业名称
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 单位电话
     */
    public void setCompanyPhone(final String companyPhone) {
        this.companyPhone = companyPhone;
    }

    /**
     * 单位性质
     */
    public void setCompanyType(final String companyType) {
        this.companyType = companyType;
    }

    /**
     * 法人身份证号
     */
    public void setCorpIdCard(final String corpIdCard) {
        this.corpIdCard = corpIdCard;
    }

    /**
     * 法人电话
     */
    public void setCorpMobile(final String corpMobile) {
        this.corpMobile = corpMobile;
    }

    /**
     * 法人姓名
     */
    public void setCorpName(final String corpName) {
        this.corpName = corpName;
    }

    /**
     * 注册时间
     */
    public void setRegisterTime(final Date registerTime) {
        this.registerTime = registerTime;
    }

    /**
     * 注册资金
     */
    public void setRegisterFund(final String registerFund) {
        this.registerFund = registerFund;
    }

    /**
     * 统一社会信用代码
     */
    public void setCreditCode(final String creditCode) {
        this.creditCode = creditCode;
    }

    /**
     * 注册地址
     */
    public void setRegisterPlace(final String registerPlace) {
        this.registerPlace = registerPlace;
    }

    /**
     * 办公地址
     */
    public void setWorkPlace(final String workPlace) {
        this.workPlace = workPlace;
    }

    /**
     * 办公地行政编码
     */
    public void setRegionCode(final String regionCode) {
        this.regionCode = regionCode;
    }

    /**
     * 公司经度
     */
    public void setLng(final String lng) {
        this.lng = lng;
    }

    /**
     * 公司维度
     */
    public void setLat(final String lat) {
        this.lat = lat;
    }

    /**
     * 所属行业
     */
    public void setTrade(final String trade) {
        this.trade = trade;
    }

    /**
     * 上市代码
     */
    public void setListedCode(final String listedCode) {
        this.listedCode = listedCode;
    }

    /**
     * 主要产品
     */
    public void setMainProduct(final String mainProduct) {
        this.mainProduct = mainProduct;
    }

    /**
     * 销售地区
     */
    public void setSalePlace(final String salePlace) {
        this.salePlace = salePlace;
    }

    /**
     * 投资方向
     */
    public void setInvestDirection(final String investDirection) {
        this.investDirection = investDirection;
    }

    /**
     * 回乡投资
     */
    public void setInvestBack(final String investBack) {
        this.investBack = investBack;
    }

    /**
     * 总资产额
     */
    public void setTotalAssets(final String totalAssets) {
        this.totalAssets = totalAssets;
    }

    /**
     * 年销售额
     */
    public void setYearSale(final String yearSale) {
        this.yearSale = yearSale;
    }

    /**
     * 年纳税额
     */
    public void setYearTaxes(final String yearTaxes) {
        this.yearTaxes = yearTaxes;
    }

    /**
     * 员工总数
     */
    public void setTotalStaff(final String totalStaff) {
        this.totalStaff = totalStaff;
    }

    /**
     * 公益事业
     */
    public void setPublicCharity(final String publicCharity) {
        this.publicCharity = publicCharity;
    }

    /**
     * 企业网址
     */
    public void setCompanyWebsite(final String companyWebsite) {
        this.companyWebsite = companyWebsite;
    }

    /**
     * 官方微信公众号
     */
    public void setWxPublicAccount(final String wxPublicAccount) {
        this.wxPublicAccount = wxPublicAccount;
    }

    /**
     * 营业执照图片
     */
    public void setBusinessLicense(final String businessLicense) {
        this.businessLicense = businessLicense;
    }

    /**
     * 企业logo图片
     */
    public void setLogoPic(final String logoPic) {
        this.logoPic = logoPic;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setTagNames(final String tagNames) {
        this.tagNames = tagNames;
    }

    public void setAverage(final Float average) {
        this.average = average;
    }

    /**
     * 企业简介
     */
    public void setCompanyBrief(final String companyBrief) {
        this.companyBrief = companyBrief;
    }

    /**
     * 企业宣传资料
     */
    public void setPublicityMaterial(final String publicityMaterial) {
        this.publicityMaterial = publicityMaterial;
    }

    /**
     * 公司产品介绍，用于名片
     */
    public void setCompanyProduct(final String companyProduct) {
        this.companyProduct = companyProduct;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setCompanyExpandFieldValue(final Map<String, String> companyExpandFieldValue) {
        this.companyExpandFieldValue = companyExpandFieldValue;
    }

    public void setIndustryIds(final List<Integer> industryIds) {
        this.industryIds = industryIds;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 用于计算与当前坐标的距离
     */
    public void setDistance(final BigDecimal distance) {
        this.distance = distance;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanyBo)) return false;
        final CompanyBo other = (CompanyBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$average = this.getAverage();
        final Object other$average = other.getAverage();
        if (this$average == null ? other$average != null : !this$average.equals(other$average)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$password = this.getPassword();
        final Object other$password = other.getPassword();
        if (this$password == null ? other$password != null : !this$password.equals(other$password)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyPhone = this.getCompanyPhone();
        final Object other$companyPhone = other.getCompanyPhone();
        if (this$companyPhone == null ? other$companyPhone != null : !this$companyPhone.equals(other$companyPhone)) return false;
        final Object this$companyType = this.getCompanyType();
        final Object other$companyType = other.getCompanyType();
        if (this$companyType == null ? other$companyType != null : !this$companyType.equals(other$companyType)) return false;
        final Object this$corpIdCard = this.getCorpIdCard();
        final Object other$corpIdCard = other.getCorpIdCard();
        if (this$corpIdCard == null ? other$corpIdCard != null : !this$corpIdCard.equals(other$corpIdCard)) return false;
        final Object this$corpMobile = this.getCorpMobile();
        final Object other$corpMobile = other.getCorpMobile();
        if (this$corpMobile == null ? other$corpMobile != null : !this$corpMobile.equals(other$corpMobile)) return false;
        final Object this$corpName = this.getCorpName();
        final Object other$corpName = other.getCorpName();
        if (this$corpName == null ? other$corpName != null : !this$corpName.equals(other$corpName)) return false;
        final Object this$registerTime = this.getRegisterTime();
        final Object other$registerTime = other.getRegisterTime();
        if (this$registerTime == null ? other$registerTime != null : !this$registerTime.equals(other$registerTime)) return false;
        final Object this$registerFund = this.getRegisterFund();
        final Object other$registerFund = other.getRegisterFund();
        if (this$registerFund == null ? other$registerFund != null : !this$registerFund.equals(other$registerFund)) return false;
        final Object this$creditCode = this.getCreditCode();
        final Object other$creditCode = other.getCreditCode();
        if (this$creditCode == null ? other$creditCode != null : !this$creditCode.equals(other$creditCode)) return false;
        final Object this$registerPlace = this.getRegisterPlace();
        final Object other$registerPlace = other.getRegisterPlace();
        if (this$registerPlace == null ? other$registerPlace != null : !this$registerPlace.equals(other$registerPlace)) return false;
        final Object this$workPlace = this.getWorkPlace();
        final Object other$workPlace = other.getWorkPlace();
        if (this$workPlace == null ? other$workPlace != null : !this$workPlace.equals(other$workPlace)) return false;
        final Object this$regionCode = this.getRegionCode();
        final Object other$regionCode = other.getRegionCode();
        if (this$regionCode == null ? other$regionCode != null : !this$regionCode.equals(other$regionCode)) return false;
        final Object this$lng = this.getLng();
        final Object other$lng = other.getLng();
        if (this$lng == null ? other$lng != null : !this$lng.equals(other$lng)) return false;
        final Object this$lat = this.getLat();
        final Object other$lat = other.getLat();
        if (this$lat == null ? other$lat != null : !this$lat.equals(other$lat)) return false;
        final Object this$trade = this.getTrade();
        final Object other$trade = other.getTrade();
        if (this$trade == null ? other$trade != null : !this$trade.equals(other$trade)) return false;
        final Object this$listedCode = this.getListedCode();
        final Object other$listedCode = other.getListedCode();
        if (this$listedCode == null ? other$listedCode != null : !this$listedCode.equals(other$listedCode)) return false;
        final Object this$mainProduct = this.getMainProduct();
        final Object other$mainProduct = other.getMainProduct();
        if (this$mainProduct == null ? other$mainProduct != null : !this$mainProduct.equals(other$mainProduct)) return false;
        final Object this$salePlace = this.getSalePlace();
        final Object other$salePlace = other.getSalePlace();
        if (this$salePlace == null ? other$salePlace != null : !this$salePlace.equals(other$salePlace)) return false;
        final Object this$investDirection = this.getInvestDirection();
        final Object other$investDirection = other.getInvestDirection();
        if (this$investDirection == null ? other$investDirection != null : !this$investDirection.equals(other$investDirection)) return false;
        final Object this$investBack = this.getInvestBack();
        final Object other$investBack = other.getInvestBack();
        if (this$investBack == null ? other$investBack != null : !this$investBack.equals(other$investBack)) return false;
        final Object this$totalAssets = this.getTotalAssets();
        final Object other$totalAssets = other.getTotalAssets();
        if (this$totalAssets == null ? other$totalAssets != null : !this$totalAssets.equals(other$totalAssets)) return false;
        final Object this$yearSale = this.getYearSale();
        final Object other$yearSale = other.getYearSale();
        if (this$yearSale == null ? other$yearSale != null : !this$yearSale.equals(other$yearSale)) return false;
        final Object this$yearTaxes = this.getYearTaxes();
        final Object other$yearTaxes = other.getYearTaxes();
        if (this$yearTaxes == null ? other$yearTaxes != null : !this$yearTaxes.equals(other$yearTaxes)) return false;
        final Object this$totalStaff = this.getTotalStaff();
        final Object other$totalStaff = other.getTotalStaff();
        if (this$totalStaff == null ? other$totalStaff != null : !this$totalStaff.equals(other$totalStaff)) return false;
        final Object this$publicCharity = this.getPublicCharity();
        final Object other$publicCharity = other.getPublicCharity();
        if (this$publicCharity == null ? other$publicCharity != null : !this$publicCharity.equals(other$publicCharity)) return false;
        final Object this$companyWebsite = this.getCompanyWebsite();
        final Object other$companyWebsite = other.getCompanyWebsite();
        if (this$companyWebsite == null ? other$companyWebsite != null : !this$companyWebsite.equals(other$companyWebsite)) return false;
        final Object this$wxPublicAccount = this.getWxPublicAccount();
        final Object other$wxPublicAccount = other.getWxPublicAccount();
        if (this$wxPublicAccount == null ? other$wxPublicAccount != null : !this$wxPublicAccount.equals(other$wxPublicAccount)) return false;
        final Object this$businessLicense = this.getBusinessLicense();
        final Object other$businessLicense = other.getBusinessLicense();
        if (this$businessLicense == null ? other$businessLicense != null : !this$businessLicense.equals(other$businessLicense)) return false;
        final Object this$logoPic = this.getLogoPic();
        final Object other$logoPic = other.getLogoPic();
        if (this$logoPic == null ? other$logoPic != null : !this$logoPic.equals(other$logoPic)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$tagNames = this.getTagNames();
        final Object other$tagNames = other.getTagNames();
        if (this$tagNames == null ? other$tagNames != null : !this$tagNames.equals(other$tagNames)) return false;
        final Object this$companyBrief = this.getCompanyBrief();
        final Object other$companyBrief = other.getCompanyBrief();
        if (this$companyBrief == null ? other$companyBrief != null : !this$companyBrief.equals(other$companyBrief)) return false;
        final Object this$publicityMaterial = this.getPublicityMaterial();
        final Object other$publicityMaterial = other.getPublicityMaterial();
        if (this$publicityMaterial == null ? other$publicityMaterial != null : !this$publicityMaterial.equals(other$publicityMaterial)) return false;
        final Object this$companyProduct = this.getCompanyProduct();
        final Object other$companyProduct = other.getCompanyProduct();
        if (this$companyProduct == null ? other$companyProduct != null : !this$companyProduct.equals(other$companyProduct)) return false;
        final Object this$companyExpandFieldValue = this.getCompanyExpandFieldValue();
        final Object other$companyExpandFieldValue = other.getCompanyExpandFieldValue();
        if (this$companyExpandFieldValue == null ? other$companyExpandFieldValue != null : !this$companyExpandFieldValue.equals(other$companyExpandFieldValue)) return false;
        final Object this$industryIds = this.getIndustryIds();
        final Object other$industryIds = other.getIndustryIds();
        if (this$industryIds == null ? other$industryIds != null : !this$industryIds.equals(other$industryIds)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$distance = this.getDistance();
        final Object other$distance = other.getDistance();
        if (this$distance == null ? other$distance != null : !this$distance.equals(other$distance)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanyBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $average = this.getAverage();
        result = result * PRIME + ($average == null ? 43 : $average.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $password = this.getPassword();
        result = result * PRIME + ($password == null ? 43 : $password.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyPhone = this.getCompanyPhone();
        result = result * PRIME + ($companyPhone == null ? 43 : $companyPhone.hashCode());
        final Object $companyType = this.getCompanyType();
        result = result * PRIME + ($companyType == null ? 43 : $companyType.hashCode());
        final Object $corpIdCard = this.getCorpIdCard();
        result = result * PRIME + ($corpIdCard == null ? 43 : $corpIdCard.hashCode());
        final Object $corpMobile = this.getCorpMobile();
        result = result * PRIME + ($corpMobile == null ? 43 : $corpMobile.hashCode());
        final Object $corpName = this.getCorpName();
        result = result * PRIME + ($corpName == null ? 43 : $corpName.hashCode());
        final Object $registerTime = this.getRegisterTime();
        result = result * PRIME + ($registerTime == null ? 43 : $registerTime.hashCode());
        final Object $registerFund = this.getRegisterFund();
        result = result * PRIME + ($registerFund == null ? 43 : $registerFund.hashCode());
        final Object $creditCode = this.getCreditCode();
        result = result * PRIME + ($creditCode == null ? 43 : $creditCode.hashCode());
        final Object $registerPlace = this.getRegisterPlace();
        result = result * PRIME + ($registerPlace == null ? 43 : $registerPlace.hashCode());
        final Object $workPlace = this.getWorkPlace();
        result = result * PRIME + ($workPlace == null ? 43 : $workPlace.hashCode());
        final Object $regionCode = this.getRegionCode();
        result = result * PRIME + ($regionCode == null ? 43 : $regionCode.hashCode());
        final Object $lng = this.getLng();
        result = result * PRIME + ($lng == null ? 43 : $lng.hashCode());
        final Object $lat = this.getLat();
        result = result * PRIME + ($lat == null ? 43 : $lat.hashCode());
        final Object $trade = this.getTrade();
        result = result * PRIME + ($trade == null ? 43 : $trade.hashCode());
        final Object $listedCode = this.getListedCode();
        result = result * PRIME + ($listedCode == null ? 43 : $listedCode.hashCode());
        final Object $mainProduct = this.getMainProduct();
        result = result * PRIME + ($mainProduct == null ? 43 : $mainProduct.hashCode());
        final Object $salePlace = this.getSalePlace();
        result = result * PRIME + ($salePlace == null ? 43 : $salePlace.hashCode());
        final Object $investDirection = this.getInvestDirection();
        result = result * PRIME + ($investDirection == null ? 43 : $investDirection.hashCode());
        final Object $investBack = this.getInvestBack();
        result = result * PRIME + ($investBack == null ? 43 : $investBack.hashCode());
        final Object $totalAssets = this.getTotalAssets();
        result = result * PRIME + ($totalAssets == null ? 43 : $totalAssets.hashCode());
        final Object $yearSale = this.getYearSale();
        result = result * PRIME + ($yearSale == null ? 43 : $yearSale.hashCode());
        final Object $yearTaxes = this.getYearTaxes();
        result = result * PRIME + ($yearTaxes == null ? 43 : $yearTaxes.hashCode());
        final Object $totalStaff = this.getTotalStaff();
        result = result * PRIME + ($totalStaff == null ? 43 : $totalStaff.hashCode());
        final Object $publicCharity = this.getPublicCharity();
        result = result * PRIME + ($publicCharity == null ? 43 : $publicCharity.hashCode());
        final Object $companyWebsite = this.getCompanyWebsite();
        result = result * PRIME + ($companyWebsite == null ? 43 : $companyWebsite.hashCode());
        final Object $wxPublicAccount = this.getWxPublicAccount();
        result = result * PRIME + ($wxPublicAccount == null ? 43 : $wxPublicAccount.hashCode());
        final Object $businessLicense = this.getBusinessLicense();
        result = result * PRIME + ($businessLicense == null ? 43 : $businessLicense.hashCode());
        final Object $logoPic = this.getLogoPic();
        result = result * PRIME + ($logoPic == null ? 43 : $logoPic.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $tagNames = this.getTagNames();
        result = result * PRIME + ($tagNames == null ? 43 : $tagNames.hashCode());
        final Object $companyBrief = this.getCompanyBrief();
        result = result * PRIME + ($companyBrief == null ? 43 : $companyBrief.hashCode());
        final Object $publicityMaterial = this.getPublicityMaterial();
        result = result * PRIME + ($publicityMaterial == null ? 43 : $publicityMaterial.hashCode());
        final Object $companyProduct = this.getCompanyProduct();
        result = result * PRIME + ($companyProduct == null ? 43 : $companyProduct.hashCode());
        final Object $companyExpandFieldValue = this.getCompanyExpandFieldValue();
        result = result * PRIME + ($companyExpandFieldValue == null ? 43 : $companyExpandFieldValue.hashCode());
        final Object $industryIds = this.getIndustryIds();
        result = result * PRIME + ($industryIds == null ? 43 : $industryIds.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $distance = this.getDistance();
        result = result * PRIME + ($distance == null ? 43 : $distance.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanyBo(id=" + this.getId() + ", shId=" + this.getShId() + ", password=" + this.getPassword() + ", adminId=" + this.getAdminId() + ", companyName=" + this.getCompanyName() + ", companyPhone=" + this.getCompanyPhone() + ", companyType=" + this.getCompanyType() + ", corpIdCard=" + this.getCorpIdCard() + ", corpMobile=" + this.getCorpMobile() + ", corpName=" + this.getCorpName() + ", registerTime=" + this.getRegisterTime() + ", registerFund=" + this.getRegisterFund() + ", creditCode=" + this.getCreditCode() + ", registerPlace=" + this.getRegisterPlace() + ", workPlace=" + this.getWorkPlace() + ", regionCode=" + this.getRegionCode() + ", lng=" + this.getLng() + ", lat=" + this.getLat() + ", trade=" + this.getTrade() + ", listedCode=" + this.getListedCode() + ", mainProduct=" + this.getMainProduct() + ", salePlace=" + this.getSalePlace() + ", investDirection=" + this.getInvestDirection() + ", investBack=" + this.getInvestBack() + ", totalAssets=" + this.getTotalAssets() + ", yearSale=" + this.getYearSale() + ", yearTaxes=" + this.getYearTaxes() + ", totalStaff=" + this.getTotalStaff() + ", publicCharity=" + this.getPublicCharity() + ", companyWebsite=" + this.getCompanyWebsite() + ", wxPublicAccount=" + this.getWxPublicAccount() + ", businessLicense=" + this.getBusinessLicense() + ", logoPic=" + this.getLogoPic() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", tagNames=" + this.getTagNames() + ", average=" + this.getAverage() + ", companyBrief=" + this.getCompanyBrief() + ", publicityMaterial=" + this.getPublicityMaterial() + ", companyProduct=" + this.getCompanyProduct() + ", memberId=" + this.getMemberId() + ", companyExpandFieldValue=" + this.getCompanyExpandFieldValue() + ", industryIds=" + this.getIndustryIds() + ", jobName=" + this.getJobName() + ", distance=" + this.getDistance() + ")";
    }
}
