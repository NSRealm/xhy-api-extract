package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.PractitionerInfo;
import com.shy.common.itfc.FormAnswerTransfer;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Table(name = "`xhy_company`")
public class XhyCompany implements Serializable, FormAnswerTransfer {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`admin_id`")
    private Long adminId;
    @Column(name = "`password`")
    @JsonIgnore
    private String password;
    @Column(name = "`company_name`")
    private String companyName;
    @Column(name = "`company_phone`")
    private String companyPhone;
    @Column(name = "`company_type`")
    private String companyType;
    @Column(name = "`corp_id_card`")
    private String corpIdCard;
    @Column(name = "`corp_mobile`")
    private String corpMobile;
    @Column(name = "`corp_name`")
    private String corpName;
    @Column(name = "`register_time`")
    private Date registerTime;
    @Column(name = "`register_fund`")
    private String registerFund;
    @Column(name = "`credit_code`")
    private String creditCode;
    @Column(name = "`register_place`")
    private String registerPlace;
    @Column(name = "`work_place`")
    private String workPlace;
    @Column(name = "`region_code`")
    private String regionCode;
    @Column(name = "`lng`")
    private String lng;
    @Column(name = "`lat`")
    private String lat;
    @Column(name = "`trade`")
    private String trade;
    @Column(name = "`listed_code`")
    private String listedCode;
    @Column(name = "`main_product`")
    private String mainProduct;
    @Column(name = "`sale_place`")
    private String salePlace;
    @Column(name = "`invest_direction`")
    private String investDirection;
    @Column(name = "`invest_back`")
    private String investBack;
    @Column(name = "`total_assets`")
    private String totalAssets;
    @Column(name = "`year_sale`")
    private String yearSale;
    @Column(name = "`year_taxes`")
    private String yearTaxes;
    @Column(name = "`total_staff`")
    private String totalStaff;
    @Column(name = "`public_charity`")
    private String publicCharity;
    @Column(name = "`company_website`")
    private String companyWebsite;
    @Column(name = "`wx_public_account`")
    private String wxPublicAccount;
    @Column(name = "`business_license`")
    private String businessLicense;
    @Column(name = "`logo_pic`")
    private String logoPic;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String tagNames;
    @Transient
    private Long userId;
    @Transient
    private Float average;
    @Transient
    private String companyBrief;
    @Transient
    private String publicityMaterial;
    @Transient
    private String companyProduct;
    @Transient
    private Long memberId;
    @Transient
    private Map<String, String> companyExpandFieldValue;
    @Transient
    private List<FormFieldBo> fieldAnswers;
    @Transient
    private List<Integer> industryIds;
    @Transient
    private String jobName;
    @Transient
    private List<PractitionerInfo> practitionerInfos;
    @Transient
    private Integer rowIndex;
    private static final long serialVersionUID = 1L;

    public Map<String, String> getCompanyExpandFieldValue() {
        if (companyExpandFieldValue != null) {
            return companyExpandFieldValue;
        }
        return transferToExtValues();
    }

    public XhyCompany() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getAdminId() {
        return this.adminId;
    }

