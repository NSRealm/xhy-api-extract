package com.shy.common.dto.bizForm;

import com.shy.common.annotation.BizField;
import com.shy.common.annotation.Ignore;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.itfc.BizFormDtoToFieldAnswer;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @Description 表单-个人默认字段映射对象
 * @createTime 2024年06月21日 14:07:00
 */
public class UserFormDto implements BizFormDtoToFieldAnswer, TenantShIdBody {
    @Ignore
    private Integer shId;
    @Ignore
    private Long userId;
    /**
     * 指定单位：从单位的员工列表里直接加人时必传（按 id 绑定，不看填报的单位名称）。
     * 不传时仍按单位名称匹配（常规编辑，名称改了要重新判断换绑）。
     */
    @Ignore
    private Long companyId;
    @Ignore
    private Long memberId;
    @Ignore
    private Long delegateCompany;
    @Ignore
    private Boolean directCompanyRegister;
    @Ignore
    private Boolean isCompanyPre;
    @Ignore
    private Boolean authStatus;
    @Ignore
    private Integer contactTagId;
    @Ignore
    private Integer isLunarCalendar;
    private String username;
    private String mobile;
    private String companyName;
    private String companyJob;
    private String gender;
    private LocalDate birthday;
    private String nation;
    @BizField(BizField.BizType.REGION)
    private String nativeCode;
    @BizField(BizField.BizType.REGION)
    private String userRegion;
    private String education;
    private String politicGroup;
    private String idCard;
    private String nickname;
    private String socialDuty;
    private String interest;
    private String fax;
    private String telephone;
    private String email;
    private String zipCode;
    private String address;
    private String bornPlace;
    private String colleges;
    private String professional;
    private String wxNo;
    private String qq;
    private String idPhoto;
    private String idCardPicFront;
    private String idCardPicBack;
    private String degree;
    private Date graduateTime;
    private String specialStudy;
    private String onJob;
    private String specialWork;
    private String englishName;
    private String positionalTitles;
    private String ownAvatar;
    /**
     * 银行卡号
     */
    private String bankNo;
    /**
     * 开户行
     */
    private String bank;
    @Ignore
    private List<FormFieldBo> formAnswers;

    @Override
    public Boolean needAssemblePropertyAnswerMap() {
        return true;
    }

