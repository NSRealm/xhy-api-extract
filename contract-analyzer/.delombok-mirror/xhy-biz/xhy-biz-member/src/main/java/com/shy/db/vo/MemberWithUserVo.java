package com.shy.db.vo;

import com.shy.common.annotation.Desensitization;
import com.shy.common.annotation.ReflectIgnore;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.db.entity.XhyUser;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/12/6
 */
public class MemberWithUserVo {
    @ReflectIgnore
    private Long memberId;
    @ReflectIgnore
    private Long companyId;
    private String jobName;
    private Integer memberType;
    private Date joinTime;
    private Date expireTime;
    private Date payedTo;
    private String note;
    private String committees;
    /**
     * 展现方式
     */
    private Integer showType;
    private String applyJob;
    private String referenceName;
    private String referenceMobile;
    private String applyScanResource;
    private String memberNo;
    private List<Integer> tagIds;
    private String userLabel;
    @ReflectIgnore
    private Integer sortOrder;
    private String companyType;
    private String logoPic;
    private String corpName;
    private String corpIdCard;
    private String corpMobile;
    private Date registerTime;
    private String registerFund;
    private String workPlace;
    private String companyPhone;
    private String industryTag;
    private String mainProduct;
    private String companyProduct;
    private String companyBrief;
    private String totalAssets;
    private String yearSale;
    private String yearTaxes;
    private String companyWebsite;
    private String wxPublicAccount;
    private String publicCharity;
    private String creditCode;
    private String listedCode;
    private String username;
    private String gender;
    private LocalDate birthday;
    private String nation;
    private String bornPlace;
    private String colleges;
    private String education;
    private String professional;
    private String politicGroup;
    private String socialDuty;
    private String idCard;
    private String interest;
    private String telephone;
    private String fax;
    private String email;
    private String address;
    private String zipCode;
    private String idCardPicFront;
    private String idCardPicBack;
    private String idPhoto;
    private String businessLicense;
    private String companyName;
    private String companyJob;
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String mobile;
    /**
     * 手机号码区号
     */
    private String mobileAreaCode;
    @ReflectIgnore
    private Long userId;
    @ReflectIgnore
    private Integer mobilePrivate;
    @ReflectIgnore
    private Integer isAdmin;
    @ReflectIgnore
    private Boolean modifyRead;
    @ReflectIgnore
    private Integer noticeTimes;
    @ReflectIgnore
    private List<XhyUser> users;
    @ReflectIgnore
    private Boolean login;
    @ReflectIgnore
    private String branchName;
    @ReflectIgnore
    private Long adminId;
    @ReflectIgnore
    private Integer branchId;
    private String adminName;
    private String business;
    private String nativePlace;
    @ReflectIgnore
    private BigDecimal fee;
    /**
     * 会员区域
     */
    private String memberRegionCode;