    public String getPassword() {
        return this.password;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyPhone() {
        return this.companyPhone;
    }

    public String getCompanyType() {
        return this.companyType;
    }

    public String getCorpIdCard() {
        return this.corpIdCard;
    }

    public String getCorpMobile() {
        return this.corpMobile;
    }

    public String getCorpName() {
        return this.corpName;
    }

    public Date getRegisterTime() {
        return this.registerTime;
    }

    public String getRegisterFund() {
        return this.registerFund;
    }

    public String getCreditCode() {
        return this.creditCode;
    }

    public String getRegisterPlace() {
        return this.registerPlace;
    }

    public String getWorkPlace() {
        return this.workPlace;
    }

    public String getRegionCode() {
        return this.regionCode;
    }

    public String getLng() {
        return this.lng;
    }

    public String getLat() {
        return this.lat;
    }

    public String getTrade() {
        return this.trade;
    }

    public String getListedCode() {
        return this.listedCode;
    }

    public String getMainProduct() {
        return this.mainProduct;
    }

    public String getSalePlace() {
        return this.salePlace;
    }

    public String getInvestDirection() {
        return this.investDirection;
    }

    public String getInvestBack() {
        return this.investBack;
    }

    public String getTotalAssets() {
        return this.totalAssets;
    }

    public String getYearSale() {
        return this.yearSale;
    }

    public String getYearTaxes() {
        return this.yearTaxes;
    }

    public String getTotalStaff() {
        return this.totalStaff;
    }

    public String getPublicCharity() {
        return this.publicCharity;
    }

    public String getCompanyWebsite() {
        return this.companyWebsite;
    }

    public String getWxPublicAccount() {
        return this.wxPublicAccount;
    }

    public String getBusinessLicense() {
        return this.businessLicense;
    }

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

    public Long getUserId() {
        return this.userId;
    }

    public Float getAverage() {
        return this.average;
    }

    public String getCompanyBrief() {
        return this.companyBrief;
    }

    public String getPublicityMaterial() {
        return this.publicityMaterial;
    }

    public String getCompanyProduct() {
        return this.companyProduct;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public List<FormFieldBo> getFieldAnswers() {
        return this.fieldAnswers;
    }

    public List<Integer> getIndustryIds() {
        return this.industryIds;
    }

    public String getJobName() {
        return this.jobName;
    }

    public List<PractitionerInfo> getPractitionerInfos() {
        return this.practitionerInfos;
    }

    public Integer getRowIndex() {
        return this.rowIndex;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    @JsonIgnore
    public void setPassword(final String password) {
        this.password = password;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyPhone(final String companyPhone) {
        this.companyPhone = companyPhone;
    }

    public void setCompanyType(final String companyType) {
        this.companyType = companyType;
    }

    public void setCorpIdCard(final String corpIdCard) {
        this.corpIdCard = corpIdCard;
    }

    public void setCorpMobile(final String corpMobile) {
        this.corpMobile = corpMobile;
    }

    public void setCorpName(final String corpName) {
        this.corpName = corpName;
    }

    public void setRegisterTime(final Date registerTime) {
        this.registerTime = registerTime;
    }

    public void setRegisterFund(final String registerFund) {
        this.registerFund = registerFund;
    }

    public void setCreditCode(final String creditCode) {
        this.creditCode = creditCode;
    }

    public void setRegisterPlace(final String registerPlace) {
        this.registerPlace = registerPlace;
    }

    public void setWorkPlace(final String workPlace) {
        this.workPlace = workPlace;
    }

    public void setRegionCode(final String regionCode) {
        this.regionCode = regionCode;
    }

    public void setLng(final String lng) {
        this.lng = lng;
    }

    public void setLat(final String lat) {
        this.lat = lat;
    }

    public void setTrade(final String trade) {
        this.trade = trade;
    }

    public void setListedCode(final String listedCode) {
        this.listedCode = listedCode;
    }

    public void setMainProduct(final String mainProduct) {
        this.mainProduct = mainProduct;
    }

    public void setSalePlace(final String salePlace) {
        this.salePlace = salePlace;
    }

    public void setInvestDirection(final String investDirection) {
        this.investDirection = investDirection;
    }

    public void setInvestBack(final String investBack) {
        this.investBack = investBack;
    }

    public void setTotalAssets(final String totalAssets) {
        this.totalAssets = totalAssets;
    }

    public void setYearSale(final String yearSale) {
        this.yearSale = yearSale;
    }

    public void setYearTaxes(final String yearTaxes) {
        this.yearTaxes = yearTaxes;
    }

    public void setTotalStaff(final String totalStaff) {
        this.totalStaff = totalStaff;
    }

    public void setPublicCharity(final String publicCharity) {
        this.publicCharity = publicCharity;
    }

    public void setCompanyWebsite(final String companyWebsite) {
        this.companyWebsite = companyWebsite;
    }

    public void setWxPublicAccount(final String wxPublicAccount) {
        this.wxPublicAccount = wxPublicAccount;
    }

    public void setBusinessLicense(final String businessLicense) {
        this.businessLicense = businessLicense;
    }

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

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setAverage(final Float average) {
        this.average = average;
    }

    public void setCompanyBrief(final String companyBrief) {
        this.companyBrief = companyBrief;
    }

    public void setPublicityMaterial(final String publicityMaterial) {
        this.publicityMaterial = publicityMaterial;
    }

    public void setCompanyProduct(final String companyProduct) {
        this.companyProduct = companyProduct;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setCompanyExpandFieldValue(final Map<String, String> companyExpandFieldValue) {
        this.companyExpandFieldValue = companyExpandFieldValue;
    }

    public void setFieldAnswers(final List<FormFieldBo> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    public void setIndustryIds(final List<Integer> industryIds) {
        this.industryIds = industryIds;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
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
        if (!(o instanceof XhyCompany)) return false;
        final XhyCompany other = (XhyCompany) o;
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
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$average = this.getAverage();
        final Object other$average = other.getAverage();
        if (this$average == null ? other$average != null : !this$average.equals(other$average)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$rowIndex = this.getRowIndex();
        final Object other$rowIndex = other.getRowIndex();
        if (this$rowIndex == null ? other$rowIndex != null : !this$rowIndex.equals(other$rowIndex)) return false;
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
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        final Object this$industryIds = this.getIndustryIds();
        final Object other$industryIds = other.getIndustryIds();
        if (this$industryIds == null ? other$industryIds != null : !this$industryIds.equals(other$industryIds)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$practitionerInfos = this.getPractitionerInfos();
        final Object other$practitionerInfos = other.getPractitionerInfos();
        if (this$practitionerInfos == null ? other$practitionerInfos != null : !this$practitionerInfos.equals(other$practitionerInfos)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyCompany;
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
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $average = this.getAverage();
        result = result * PRIME + ($average == null ? 43 : $average.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $rowIndex = this.getRowIndex();
        result = result * PRIME + ($rowIndex == null ? 43 : $rowIndex.hashCode());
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
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        final Object $industryIds = this.getIndustryIds();
        result = result * PRIME + ($industryIds == null ? 43 : $industryIds.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $practitionerInfos = this.getPractitionerInfos();
        result = result * PRIME + ($practitionerInfos == null ? 43 : $practitionerInfos.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyCompany(id=" + this.getId() + ", shId=" + this.getShId() + ", adminId=" + this.getAdminId() + ", password=" + this.getPassword() + ", companyName=" + this.getCompanyName() + ", companyPhone=" + this.getCompanyPhone() + ", companyType=" + this.getCompanyType() + ", corpIdCard=" + this.getCorpIdCard() + ", corpMobile=" + this.getCorpMobile() + ", corpName=" + this.getCorpName() + ", registerTime=" + this.getRegisterTime() + ", registerFund=" + this.getRegisterFund() + ", creditCode=" + this.getCreditCode() + ", registerPlace=" + this.getRegisterPlace() + ", workPlace=" + this.getWorkPlace() + ", regionCode=" + this.getRegionCode() + ", lng=" + this.getLng() + ", lat=" + this.getLat() + ", trade=" + this.getTrade() + ", listedCode=" + this.getListedCode() + ", mainProduct=" + this.getMainProduct() + ", salePlace=" + this.getSalePlace() + ", investDirection=" + this.getInvestDirection() + ", investBack=" + this.getInvestBack() + ", totalAssets=" + this.getTotalAssets() + ", yearSale=" + this.getYearSale() + ", yearTaxes=" + this.getYearTaxes() + ", totalStaff=" + this.getTotalStaff() + ", publicCharity=" + this.getPublicCharity() + ", companyWebsite=" + this.getCompanyWebsite() + ", wxPublicAccount=" + this.getWxPublicAccount() + ", businessLicense=" + this.getBusinessLicense() + ", logoPic=" + this.getLogoPic() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", tagNames=" + this.getTagNames() + ", userId=" + this.getUserId() + ", average=" + this.getAverage() + ", companyBrief=" + this.getCompanyBrief() + ", publicityMaterial=" + this.getPublicityMaterial() + ", companyProduct=" + this.getCompanyProduct() + ", memberId=" + this.getMemberId() + ", companyExpandFieldValue=" + this.getCompanyExpandFieldValue() + ", fieldAnswers=" + this.getFieldAnswers() + ", industryIds=" + this.getIndustryIds() + ", jobName=" + this.getJobName() + ", practitionerInfos=" + this.getPractitionerInfos() + ", rowIndex=" + this.getRowIndex() + ")";
    }
}