    public UserFormDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }

    /**
     * 指定单位：从单位的员工列表里直接加人时必传（按 id 绑定，不看填报的单位名称）。
     * 不传时仍按单位名称匹配（常规编辑，名称改了要重新判断换绑）。
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getDelegateCompany() {
        return this.delegateCompany;
    }

    public Boolean getDirectCompanyRegister() {
        return this.directCompanyRegister;
    }

    public Boolean getIsCompanyPre() {
        return this.isCompanyPre;
    }

    public Boolean getAuthStatus() {
        return this.authStatus;
    }

    public Integer getContactTagId() {
        return this.contactTagId;
    }

    public Integer getIsLunarCalendar() {
        return this.isLunarCalendar;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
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

    public String getNativeCode() {
        return this.nativeCode;
    }

    public String getUserRegion() {
        return this.userRegion;
    }

    public String getEducation() {
        return this.education;
    }

    public String getPoliticGroup() {
        return this.politicGroup;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public String getNickname() {
        return this.nickname;
    }

    public String getSocialDuty() {
        return this.socialDuty;
    }

    public String getInterest() {
        return this.interest;
    }

    public String getFax() {
        return this.fax;
    }

    public String getTelephone() {
        return this.telephone;
    }

    public String getEmail() {
        return this.email;
    }

    public String getZipCode() {
        return this.zipCode;
    }

    public String getAddress() {
        return this.address;
    }

    public String getBornPlace() {
        return this.bornPlace;
    }

    public String getColleges() {
        return this.colleges;
    }

    public String getProfessional() {
        return this.professional;
    }

    public String getWxNo() {
        return this.wxNo;
    }

    public String getQq() {
        return this.qq;
    }

    public String getIdPhoto() {
        return this.idPhoto;
    }

    public String getIdCardPicFront() {
        return this.idCardPicFront;
    }

    public String getIdCardPicBack() {
        return this.idCardPicBack;
    }

    public String getDegree() {
        return this.degree;
    }

    public Date getGraduateTime() {
        return this.graduateTime;
    }

    public String getSpecialStudy() {
        return this.specialStudy;
    }

    public String getOnJob() {
        return this.onJob;
    }

    public String getSpecialWork() {
        return this.specialWork;
    }

    public String getEnglishName() {
        return this.englishName;
    }

    public String getPositionalTitles() {
        return this.positionalTitles;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    /**
     * 银行卡号
     */
    public String getBankNo() {
        return this.bankNo;
    }

    /**
     * 开户行
     */
    public String getBank() {
        return this.bank;
    }

    public List<FormFieldBo> getFormAnswers() {
        return this.formAnswers;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 指定单位：从单位的员工列表里直接加人时必传（按 id 绑定，不看填报的单位名称）。
     * 不传时仍按单位名称匹配（常规编辑，名称改了要重新判断换绑）。
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setDelegateCompany(final Long delegateCompany) {
        this.delegateCompany = delegateCompany;
    }

    public void setDirectCompanyRegister(final Boolean directCompanyRegister) {
        this.directCompanyRegister = directCompanyRegister;
    }

    public void setIsCompanyPre(final Boolean isCompanyPre) {
        this.isCompanyPre = isCompanyPre;
    }

    public void setAuthStatus(final Boolean authStatus) {
        this.authStatus = authStatus;
    }

    public void setContactTagId(final Integer contactTagId) {
        this.contactTagId = contactTagId;
    }

    public void setIsLunarCalendar(final Integer isLunarCalendar) {
        this.isLunarCalendar = isLunarCalendar;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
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

    public void setNativeCode(final String nativeCode) {
        this.nativeCode = nativeCode;
    }

    public void setUserRegion(final String userRegion) {
        this.userRegion = userRegion;
    }

    public void setEducation(final String education) {
        this.education = education;
    }

    public void setPoliticGroup(final String politicGroup) {
        this.politicGroup = politicGroup;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    public void setNickname(final String nickname) {
        this.nickname = nickname;
    }

    public void setSocialDuty(final String socialDuty) {
        this.socialDuty = socialDuty;
    }

    public void setInterest(final String interest) {
        this.interest = interest;
    }

    public void setFax(final String fax) {
        this.fax = fax;
    }

    public void setTelephone(final String telephone) {
        this.telephone = telephone;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setZipCode(final String zipCode) {
        this.zipCode = zipCode;
    }

    public void setAddress(final String address) {
        this.address = address;
    }

    public void setBornPlace(final String bornPlace) {
        this.bornPlace = bornPlace;
    }

    public void setColleges(final String colleges) {
        this.colleges = colleges;
    }

    public void setProfessional(final String professional) {
        this.professional = professional;
    }

    public void setWxNo(final String wxNo) {
        this.wxNo = wxNo;
    }

    public void setQq(final String qq) {
        this.qq = qq;
    }

    public void setIdPhoto(final String idPhoto) {
        this.idPhoto = idPhoto;
    }

    public void setIdCardPicFront(final String idCardPicFront) {
        this.idCardPicFront = idCardPicFront;
    }

    public void setIdCardPicBack(final String idCardPicBack) {
        this.idCardPicBack = idCardPicBack;
    }

    public void setDegree(final String degree) {
        this.degree = degree;
    }

    public void setGraduateTime(final Date graduateTime) {
        this.graduateTime = graduateTime;
    }

    public void setSpecialStudy(final String specialStudy) {
        this.specialStudy = specialStudy;
    }

    public void setOnJob(final String onJob) {
        this.onJob = onJob;
    }

    public void setSpecialWork(final String specialWork) {
        this.specialWork = specialWork;
    }

    public void setEnglishName(final String englishName) {
        this.englishName = englishName;
    }

    public void setPositionalTitles(final String positionalTitles) {
        this.positionalTitles = positionalTitles;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    /**
     * 银行卡号
     */
    public void setBankNo(final String bankNo) {
        this.bankNo = bankNo;
    }

    /**
     * 开户行
     */
    public void setBank(final String bank) {
        this.bank = bank;
    }

    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserFormDto)) return false;
        final UserFormDto other = (UserFormDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$delegateCompany = this.getDelegateCompany();
        final Object other$delegateCompany = other.getDelegateCompany();
        if (this$delegateCompany == null ? other$delegateCompany != null : !this$delegateCompany.equals(other$delegateCompany)) return false;
        final Object this$directCompanyRegister = this.getDirectCompanyRegister();
        final Object other$directCompanyRegister = other.getDirectCompanyRegister();
        if (this$directCompanyRegister == null ? other$directCompanyRegister != null : !this$directCompanyRegister.equals(other$directCompanyRegister)) return false;
        final Object this$isCompanyPre = this.getIsCompanyPre();
        final Object other$isCompanyPre = other.getIsCompanyPre();
        if (this$isCompanyPre == null ? other$isCompanyPre != null : !this$isCompanyPre.equals(other$isCompanyPre)) return false;
        final Object this$authStatus = this.getAuthStatus();
        final Object other$authStatus = other.getAuthStatus();
        if (this$authStatus == null ? other$authStatus != null : !this$authStatus.equals(other$authStatus)) return false;
        final Object this$contactTagId = this.getContactTagId();
        final Object other$contactTagId = other.getContactTagId();
        if (this$contactTagId == null ? other$contactTagId != null : !this$contactTagId.equals(other$contactTagId)) return false;
        final Object this$isLunarCalendar = this.getIsLunarCalendar();
        final Object other$isLunarCalendar = other.getIsLunarCalendar();
        if (this$isLunarCalendar == null ? other$isLunarCalendar != null : !this$isLunarCalendar.equals(other$isLunarCalendar)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$birthday = this.getBirthday();
        final Object other$birthday = other.getBirthday();
        if (this$birthday == null ? other$birthday != null : !this$birthday.equals(other$birthday)) return false;
        final Object this$nation = this.getNation();
        final Object other$nation = other.getNation();
        if (this$nation == null ? other$nation != null : !this$nation.equals(other$nation)) return false;
        final Object this$nativeCode = this.getNativeCode();
        final Object other$nativeCode = other.getNativeCode();
        if (this$nativeCode == null ? other$nativeCode != null : !this$nativeCode.equals(other$nativeCode)) return false;
        final Object this$userRegion = this.getUserRegion();
        final Object other$userRegion = other.getUserRegion();
        if (this$userRegion == null ? other$userRegion != null : !this$userRegion.equals(other$userRegion)) return false;
        final Object this$education = this.getEducation();
        final Object other$education = other.getEducation();
        if (this$education == null ? other$education != null : !this$education.equals(other$education)) return false;
        final Object this$politicGroup = this.getPoliticGroup();
        final Object other$politicGroup = other.getPoliticGroup();
        if (this$politicGroup == null ? other$politicGroup != null : !this$politicGroup.equals(other$politicGroup)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$nickname = this.getNickname();
        final Object other$nickname = other.getNickname();
        if (this$nickname == null ? other$nickname != null : !this$nickname.equals(other$nickname)) return false;
        final Object this$socialDuty = this.getSocialDuty();
        final Object other$socialDuty = other.getSocialDuty();
        if (this$socialDuty == null ? other$socialDuty != null : !this$socialDuty.equals(other$socialDuty)) return false;
        final Object this$interest = this.getInterest();
        final Object other$interest = other.getInterest();
        if (this$interest == null ? other$interest != null : !this$interest.equals(other$interest)) return false;
        final Object this$fax = this.getFax();
        final Object other$fax = other.getFax();
        if (this$fax == null ? other$fax != null : !this$fax.equals(other$fax)) return false;
        final Object this$telephone = this.getTelephone();
        final Object other$telephone = other.getTelephone();
        if (this$telephone == null ? other$telephone != null : !this$telephone.equals(other$telephone)) return false;
        final Object this$email = this.getEmail();
        final Object other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
        final Object this$zipCode = this.getZipCode();
        final Object other$zipCode = other.getZipCode();
        if (this$zipCode == null ? other$zipCode != null : !this$zipCode.equals(other$zipCode)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$bornPlace = this.getBornPlace();
        final Object other$bornPlace = other.getBornPlace();
        if (this$bornPlace == null ? other$bornPlace != null : !this$bornPlace.equals(other$bornPlace)) return false;
        final Object this$colleges = this.getColleges();
        final Object other$colleges = other.getColleges();
        if (this$colleges == null ? other$colleges != null : !this$colleges.equals(other$colleges)) return false;
        final Object this$professional = this.getProfessional();
        final Object other$professional = other.getProfessional();
        if (this$professional == null ? other$professional != null : !this$professional.equals(other$professional)) return false;
        final Object this$wxNo = this.getWxNo();
        final Object other$wxNo = other.getWxNo();
        if (this$wxNo == null ? other$wxNo != null : !this$wxNo.equals(other$wxNo)) return false;
        final Object this$qq = this.getQq();
        final Object other$qq = other.getQq();
        if (this$qq == null ? other$qq != null : !this$qq.equals(other$qq)) return false;
        final Object this$idPhoto = this.getIdPhoto();
        final Object other$idPhoto = other.getIdPhoto();
        if (this$idPhoto == null ? other$idPhoto != null : !this$idPhoto.equals(other$idPhoto)) return false;
        final Object this$idCardPicFront = this.getIdCardPicFront();
        final Object other$idCardPicFront = other.getIdCardPicFront();
        if (this$idCardPicFront == null ? other$idCardPicFront != null : !this$idCardPicFront.equals(other$idCardPicFront)) return false;
        final Object this$idCardPicBack = this.getIdCardPicBack();
        final Object other$idCardPicBack = other.getIdCardPicBack();
        if (this$idCardPicBack == null ? other$idCardPicBack != null : !this$idCardPicBack.equals(other$idCardPicBack)) return false;
        final Object this$degree = this.getDegree();
        final Object other$degree = other.getDegree();
        if (this$degree == null ? other$degree != null : !this$degree.equals(other$degree)) return false;
        final Object this$graduateTime = this.getGraduateTime();
        final Object other$graduateTime = other.getGraduateTime();
        if (this$graduateTime == null ? other$graduateTime != null : !this$graduateTime.equals(other$graduateTime)) return false;
        final Object this$specialStudy = this.getSpecialStudy();
        final Object other$specialStudy = other.getSpecialStudy();
        if (this$specialStudy == null ? other$specialStudy != null : !this$specialStudy.equals(other$specialStudy)) return false;
        final Object this$onJob = this.getOnJob();
        final Object other$onJob = other.getOnJob();
        if (this$onJob == null ? other$onJob != null : !this$onJob.equals(other$onJob)) return false;
        final Object this$specialWork = this.getSpecialWork();
        final Object other$specialWork = other.getSpecialWork();
        if (this$specialWork == null ? other$specialWork != null : !this$specialWork.equals(other$specialWork)) return false;
        final Object this$englishName = this.getEnglishName();
        final Object other$englishName = other.getEnglishName();
        if (this$englishName == null ? other$englishName != null : !this$englishName.equals(other$englishName)) return false;
        final Object this$positionalTitles = this.getPositionalTitles();
        final Object other$positionalTitles = other.getPositionalTitles();
        if (this$positionalTitles == null ? other$positionalTitles != null : !this$positionalTitles.equals(other$positionalTitles)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$bankNo = this.getBankNo();
        final Object other$bankNo = other.getBankNo();
        if (this$bankNo == null ? other$bankNo != null : !this$bankNo.equals(other$bankNo)) return false;
        final Object this$bank = this.getBank();
        final Object other$bank = other.getBank();
        if (this$bank == null ? other$bank != null : !this$bank.equals(other$bank)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserFormDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $delegateCompany = this.getDelegateCompany();
        result = result * PRIME + ($delegateCompany == null ? 43 : $delegateCompany.hashCode());
        final Object $directCompanyRegister = this.getDirectCompanyRegister();
        result = result * PRIME + ($directCompanyRegister == null ? 43 : $directCompanyRegister.hashCode());
        final Object $isCompanyPre = this.getIsCompanyPre();
        result = result * PRIME + ($isCompanyPre == null ? 43 : $isCompanyPre.hashCode());
        final Object $authStatus = this.getAuthStatus();
        result = result * PRIME + ($authStatus == null ? 43 : $authStatus.hashCode());
        final Object $contactTagId = this.getContactTagId();
        result = result * PRIME + ($contactTagId == null ? 43 : $contactTagId.hashCode());
        final Object $isLunarCalendar = this.getIsLunarCalendar();
        result = result * PRIME + ($isLunarCalendar == null ? 43 : $isLunarCalendar.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $birthday = this.getBirthday();
        result = result * PRIME + ($birthday == null ? 43 : $birthday.hashCode());
        final Object $nation = this.getNation();
        result = result * PRIME + ($nation == null ? 43 : $nation.hashCode());
        final Object $nativeCode = this.getNativeCode();
        result = result * PRIME + ($nativeCode == null ? 43 : $nativeCode.hashCode());
        final Object $userRegion = this.getUserRegion();
        result = result * PRIME + ($userRegion == null ? 43 : $userRegion.hashCode());
        final Object $education = this.getEducation();
        result = result * PRIME + ($education == null ? 43 : $education.hashCode());
        final Object $politicGroup = this.getPoliticGroup();
        result = result * PRIME + ($politicGroup == null ? 43 : $politicGroup.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $nickname = this.getNickname();
        result = result * PRIME + ($nickname == null ? 43 : $nickname.hashCode());
        final Object $socialDuty = this.getSocialDuty();
        result = result * PRIME + ($socialDuty == null ? 43 : $socialDuty.hashCode());
        final Object $interest = this.getInterest();
        result = result * PRIME + ($interest == null ? 43 : $interest.hashCode());
        final Object $fax = this.getFax();
        result = result * PRIME + ($fax == null ? 43 : $fax.hashCode());
        final Object $telephone = this.getTelephone();
        result = result * PRIME + ($telephone == null ? 43 : $telephone.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        final Object $zipCode = this.getZipCode();
        result = result * PRIME + ($zipCode == null ? 43 : $zipCode.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $bornPlace = this.getBornPlace();
        result = result * PRIME + ($bornPlace == null ? 43 : $bornPlace.hashCode());
        final Object $colleges = this.getColleges();
        result = result * PRIME + ($colleges == null ? 43 : $colleges.hashCode());
        final Object $professional = this.getProfessional();
        result = result * PRIME + ($professional == null ? 43 : $professional.hashCode());
        final Object $wxNo = this.getWxNo();
        result = result * PRIME + ($wxNo == null ? 43 : $wxNo.hashCode());
        final Object $qq = this.getQq();
        result = result * PRIME + ($qq == null ? 43 : $qq.hashCode());
        final Object $idPhoto = this.getIdPhoto();
        result = result * PRIME + ($idPhoto == null ? 43 : $idPhoto.hashCode());
        final Object $idCardPicFront = this.getIdCardPicFront();
        result = result * PRIME + ($idCardPicFront == null ? 43 : $idCardPicFront.hashCode());
        final Object $idCardPicBack = this.getIdCardPicBack();
        result = result * PRIME + ($idCardPicBack == null ? 43 : $idCardPicBack.hashCode());
        final Object $degree = this.getDegree();
        result = result * PRIME + ($degree == null ? 43 : $degree.hashCode());
        final Object $graduateTime = this.getGraduateTime();
        result = result * PRIME + ($graduateTime == null ? 43 : $graduateTime.hashCode());
        final Object $specialStudy = this.getSpecialStudy();
        result = result * PRIME + ($specialStudy == null ? 43 : $specialStudy.hashCode());
        final Object $onJob = this.getOnJob();
        result = result * PRIME + ($onJob == null ? 43 : $onJob.hashCode());
        final Object $specialWork = this.getSpecialWork();
        result = result * PRIME + ($specialWork == null ? 43 : $specialWork.hashCode());
        final Object $englishName = this.getEnglishName();
        result = result * PRIME + ($englishName == null ? 43 : $englishName.hashCode());
        final Object $positionalTitles = this.getPositionalTitles();
        result = result * PRIME + ($positionalTitles == null ? 43 : $positionalTitles.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $bankNo = this.getBankNo();
        result = result * PRIME + ($bankNo == null ? 43 : $bankNo.hashCode());
        final Object $bank = this.getBank();
        result = result * PRIME + ($bank == null ? 43 : $bank.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserFormDto(shId=" + this.getShId() + ", userId=" + this.getUserId() + ", companyId=" + this.getCompanyId() + ", memberId=" + this.getMemberId() + ", delegateCompany=" + this.getDelegateCompany() + ", directCompanyRegister=" + this.getDirectCompanyRegister() + ", isCompanyPre=" + this.getIsCompanyPre() + ", authStatus=" + this.getAuthStatus() + ", contactTagId=" + this.getContactTagId() + ", isLunarCalendar=" + this.getIsLunarCalendar() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", gender=" + this.getGender() + ", birthday=" + this.getBirthday() + ", nation=" + this.getNation() + ", nativeCode=" + this.getNativeCode() + ", userRegion=" + this.getUserRegion() + ", education=" + this.getEducation() + ", politicGroup=" + this.getPoliticGroup() + ", idCard=" + this.getIdCard() + ", nickname=" + this.getNickname() + ", socialDuty=" + this.getSocialDuty() + ", interest=" + this.getInterest() + ", fax=" + this.getFax() + ", telephone=" + this.getTelephone() + ", email=" + this.getEmail() + ", zipCode=" + this.getZipCode() + ", address=" + this.getAddress() + ", bornPlace=" + this.getBornPlace() + ", colleges=" + this.getColleges() + ", professional=" + this.getProfessional() + ", wxNo=" + this.getWxNo() + ", qq=" + this.getQq() + ", idPhoto=" + this.getIdPhoto() + ", idCardPicFront=" + this.getIdCardPicFront() + ", idCardPicBack=" + this.getIdCardPicBack() + ", degree=" + this.getDegree() + ", graduateTime=" + this.getGraduateTime() + ", specialStudy=" + this.getSpecialStudy() + ", onJob=" + this.getOnJob() + ", specialWork=" + this.getSpecialWork() + ", englishName=" + this.getEnglishName() + ", positionalTitles=" + this.getPositionalTitles() + ", ownAvatar=" + this.getOwnAvatar() + ", bankNo=" + this.getBankNo() + ", bank=" + this.getBank() + ", formAnswers=" + this.getFormAnswers() + ")";
    }
}