    public MemberWithUserVo() {
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public String getJobName() {
        return this.jobName;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public Date getJoinTime() {
        return this.joinTime;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    public Date getPayedTo() {
        return this.payedTo;
    }

    public String getNote() {
        return this.note;
    }

    public String getCommittees() {
        return this.committees;
    }

    /**
     * 展现方式
     */
    public Integer getShowType() {
        return this.showType;
    }

    public String getApplyJob() {
        return this.applyJob;
    }

    public String getReferenceName() {
        return this.referenceName;
    }

    public String getReferenceMobile() {
        return this.referenceMobile;
    }

    public String getApplyScanResource() {
        return this.applyScanResource;
    }

    public String getMemberNo() {
        return this.memberNo;
    }

    public List<Integer> getTagIds() {
        return this.tagIds;
    }

    public String getUserLabel() {
        return this.userLabel;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public String getCompanyType() {
        return this.companyType;
    }

    public String getLogoPic() {
        return this.logoPic;
    }

    public String getCorpName() {
        return this.corpName;
    }

    public String getCorpIdCard() {
        return this.corpIdCard;
    }

    public String getCorpMobile() {
        return this.corpMobile;
    }

    public Date getRegisterTime() {
        return this.registerTime;
    }

    public String getRegisterFund() {
        return this.registerFund;
    }

    public String getWorkPlace() {
        return this.workPlace;
    }

    public String getCompanyPhone() {
        return this.companyPhone;
    }

    public String getIndustryTag() {
        return this.industryTag;
    }

    public String getMainProduct() {
        return this.mainProduct;
    }

    public String getCompanyProduct() {
        return this.companyProduct;
    }

    public String getCompanyBrief() {
        return this.companyBrief;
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

    public String getCompanyWebsite() {
        return this.companyWebsite;
    }

    public String getWxPublicAccount() {
        return this.wxPublicAccount;
    }

    public String getPublicCharity() {
        return this.publicCharity;
    }

    public String getCreditCode() {
        return this.creditCode;
    }

    public String getListedCode() {
        return this.listedCode;
    }

    public String getUsername() {
        return this.username;
    }

    public String getGender() {
        return this.gender;
    }

    public LocalDate getBirthday() {
        return this.birthday;
    }

    public String getNation() {
        return this.nation;
    }

    public String getBornPlace() {
        return this.bornPlace;
    }

    public String getColleges() {
        return this.colleges;
    }

    public String getEducation() {
        return this.education;
    }

    public String getProfessional() {
        return this.professional;
    }

    public String getPoliticGroup() {
        return this.politicGroup;
    }

    public String getSocialDuty() {
        return this.socialDuty;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public String getInterest() {
        return this.interest;
    }

    public String getTelephone() {
        return this.telephone;
    }

    public String getFax() {
        return this.fax;
    }

    public String getEmail() {
        return this.email;
    }

    public String getAddress() {
        return this.address;
    }

    public String getZipCode() {
        return this.zipCode;
    }

    public String getIdCardPicFront() {
        return this.idCardPicFront;
    }

    public String getIdCardPicBack() {
        return this.idCardPicBack;
    }

    public String getIdPhoto() {
        return this.idPhoto;
    }

    public String getBusinessLicense() {
        return this.businessLicense;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getMobile() {
        return this.mobile;
    }

    /**
     * 手机号码区号
     */
    public String getMobileAreaCode() {
        return this.mobileAreaCode;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getMobilePrivate() {
        return this.mobilePrivate;
    }

    public Integer getIsAdmin() {
        return this.isAdmin;
    }

    public Boolean getModifyRead() {
        return this.modifyRead;
    }

    public Integer getNoticeTimes() {
        return this.noticeTimes;
    }

    public List<XhyUser> getUsers() {
        return this.users;
    }

    public Boolean getLogin() {
        return this.login;
    }

    public String getBranchName() {
        return this.branchName;
    }

    public Long getAdminId() {
        return this.adminId;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public String getAdminName() {
        return this.adminName;
    }

    public String getBusiness() {
        return this.business;
    }

    public String getNativePlace() {
        return this.nativePlace;
    }

    public BigDecimal getFee() {
        return this.fee;
    }

    /**
     * 会员区域
     */
    public String getMemberRegionCode() {
        return this.memberRegionCode;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setJoinTime(final Date joinTime) {
        this.joinTime = joinTime;
    }

    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    public void setPayedTo(final Date payedTo) {
        this.payedTo = payedTo;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setCommittees(final String committees) {
        this.committees = committees;
    }

    /**
     * 展现方式
     */
    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    public void setApplyJob(final String applyJob) {
        this.applyJob = applyJob;
    }

    public void setReferenceName(final String referenceName) {
        this.referenceName = referenceName;
    }

    public void setReferenceMobile(final String referenceMobile) {
        this.referenceMobile = referenceMobile;
    }

    public void setApplyScanResource(final String applyScanResource) {
        this.applyScanResource = applyScanResource;
    }

    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    public void setTagIds(final List<Integer> tagIds) {
        this.tagIds = tagIds;
    }

    public void setUserLabel(final String userLabel) {
        this.userLabel = userLabel;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setCompanyType(final String companyType) {
        this.companyType = companyType;
    }

    public void setLogoPic(final String logoPic) {
        this.logoPic = logoPic;
    }

    public void setCorpName(final String corpName) {
        this.corpName = corpName;
    }

    public void setCorpIdCard(final String corpIdCard) {
        this.corpIdCard = corpIdCard;
    }

    public void setCorpMobile(final String corpMobile) {
        this.corpMobile = corpMobile;
    }

    public void setRegisterTime(final Date registerTime) {
        this.registerTime = registerTime;
    }

    public void setRegisterFund(final String registerFund) {
        this.registerFund = registerFund;
    }

    public void setWorkPlace(final String workPlace) {
        this.workPlace = workPlace;
    }

    public void setCompanyPhone(final String companyPhone) {
        this.companyPhone = companyPhone;
    }

    public void setIndustryTag(final String industryTag) {
        this.industryTag = industryTag;
    }

    public void setMainProduct(final String mainProduct) {
        this.mainProduct = mainProduct;
    }

    public void setCompanyProduct(final String companyProduct) {
        this.companyProduct = companyProduct;
    }

    public void setCompanyBrief(final String companyBrief) {
        this.companyBrief = companyBrief;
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

    public void setCompanyWebsite(final String companyWebsite) {
        this.companyWebsite = companyWebsite;
    }

    public void setWxPublicAccount(final String wxPublicAccount) {
        this.wxPublicAccount = wxPublicAccount;
    }

    public void setPublicCharity(final String publicCharity) {
        this.publicCharity = publicCharity;
    }

    public void setCreditCode(final String creditCode) {
        this.creditCode = creditCode;
    }

    public void setListedCode(final String listedCode) {
        this.listedCode = listedCode;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setGender(final String gender) {
        this.gender = gender;
    }

    public void setBirthday(final LocalDate birthday) {
        this.birthday = birthday;
    }

    public void setNation(final String nation) {
        this.nation = nation;
    }

    public void setBornPlace(final String bornPlace) {
        this.bornPlace = bornPlace;
    }

    public void setColleges(final String colleges) {
        this.colleges = colleges;
    }

    public void setEducation(final String education) {
        this.education = education;
    }

    public void setProfessional(final String professional) {
        this.professional = professional;
    }

    public void setPoliticGroup(final String politicGroup) {
        this.politicGroup = politicGroup;
    }

    public void setSocialDuty(final String socialDuty) {
        this.socialDuty = socialDuty;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    public void setInterest(final String interest) {
        this.interest = interest;
    }

    public void setTelephone(final String telephone) {
        this.telephone = telephone;
    }

    public void setFax(final String fax) {
        this.fax = fax;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setAddress(final String address) {
        this.address = address;
    }

    public void setZipCode(final String zipCode) {
        this.zipCode = zipCode;
    }

    public void setIdCardPicFront(final String idCardPicFront) {
        this.idCardPicFront = idCardPicFront;
    }

    public void setIdCardPicBack(final String idCardPicBack) {
        this.idCardPicBack = idCardPicBack;
    }

    public void setIdPhoto(final String idPhoto) {
        this.idPhoto = idPhoto;
    }

    public void setBusinessLicense(final String businessLicense) {
        this.businessLicense = businessLicense;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 手机号码区号
     */
    public void setMobileAreaCode(final String mobileAreaCode) {
        this.mobileAreaCode = mobileAreaCode;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMobilePrivate(final Integer mobilePrivate) {
        this.mobilePrivate = mobilePrivate;
    }

    public void setIsAdmin(final Integer isAdmin) {
        this.isAdmin = isAdmin;
    }

    public void setModifyRead(final Boolean modifyRead) {
        this.modifyRead = modifyRead;
    }

    public void setNoticeTimes(final Integer noticeTimes) {
        this.noticeTimes = noticeTimes;
    }

    public void setUsers(final List<XhyUser> users) {
        this.users = users;
    }

    public void setLogin(final Boolean login) {
        this.login = login;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setAdminName(final String adminName) {
        this.adminName = adminName;
    }

    public void setBusiness(final String business) {
        this.business = business;
    }

    public void setNativePlace(final String nativePlace) {
        this.nativePlace = nativePlace;
    }

    public void setFee(final BigDecimal fee) {
        this.fee = fee;
    }

    /**
     * 会员区域
     */
    public void setMemberRegionCode(final String memberRegionCode) {
        this.memberRegionCode = memberRegionCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberWithUserVo)) return false;
        final MemberWithUserVo other = (MemberWithUserVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$mobilePrivate = this.getMobilePrivate();
        final Object other$mobilePrivate = other.getMobilePrivate();
        if (this$mobilePrivate == null ? other$mobilePrivate != null : !this$mobilePrivate.equals(other$mobilePrivate)) return false;
        final Object this$isAdmin = this.getIsAdmin();
        final Object other$isAdmin = other.getIsAdmin();
        if (this$isAdmin == null ? other$isAdmin != null : !this$isAdmin.equals(other$isAdmin)) return false;
        final Object this$modifyRead = this.getModifyRead();
        final Object other$modifyRead = other.getModifyRead();
        if (this$modifyRead == null ? other$modifyRead != null : !this$modifyRead.equals(other$modifyRead)) return false;
        final Object this$noticeTimes = this.getNoticeTimes();
        final Object other$noticeTimes = other.getNoticeTimes();
        if (this$noticeTimes == null ? other$noticeTimes != null : !this$noticeTimes.equals(other$noticeTimes)) return false;
        final Object this$login = this.getLogin();
        final Object other$login = other.getLogin();
        if (this$login == null ? other$login != null : !this$login.equals(other$login)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$joinTime = this.getJoinTime();
        final Object other$joinTime = other.getJoinTime();
        if (this$joinTime == null ? other$joinTime != null : !this$joinTime.equals(other$joinTime)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$payedTo = this.getPayedTo();
        final Object other$payedTo = other.getPayedTo();
        if (this$payedTo == null ? other$payedTo != null : !this$payedTo.equals(other$payedTo)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$committees = this.getCommittees();
        final Object other$committees = other.getCommittees();
        if (this$committees == null ? other$committees != null : !this$committees.equals(other$committees)) return false;
        final Object this$applyJob = this.getApplyJob();
        final Object other$applyJob = other.getApplyJob();
        if (this$applyJob == null ? other$applyJob != null : !this$applyJob.equals(other$applyJob)) return false;
        final Object this$referenceName = this.getReferenceName();
        final Object other$referenceName = other.getReferenceName();
        if (this$referenceName == null ? other$referenceName != null : !this$referenceName.equals(other$referenceName)) return false;
        final Object this$referenceMobile = this.getReferenceMobile();
        final Object other$referenceMobile = other.getReferenceMobile();
        if (this$referenceMobile == null ? other$referenceMobile != null : !this$referenceMobile.equals(other$referenceMobile)) return false;
        final Object this$applyScanResource = this.getApplyScanResource();
        final Object other$applyScanResource = other.getApplyScanResource();
        if (this$applyScanResource == null ? other$applyScanResource != null : !this$applyScanResource.equals(other$applyScanResource)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        final Object this$tagIds = this.getTagIds();
        final Object other$tagIds = other.getTagIds();
        if (this$tagIds == null ? other$tagIds != null : !this$tagIds.equals(other$tagIds)) return false;
        final Object this$userLabel = this.getUserLabel();
        final Object other$userLabel = other.getUserLabel();
        if (this$userLabel == null ? other$userLabel != null : !this$userLabel.equals(other$userLabel)) return false;
        final Object this$companyType = this.getCompanyType();
        final Object other$companyType = other.getCompanyType();
        if (this$companyType == null ? other$companyType != null : !this$companyType.equals(other$companyType)) return false;
        final Object this$logoPic = this.getLogoPic();
        final Object other$logoPic = other.getLogoPic();
        if (this$logoPic == null ? other$logoPic != null : !this$logoPic.equals(other$logoPic)) return false;
        final Object this$corpName = this.getCorpName();
        final Object other$corpName = other.getCorpName();
        if (this$corpName == null ? other$corpName != null : !this$corpName.equals(other$corpName)) return false;
        final Object this$corpIdCard = this.getCorpIdCard();
        final Object other$corpIdCard = other.getCorpIdCard();
        if (this$corpIdCard == null ? other$corpIdCard != null : !this$corpIdCard.equals(other$corpIdCard)) return false;
        final Object this$corpMobile = this.getCorpMobile();
        final Object other$corpMobile = other.getCorpMobile();
        if (this$corpMobile == null ? other$corpMobile != null : !this$corpMobile.equals(other$corpMobile)) return false;
        final Object this$registerTime = this.getRegisterTime();
        final Object other$registerTime = other.getRegisterTime();
        if (this$registerTime == null ? other$registerTime != null : !this$registerTime.equals(other$registerTime)) return false;
        final Object this$registerFund = this.getRegisterFund();
        final Object other$registerFund = other.getRegisterFund();
        if (this$registerFund == null ? other$registerFund != null : !this$registerFund.equals(other$registerFund)) return false;
        final Object this$workPlace = this.getWorkPlace();
        final Object other$workPlace = other.getWorkPlace();
        if (this$workPlace == null ? other$workPlace != null : !this$workPlace.equals(other$workPlace)) return false;
        final Object this$companyPhone = this.getCompanyPhone();
        final Object other$companyPhone = other.getCompanyPhone();
        if (this$companyPhone == null ? other$companyPhone != null : !this$companyPhone.equals(other$companyPhone)) return false;
        final Object this$industryTag = this.getIndustryTag();
        final Object other$industryTag = other.getIndustryTag();
        if (this$industryTag == null ? other$industryTag != null : !this$industryTag.equals(other$industryTag)) return false;
        final Object this$mainProduct = this.getMainProduct();
        final Object other$mainProduct = other.getMainProduct();
        if (this$mainProduct == null ? other$mainProduct != null : !this$mainProduct.equals(other$mainProduct)) return false;
        final Object this$companyProduct = this.getCompanyProduct();
        final Object other$companyProduct = other.getCompanyProduct();
        if (this$companyProduct == null ? other$companyProduct != null : !this$companyProduct.equals(other$companyProduct)) return false;
        final Object this$companyBrief = this.getCompanyBrief();
        final Object other$companyBrief = other.getCompanyBrief();
        if (this$companyBrief == null ? other$companyBrief != null : !this$companyBrief.equals(other$companyBrief)) return false;
        final Object this$totalAssets = this.getTotalAssets();
        final Object other$totalAssets = other.getTotalAssets();
        if (this$totalAssets == null ? other$totalAssets != null : !this$totalAssets.equals(other$totalAssets)) return false;
        final Object this$yearSale = this.getYearSale();
        final Object other$yearSale = other.getYearSale();
        if (this$yearSale == null ? other$yearSale != null : !this$yearSale.equals(other$yearSale)) return false;
        final Object this$yearTaxes = this.getYearTaxes();
        final Object other$yearTaxes = other.getYearTaxes();
        if (this$yearTaxes == null ? other$yearTaxes != null : !this$yearTaxes.equals(other$yearTaxes)) return false;
        final Object this$companyWebsite = this.getCompanyWebsite();
        final Object other$companyWebsite = other.getCompanyWebsite();
        if (this$companyWebsite == null ? other$companyWebsite != null : !this$companyWebsite.equals(other$companyWebsite)) return false;
        final Object this$wxPublicAccount = this.getWxPublicAccount();
        final Object other$wxPublicAccount = other.getWxPublicAccount();
        if (this$wxPublicAccount == null ? other$wxPublicAccount != null : !this$wxPublicAccount.equals(other$wxPublicAccount)) return false;
        final Object this$publicCharity = this.getPublicCharity();
        final Object other$publicCharity = other.getPublicCharity();
        if (this$publicCharity == null ? other$publicCharity != null : !this$publicCharity.equals(other$publicCharity)) return false;
        final Object this$creditCode = this.getCreditCode();
        final Object other$creditCode = other.getCreditCode();
        if (this$creditCode == null ? other$creditCode != null : !this$creditCode.equals(other$creditCode)) return false;
        final Object this$listedCode = this.getListedCode();
        final Object other$listedCode = other.getListedCode();
        if (this$listedCode == null ? other$listedCode != null : !this$listedCode.equals(other$listedCode)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$birthday = this.getBirthday();
        final Object other$birthday = other.getBirthday();
        if (this$birthday == null ? other$birthday != null : !this$birthday.equals(other$birthday)) return false;
        final Object this$nation = this.getNation();
        final Object other$nation = other.getNation();
        if (this$nation == null ? other$nation != null : !this$nation.equals(other$nation)) return false;
        final Object this$bornPlace = this.getBornPlace();
        final Object other$bornPlace = other.getBornPlace();
        if (this$bornPlace == null ? other$bornPlace != null : !this$bornPlace.equals(other$bornPlace)) return false;
        final Object this$colleges = this.getColleges();
        final Object other$colleges = other.getColleges();
        if (this$colleges == null ? other$colleges != null : !this$colleges.equals(other$colleges)) return false;
        final Object this$education = this.getEducation();
        final Object other$education = other.getEducation();
        if (this$education == null ? other$education != null : !this$education.equals(other$education)) return false;
        final Object this$professional = this.getProfessional();
        final Object other$professional = other.getProfessional();
        if (this$professional == null ? other$professional != null : !this$professional.equals(other$professional)) return false;
        final Object this$politicGroup = this.getPoliticGroup();
        final Object other$politicGroup = other.getPoliticGroup();
        if (this$politicGroup == null ? other$politicGroup != null : !this$politicGroup.equals(other$politicGroup)) return false;
        final Object this$socialDuty = this.getSocialDuty();
        final Object other$socialDuty = other.getSocialDuty();
        if (this$socialDuty == null ? other$socialDuty != null : !this$socialDuty.equals(other$socialDuty)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$interest = this.getInterest();
        final Object other$interest = other.getInterest();
        if (this$interest == null ? other$interest != null : !this$interest.equals(other$interest)) return false;
        final Object this$telephone = this.getTelephone();
        final Object other$telephone = other.getTelephone();
        if (this$telephone == null ? other$telephone != null : !this$telephone.equals(other$telephone)) return false;
        final Object this$fax = this.getFax();
        final Object other$fax = other.getFax();
        if (this$fax == null ? other$fax != null : !this$fax.equals(other$fax)) return false;
        final Object this$email = this.getEmail();
        final Object other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$zipCode = this.getZipCode();
        final Object other$zipCode = other.getZipCode();
        if (this$zipCode == null ? other$zipCode != null : !this$zipCode.equals(other$zipCode)) return false;
        final Object this$idCardPicFront = this.getIdCardPicFront();
        final Object other$idCardPicFront = other.getIdCardPicFront();
        if (this$idCardPicFront == null ? other$idCardPicFront != null : !this$idCardPicFront.equals(other$idCardPicFront)) return false;
        final Object this$idCardPicBack = this.getIdCardPicBack();
        final Object other$idCardPicBack = other.getIdCardPicBack();
        if (this$idCardPicBack == null ? other$idCardPicBack != null : !this$idCardPicBack.equals(other$idCardPicBack)) return false;
        final Object this$idPhoto = this.getIdPhoto();
        final Object other$idPhoto = other.getIdPhoto();
        if (this$idPhoto == null ? other$idPhoto != null : !this$idPhoto.equals(other$idPhoto)) return false;
        final Object this$businessLicense = this.getBusinessLicense();
        final Object other$businessLicense = other.getBusinessLicense();
        if (this$businessLicense == null ? other$businessLicense != null : !this$businessLicense.equals(other$businessLicense)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$mobileAreaCode = this.getMobileAreaCode();
        final Object other$mobileAreaCode = other.getMobileAreaCode();
        if (this$mobileAreaCode == null ? other$mobileAreaCode != null : !this$mobileAreaCode.equals(other$mobileAreaCode)) return false;
        final Object this$users = this.getUsers();
        final Object other$users = other.getUsers();
        if (this$users == null ? other$users != null : !this$users.equals(other$users)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$adminName = this.getAdminName();
        final Object other$adminName = other.getAdminName();
        if (this$adminName == null ? other$adminName != null : !this$adminName.equals(other$adminName)) return false;
        final Object this$business = this.getBusiness();
        final Object other$business = other.getBusiness();
        if (this$business == null ? other$business != null : !this$business.equals(other$business)) return false;
        final Object this$nativePlace = this.getNativePlace();
        final Object other$nativePlace = other.getNativePlace();
        if (this$nativePlace == null ? other$nativePlace != null : !this$nativePlace.equals(other$nativePlace)) return false;
        final Object this$fee = this.getFee();
        final Object other$fee = other.getFee();
        if (this$fee == null ? other$fee != null : !this$fee.equals(other$fee)) return false;
        final Object this$memberRegionCode = this.getMemberRegionCode();
        final Object other$memberRegionCode = other.getMemberRegionCode();
        if (this$memberRegionCode == null ? other$memberRegionCode != null : !this$memberRegionCode.equals(other$memberRegionCode)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberWithUserVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $mobilePrivate = this.getMobilePrivate();
        result = result * PRIME + ($mobilePrivate == null ? 43 : $mobilePrivate.hashCode());
        final Object $isAdmin = this.getIsAdmin();
        result = result * PRIME + ($isAdmin == null ? 43 : $isAdmin.hashCode());
        final Object $modifyRead = this.getModifyRead();
        result = result * PRIME + ($modifyRead == null ? 43 : $modifyRead.hashCode());
        final Object $noticeTimes = this.getNoticeTimes();
        result = result * PRIME + ($noticeTimes == null ? 43 : $noticeTimes.hashCode());
        final Object $login = this.getLogin();
        result = result * PRIME + ($login == null ? 43 : $login.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $joinTime = this.getJoinTime();
        result = result * PRIME + ($joinTime == null ? 43 : $joinTime.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $payedTo = this.getPayedTo();
        result = result * PRIME + ($payedTo == null ? 43 : $payedTo.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $committees = this.getCommittees();
        result = result * PRIME + ($committees == null ? 43 : $committees.hashCode());
        final Object $applyJob = this.getApplyJob();
        result = result * PRIME + ($applyJob == null ? 43 : $applyJob.hashCode());
        final Object $referenceName = this.getReferenceName();
        result = result * PRIME + ($referenceName == null ? 43 : $referenceName.hashCode());
        final Object $referenceMobile = this.getReferenceMobile();
        result = result * PRIME + ($referenceMobile == null ? 43 : $referenceMobile.hashCode());
        final Object $applyScanResource = this.getApplyScanResource();
        result = result * PRIME + ($applyScanResource == null ? 43 : $applyScanResource.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        final Object $tagIds = this.getTagIds();
        result = result * PRIME + ($tagIds == null ? 43 : $tagIds.hashCode());
        final Object $userLabel = this.getUserLabel();
        result = result * PRIME + ($userLabel == null ? 43 : $userLabel.hashCode());
        final Object $companyType = this.getCompanyType();
        result = result * PRIME + ($companyType == null ? 43 : $companyType.hashCode());
        final Object $logoPic = this.getLogoPic();
        result = result * PRIME + ($logoPic == null ? 43 : $logoPic.hashCode());
        final Object $corpName = this.getCorpName();
        result = result * PRIME + ($corpName == null ? 43 : $corpName.hashCode());
        final Object $corpIdCard = this.getCorpIdCard();
        result = result * PRIME + ($corpIdCard == null ? 43 : $corpIdCard.hashCode());
        final Object $corpMobile = this.getCorpMobile();
        result = result * PRIME + ($corpMobile == null ? 43 : $corpMobile.hashCode());
        final Object $registerTime = this.getRegisterTime();
        result = result * PRIME + ($registerTime == null ? 43 : $registerTime.hashCode());
        final Object $registerFund = this.getRegisterFund();
        result = result * PRIME + ($registerFund == null ? 43 : $registerFund.hashCode());
        final Object $workPlace = this.getWorkPlace();
        result = result * PRIME + ($workPlace == null ? 43 : $workPlace.hashCode());
        final Object $companyPhone = this.getCompanyPhone();
        result = result * PRIME + ($companyPhone == null ? 43 : $companyPhone.hashCode());
        final Object $industryTag = this.getIndustryTag();
        result = result * PRIME + ($industryTag == null ? 43 : $industryTag.hashCode());
        final Object $mainProduct = this.getMainProduct();
        result = result * PRIME + ($mainProduct == null ? 43 : $mainProduct.hashCode());
        final Object $companyProduct = this.getCompanyProduct();
        result = result * PRIME + ($companyProduct == null ? 43 : $companyProduct.hashCode());
        final Object $companyBrief = this.getCompanyBrief();
        result = result * PRIME + ($companyBrief == null ? 43 : $companyBrief.hashCode());
        final Object $totalAssets = this.getTotalAssets();
        result = result * PRIME + ($totalAssets == null ? 43 : $totalAssets.hashCode());
        final Object $yearSale = this.getYearSale();
        result = result * PRIME + ($yearSale == null ? 43 : $yearSale.hashCode());
        final Object $yearTaxes = this.getYearTaxes();
        result = result * PRIME + ($yearTaxes == null ? 43 : $yearTaxes.hashCode());
        final Object $companyWebsite = this.getCompanyWebsite();
        result = result * PRIME + ($companyWebsite == null ? 43 : $companyWebsite.hashCode());
        final Object $wxPublicAccount = this.getWxPublicAccount();
        result = result * PRIME + ($wxPublicAccount == null ? 43 : $wxPublicAccount.hashCode());
        final Object $publicCharity = this.getPublicCharity();
        result = result * PRIME + ($publicCharity == null ? 43 : $publicCharity.hashCode());
        final Object $creditCode = this.getCreditCode();
        result = result * PRIME + ($creditCode == null ? 43 : $creditCode.hashCode());
        final Object $listedCode = this.getListedCode();
        result = result * PRIME + ($listedCode == null ? 43 : $listedCode.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $birthday = this.getBirthday();
        result = result * PRIME + ($birthday == null ? 43 : $birthday.hashCode());
        final Object $nation = this.getNation();
        result = result * PRIME + ($nation == null ? 43 : $nation.hashCode());
        final Object $bornPlace = this.getBornPlace();
        result = result * PRIME + ($bornPlace == null ? 43 : $bornPlace.hashCode());
        final Object $colleges = this.getColleges();
        result = result * PRIME + ($colleges == null ? 43 : $colleges.hashCode());
        final Object $education = this.getEducation();
        result = result * PRIME + ($education == null ? 43 : $education.hashCode());
        final Object $professional = this.getProfessional();
        result = result * PRIME + ($professional == null ? 43 : $professional.hashCode());
        final Object $politicGroup = this.getPoliticGroup();
        result = result * PRIME + ($politicGroup == null ? 43 : $politicGroup.hashCode());
        final Object $socialDuty = this.getSocialDuty();
        result = result * PRIME + ($socialDuty == null ? 43 : $socialDuty.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $interest = this.getInterest();
        result = result * PRIME + ($interest == null ? 43 : $interest.hashCode());
        final Object $telephone = this.getTelephone();
        result = result * PRIME + ($telephone == null ? 43 : $telephone.hashCode());
        final Object $fax = this.getFax();
        result = result * PRIME + ($fax == null ? 43 : $fax.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $zipCode = this.getZipCode();
        result = result * PRIME + ($zipCode == null ? 43 : $zipCode.hashCode());
        final Object $idCardPicFront = this.getIdCardPicFront();
        result = result * PRIME + ($idCardPicFront == null ? 43 : $idCardPicFront.hashCode());
        final Object $idCardPicBack = this.getIdCardPicBack();
        result = result * PRIME + ($idCardPicBack == null ? 43 : $idCardPicBack.hashCode());
        final Object $idPhoto = this.getIdPhoto();
        result = result * PRIME + ($idPhoto == null ? 43 : $idPhoto.hashCode());
        final Object $businessLicense = this.getBusinessLicense();
        result = result * PRIME + ($businessLicense == null ? 43 : $businessLicense.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $mobileAreaCode = this.getMobileAreaCode();
        result = result * PRIME + ($mobileAreaCode == null ? 43 : $mobileAreaCode.hashCode());
        final Object $users = this.getUsers();
        result = result * PRIME + ($users == null ? 43 : $users.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $adminName = this.getAdminName();
        result = result * PRIME + ($adminName == null ? 43 : $adminName.hashCode());
        final Object $business = this.getBusiness();
        result = result * PRIME + ($business == null ? 43 : $business.hashCode());
        final Object $nativePlace = this.getNativePlace();
        result = result * PRIME + ($nativePlace == null ? 43 : $nativePlace.hashCode());
        final Object $fee = this.getFee();
        result = result * PRIME + ($fee == null ? 43 : $fee.hashCode());
        final Object $memberRegionCode = this.getMemberRegionCode();
        result = result * PRIME + ($memberRegionCode == null ? 43 : $memberRegionCode.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberWithUserVo(memberId=" + this.getMemberId() + ", companyId=" + this.getCompanyId() + ", jobName=" + this.getJobName() + ", memberType=" + this.getMemberType() + ", joinTime=" + this.getJoinTime() + ", expireTime=" + this.getExpireTime() + ", payedTo=" + this.getPayedTo() + ", note=" + this.getNote() + ", committees=" + this.getCommittees() + ", showType=" + this.getShowType() + ", applyJob=" + this.getApplyJob() + ", referenceName=" + this.getReferenceName() + ", referenceMobile=" + this.getReferenceMobile() + ", applyScanResource=" + this.getApplyScanResource() + ", memberNo=" + this.getMemberNo() + ", tagIds=" + this.getTagIds() + ", userLabel=" + this.getUserLabel() + ", sortOrder=" + this.getSortOrder() + ", companyType=" + this.getCompanyType() + ", logoPic=" + this.getLogoPic() + ", corpName=" + this.getCorpName() + ", corpIdCard=" + this.getCorpIdCard() + ", corpMobile=" + this.getCorpMobile() + ", registerTime=" + this.getRegisterTime() + ", registerFund=" + this.getRegisterFund() + ", workPlace=" + this.getWorkPlace() + ", companyPhone=" + this.getCompanyPhone() + ", industryTag=" + this.getIndustryTag() + ", mainProduct=" + this.getMainProduct() + ", companyProduct=" + this.getCompanyProduct() + ", companyBrief=" + this.getCompanyBrief() + ", totalAssets=" + this.getTotalAssets() + ", yearSale=" + this.getYearSale() + ", yearTaxes=" + this.getYearTaxes() + ", companyWebsite=" + this.getCompanyWebsite() + ", wxPublicAccount=" + this.getWxPublicAccount() + ", publicCharity=" + this.getPublicCharity() + ", creditCode=" + this.getCreditCode() + ", listedCode=" + this.getListedCode() + ", username=" + this.getUsername() + ", gender=" + this.getGender() + ", birthday=" + this.getBirthday() + ", nation=" + this.getNation() + ", bornPlace=" + this.getBornPlace() + ", colleges=" + this.getColleges() + ", education=" + this.getEducation() + ", professional=" + this.getProfessional() + ", politicGroup=" + this.getPoliticGroup() + ", socialDuty=" + this.getSocialDuty() + ", idCard=" + this.getIdCard() + ", interest=" + this.getInterest() + ", telephone=" + this.getTelephone() + ", fax=" + this.getFax() + ", email=" + this.getEmail() + ", address=" + this.getAddress() + ", zipCode=" + this.getZipCode() + ", idCardPicFront=" + this.getIdCardPicFront() + ", idCardPicBack=" + this.getIdCardPicBack() + ", idPhoto=" + this.getIdPhoto() + ", businessLicense=" + this.getBusinessLicense() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", mobile=" + this.getMobile() + ", mobileAreaCode=" + this.getMobileAreaCode() + ", userId=" + this.getUserId() + ", mobilePrivate=" + this.getMobilePrivate() + ", isAdmin=" + this.getIsAdmin() + ", modifyRead=" + this.getModifyRead() + ", noticeTimes=" + this.getNoticeTimes() + ", users=" + this.getUsers() + ", login=" + this.getLogin() + ", branchName=" + this.getBranchName() + ", adminId=" + this.getAdminId() + ", branchId=" + this.getBranchId() + ", adminName=" + this.getAdminName() + ", business=" + this.getBusiness() + ", nativePlace=" + this.getNativePlace() + ", fee=" + this.getFee() + ", memberRegionCode=" + this.getMemberRegionCode() + ")";
    }
}
