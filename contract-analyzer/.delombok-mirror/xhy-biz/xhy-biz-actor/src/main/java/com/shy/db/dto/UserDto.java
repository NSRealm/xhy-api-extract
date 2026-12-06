package com.shy.db.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.shy.common.annotation.Ignore;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.itfc.FormAnswerTransfer;
import com.shy.db.entity.XhyMember;
import javax.persistence.Transient;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/11/3
 */
@JsonInclude
public class UserDto implements FormAnswerTransfer {
    /**
     * userId
     */
    private Long id;
    /**
     * 商会id
     */
    private Integer shId;
    /**
     * 用户名称
     */
    private String username;
    private String specialWork;
    private String englishName;
    /**
     * 性别：0 未知， 1男，2 女
     */
    private String gender;
    /**
     * 生日
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate birthday;
    /**
     * 出生地
     */
    private String bornPlace;
    private String nativeCode;
    /**
     * 民族
     */
    private String nation;
    /**
     * 政治面貌
     */
    private String politicGroup;
    /**
     * 职称
     */
    private String positionalTitles;
    @Ignore
    private Long companyId;
    /**
     * 学历
     */
    private String education;
    /**
     * 毕业院校
     */
    private String colleges;
    /**
     * 兴趣爱好
     */
    private String interest;
    /**
     * 用户个人头像图片
     */
    private String ownAvatar;
    /**
     * 身份证号
     */
    private String idCard;
    /**
     * 用户手机号码
     */
    private String mobile;
    /**
     * 手机号码区号
     */
    private String mobileAreaCode;
    /**
     * 座机
     */
    private String telephone;
    /**
     * 传真
     */
    private String fax;
    /**
     * 邮箱
     */
    private String email;
    /**
     * 微信号
     */
    private String wxNo;
    /**
     * 邮编
     */
    private String zipCode;
    /**
     * qq
     */
    private String qq;
    /**
     * 具体通讯地址
     */
    private String address;
    /**
     * 学位
     */
    private String degree;
    /**
     * 毕业时间
     */
    private Date graduateTime;
    /**
     * 所学专业
     */
    private String specialStudy;
    /**
     * 在岗状态
     */
    private String onJob;
    /**
     * 身份证正面照片
     */
    private String idCardPicFront;
    /**
     * 身份证反面照片
     */
    private String idCardPicBack;
    /**
     * 证件照
     */
    private String idPhoto;
    private String socialDuty;
    /**
     * 企业名称
     */
    private String companyName;
    /**
     * 企业职务
     */
    private String companyJob;
    /**
     * 用户拓展字段,3.1.1弃用
     */
    private Map<String, String> userExpandFieldValue;
    /**
     * 3.1.1以后使用这个字段
     */
    @Transient
    private List<FormFieldBo> fieldAnswers;
    @Ignore
    private Date createTime;
    @Ignore
    private Date updateTime;
    private String lunarBirthday;
    private Integer isLunarCalendar;
    private Integer mobilePrivate;
    private String note;
    private String professional;
    @Ignore
    private Long memberId;
    @Ignore
    private Integer memberType;
    @Ignore
    private List<XhyMember> memberInfos;
    /**
     * @deprecated 2.8.0
     */
    @Ignore
    private String industryTag;
    @Ignore
    private String nativePlace;
    @Ignore
    private String memberRegionPlace;
    @Ignore
    private String memberRegionCode;
    @Ignore
    private String memberIntroduction;
    @Ignore
    private String memberNo;

    public Map<String, String> getUserExpandFieldValue() {
        return userExpandFieldValue == null ? transferToExtValues() : userExpandFieldValue;
    }

    public UserDto() {
    }

    /**
     * userId
     */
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
     * 用户名称
     */
    public String getUsername() {
        return this.username;
    }

    public String getSpecialWork() {
        return this.specialWork;
    }

    public String getEnglishName() {
        return this.englishName;
    }

    /**
     * 性别：0 未知， 1男，2 女
     */
    public String getGender() {
        return this.gender;
    }

    /**
     * 生日
     */
    public LocalDate getBirthday() {
        return this.birthday;
    }

    /**
     * 出生地
     */
    public String getBornPlace() {
        return this.bornPlace;
    }

    public String getNativeCode() {
        return this.nativeCode;
    }

    /**
     * 民族
     */
    public String getNation() {
        return this.nation;
    }

    /**
     * 政治面貌
     */
    public String getPoliticGroup() {
        return this.politicGroup;
    }

    /**
     * 职称
     */
    public String getPositionalTitles() {
        return this.positionalTitles;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 学历
     */
    public String getEducation() {
        return this.education;
    }

    /**
     * 毕业院校
     */
    public String getColleges() {
        return this.colleges;
    }

    /**
     * 兴趣爱好
     */
    public String getInterest() {
        return this.interest;
    }

    /**
     * 用户个人头像图片
     */
    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    /**
     * 身份证号
     */
    public String getIdCard() {
        return this.idCard;
    }

    /**
     * 用户手机号码
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 手机号码区号
     */
    public String getMobileAreaCode() {
        return this.mobileAreaCode;
    }

    /**
     * 座机
     */
    public String getTelephone() {
        return this.telephone;
    }

    /**
     * 传真
     */
    public String getFax() {
        return this.fax;
    }

    /**
     * 邮箱
     */
    public String getEmail() {
        return this.email;
    }

    /**
     * 微信号
     */
    public String getWxNo() {
        return this.wxNo;
    }

    /**
     * 邮编
     */
    public String getZipCode() {
        return this.zipCode;
    }

    /**
     * qq
     */
    public String getQq() {
        return this.qq;
    }

    /**
     * 具体通讯地址
     */
    public String getAddress() {
        return this.address;
    }

    /**
     * 学位
     */
    public String getDegree() {
        return this.degree;
    }

    /**
     * 毕业时间
     */
    public Date getGraduateTime() {
        return this.graduateTime;
    }

    /**
     * 所学专业
     */
    public String getSpecialStudy() {
        return this.specialStudy;
    }

    /**
     * 在岗状态
     */
    public String getOnJob() {
        return this.onJob;
    }

    /**
     * 身份证正面照片
     */
    public String getIdCardPicFront() {
        return this.idCardPicFront;
    }

    /**
     * 身份证反面照片
     */
    public String getIdCardPicBack() {
        return this.idCardPicBack;
    }

    /**
     * 证件照
     */
    public String getIdPhoto() {
        return this.idPhoto;
    }

    public String getSocialDuty() {
        return this.socialDuty;
    }

    /**
     * 企业名称
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 企业职务
     */
    public String getCompanyJob() {
        return this.companyJob;
    }

    /**
     * 3.1.1以后使用这个字段
     */
    public List<FormFieldBo> getFieldAnswers() {
        return this.fieldAnswers;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getLunarBirthday() {
        return this.lunarBirthday;
    }

    public Integer getIsLunarCalendar() {
        return this.isLunarCalendar;
    }

    public Integer getMobilePrivate() {
        return this.mobilePrivate;
    }

    public String getNote() {
        return this.note;
    }

    public String getProfessional() {
        return this.professional;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public List<XhyMember> getMemberInfos() {
        return this.memberInfos;
    }

    /**
     * @deprecated 2.8.0
     */
    public String getIndustryTag() {
        return this.industryTag;
    }

    public String getNativePlace() {
        return this.nativePlace;
    }

    public String getMemberRegionPlace() {
        return this.memberRegionPlace;
    }

    public String getMemberRegionCode() {
        return this.memberRegionCode;
    }

    public String getMemberIntroduction() {
        return this.memberIntroduction;
    }

    public String getMemberNo() {
        return this.memberNo;
    }

    /**
     * userId
     */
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
     * 用户名称
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    public void setSpecialWork(final String specialWork) {
        this.specialWork = specialWork;
    }

    public void setEnglishName(final String englishName) {
        this.englishName = englishName;
    }

    /**
     * 性别：0 未知， 1男，2 女
     */
    public void setGender(final String gender) {
        this.gender = gender;
    }

    /**
     * 生日
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    public void setBirthday(final LocalDate birthday) {
        this.birthday = birthday;
    }

    /**
     * 出生地
     */
    public void setBornPlace(final String bornPlace) {
        this.bornPlace = bornPlace;
    }

    public void setNativeCode(final String nativeCode) {
        this.nativeCode = nativeCode;
    }

    /**
     * 民族
     */
    public void setNation(final String nation) {
        this.nation = nation;
    }

    /**
     * 政治面貌
     */
    public void setPoliticGroup(final String politicGroup) {
        this.politicGroup = politicGroup;
    }

    /**
     * 职称
     */
    public void setPositionalTitles(final String positionalTitles) {
        this.positionalTitles = positionalTitles;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 学历
     */
    public void setEducation(final String education) {
        this.education = education;
    }

    /**
     * 毕业院校
     */
    public void setColleges(final String colleges) {
        this.colleges = colleges;
    }

    /**
     * 兴趣爱好
     */
    public void setInterest(final String interest) {
        this.interest = interest;
    }

    /**
     * 用户个人头像图片
     */
    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    /**
     * 身份证号
     */
    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    /**
     * 用户手机号码
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 手机号码区号
     */
    public void setMobileAreaCode(final String mobileAreaCode) {
        this.mobileAreaCode = mobileAreaCode;
    }

    /**
     * 座机
     */
    public void setTelephone(final String telephone) {
        this.telephone = telephone;
    }

    /**
     * 传真
     */
    public void setFax(final String fax) {
        this.fax = fax;
    }

    /**
     * 邮箱
     */
    public void setEmail(final String email) {
        this.email = email;
    }

    /**
     * 微信号
     */
    public void setWxNo(final String wxNo) {
        this.wxNo = wxNo;
    }

    /**
     * 邮编
     */
    public void setZipCode(final String zipCode) {
        this.zipCode = zipCode;
    }

    /**
     * qq
     */
    public void setQq(final String qq) {
        this.qq = qq;
    }

    /**
     * 具体通讯地址
     */
    public void setAddress(final String address) {
        this.address = address;
    }

    /**
     * 学位
     */
    public void setDegree(final String degree) {
        this.degree = degree;
    }

    /**
     * 毕业时间
     */
    public void setGraduateTime(final Date graduateTime) {
        this.graduateTime = graduateTime;
    }

    /**
     * 所学专业
     */
    public void setSpecialStudy(final String specialStudy) {
        this.specialStudy = specialStudy;
    }

    /**
     * 在岗状态
     */
    public void setOnJob(final String onJob) {
        this.onJob = onJob;
    }

    /**
     * 身份证正面照片
     */
    public void setIdCardPicFront(final String idCardPicFront) {
        this.idCardPicFront = idCardPicFront;
    }

    /**
     * 身份证反面照片
     */
    public void setIdCardPicBack(final String idCardPicBack) {
        this.idCardPicBack = idCardPicBack;
    }

    /**
     * 证件照
     */
    public void setIdPhoto(final String idPhoto) {
        this.idPhoto = idPhoto;
    }

    public void setSocialDuty(final String socialDuty) {
        this.socialDuty = socialDuty;
    }

    /**
     * 企业名称
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 企业职务
     */
    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    /**
     * 用户拓展字段,3.1.1弃用
     */
    public void setUserExpandFieldValue(final Map<String, String> userExpandFieldValue) {
        this.userExpandFieldValue = userExpandFieldValue;
    }

    /**
     * 3.1.1以后使用这个字段
     */
    public void setFieldAnswers(final List<FormFieldBo> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setLunarBirthday(final String lunarBirthday) {
        this.lunarBirthday = lunarBirthday;
    }

    public void setIsLunarCalendar(final Integer isLunarCalendar) {
        this.isLunarCalendar = isLunarCalendar;
    }

    public void setMobilePrivate(final Integer mobilePrivate) {
        this.mobilePrivate = mobilePrivate;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setProfessional(final String professional) {
        this.professional = professional;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setMemberInfos(final List<XhyMember> memberInfos) {
        this.memberInfos = memberInfos;
    }

    /**
     * @deprecated 2.8.0
     */
    public void setIndustryTag(final String industryTag) {
        this.industryTag = industryTag;
    }

    public void setNativePlace(final String nativePlace) {
        this.nativePlace = nativePlace;
    }

    public void setMemberRegionPlace(final String memberRegionPlace) {
        this.memberRegionPlace = memberRegionPlace;
    }

    public void setMemberRegionCode(final String memberRegionCode) {
        this.memberRegionCode = memberRegionCode;
    }

    public void setMemberIntroduction(final String memberIntroduction) {
        this.memberIntroduction = memberIntroduction;
    }

    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserDto)) return false;
        final UserDto other = (UserDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$isLunarCalendar = this.getIsLunarCalendar();
        final Object other$isLunarCalendar = other.getIsLunarCalendar();
        if (this$isLunarCalendar == null ? other$isLunarCalendar != null : !this$isLunarCalendar.equals(other$isLunarCalendar)) return false;
        final Object this$mobilePrivate = this.getMobilePrivate();
        final Object other$mobilePrivate = other.getMobilePrivate();
        if (this$mobilePrivate == null ? other$mobilePrivate != null : !this$mobilePrivate.equals(other$mobilePrivate)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$specialWork = this.getSpecialWork();
        final Object other$specialWork = other.getSpecialWork();
        if (this$specialWork == null ? other$specialWork != null : !this$specialWork.equals(other$specialWork)) return false;
        final Object this$englishName = this.getEnglishName();
        final Object other$englishName = other.getEnglishName();
        if (this$englishName == null ? other$englishName != null : !this$englishName.equals(other$englishName)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$birthday = this.getBirthday();
        final Object other$birthday = other.getBirthday();
        if (this$birthday == null ? other$birthday != null : !this$birthday.equals(other$birthday)) return false;
        final Object this$bornPlace = this.getBornPlace();
        final Object other$bornPlace = other.getBornPlace();
        if (this$bornPlace == null ? other$bornPlace != null : !this$bornPlace.equals(other$bornPlace)) return false;
        final Object this$nativeCode = this.getNativeCode();
        final Object other$nativeCode = other.getNativeCode();
        if (this$nativeCode == null ? other$nativeCode != null : !this$nativeCode.equals(other$nativeCode)) return false;
        final Object this$nation = this.getNation();
        final Object other$nation = other.getNation();
        if (this$nation == null ? other$nation != null : !this$nation.equals(other$nation)) return false;
        final Object this$politicGroup = this.getPoliticGroup();
        final Object other$politicGroup = other.getPoliticGroup();
        if (this$politicGroup == null ? other$politicGroup != null : !this$politicGroup.equals(other$politicGroup)) return false;
        final Object this$positionalTitles = this.getPositionalTitles();
        final Object other$positionalTitles = other.getPositionalTitles();
        if (this$positionalTitles == null ? other$positionalTitles != null : !this$positionalTitles.equals(other$positionalTitles)) return false;
        final Object this$education = this.getEducation();
        final Object other$education = other.getEducation();
        if (this$education == null ? other$education != null : !this$education.equals(other$education)) return false;
        final Object this$colleges = this.getColleges();
        final Object other$colleges = other.getColleges();
        if (this$colleges == null ? other$colleges != null : !this$colleges.equals(other$colleges)) return false;
        final Object this$interest = this.getInterest();
        final Object other$interest = other.getInterest();
        if (this$interest == null ? other$interest != null : !this$interest.equals(other$interest)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$mobileAreaCode = this.getMobileAreaCode();
        final Object other$mobileAreaCode = other.getMobileAreaCode();
        if (this$mobileAreaCode == null ? other$mobileAreaCode != null : !this$mobileAreaCode.equals(other$mobileAreaCode)) return false;
        final Object this$telephone = this.getTelephone();
        final Object other$telephone = other.getTelephone();
        if (this$telephone == null ? other$telephone != null : !this$telephone.equals(other$telephone)) return false;
        final Object this$fax = this.getFax();
        final Object other$fax = other.getFax();
        if (this$fax == null ? other$fax != null : !this$fax.equals(other$fax)) return false;
        final Object this$email = this.getEmail();
        final Object other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
        final Object this$wxNo = this.getWxNo();
        final Object other$wxNo = other.getWxNo();
        if (this$wxNo == null ? other$wxNo != null : !this$wxNo.equals(other$wxNo)) return false;
        final Object this$zipCode = this.getZipCode();
        final Object other$zipCode = other.getZipCode();
        if (this$zipCode == null ? other$zipCode != null : !this$zipCode.equals(other$zipCode)) return false;
        final Object this$qq = this.getQq();
        final Object other$qq = other.getQq();
        if (this$qq == null ? other$qq != null : !this$qq.equals(other$qq)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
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
        final Object this$idCardPicFront = this.getIdCardPicFront();
        final Object other$idCardPicFront = other.getIdCardPicFront();
        if (this$idCardPicFront == null ? other$idCardPicFront != null : !this$idCardPicFront.equals(other$idCardPicFront)) return false;
        final Object this$idCardPicBack = this.getIdCardPicBack();
        final Object other$idCardPicBack = other.getIdCardPicBack();
        if (this$idCardPicBack == null ? other$idCardPicBack != null : !this$idCardPicBack.equals(other$idCardPicBack)) return false;
        final Object this$idPhoto = this.getIdPhoto();
        final Object other$idPhoto = other.getIdPhoto();
        if (this$idPhoto == null ? other$idPhoto != null : !this$idPhoto.equals(other$idPhoto)) return false;
        final Object this$socialDuty = this.getSocialDuty();
        final Object other$socialDuty = other.getSocialDuty();
        if (this$socialDuty == null ? other$socialDuty != null : !this$socialDuty.equals(other$socialDuty)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$userExpandFieldValue = this.getUserExpandFieldValue();
        final Object other$userExpandFieldValue = other.getUserExpandFieldValue();
        if (this$userExpandFieldValue == null ? other$userExpandFieldValue != null : !this$userExpandFieldValue.equals(other$userExpandFieldValue)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$lunarBirthday = this.getLunarBirthday();
        final Object other$lunarBirthday = other.getLunarBirthday();
        if (this$lunarBirthday == null ? other$lunarBirthday != null : !this$lunarBirthday.equals(other$lunarBirthday)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$professional = this.getProfessional();
        final Object other$professional = other.getProfessional();
        if (this$professional == null ? other$professional != null : !this$professional.equals(other$professional)) return false;
        final Object this$memberInfos = this.getMemberInfos();
        final Object other$memberInfos = other.getMemberInfos();
        if (this$memberInfos == null ? other$memberInfos != null : !this$memberInfos.equals(other$memberInfos)) return false;
        final Object this$industryTag = this.getIndustryTag();
        final Object other$industryTag = other.getIndustryTag();
        if (this$industryTag == null ? other$industryTag != null : !this$industryTag.equals(other$industryTag)) return false;
        final Object this$nativePlace = this.getNativePlace();
        final Object other$nativePlace = other.getNativePlace();
        if (this$nativePlace == null ? other$nativePlace != null : !this$nativePlace.equals(other$nativePlace)) return false;
        final Object this$memberRegionPlace = this.getMemberRegionPlace();
        final Object other$memberRegionPlace = other.getMemberRegionPlace();
        if (this$memberRegionPlace == null ? other$memberRegionPlace != null : !this$memberRegionPlace.equals(other$memberRegionPlace)) return false;
        final Object this$memberRegionCode = this.getMemberRegionCode();
        final Object other$memberRegionCode = other.getMemberRegionCode();
        if (this$memberRegionCode == null ? other$memberRegionCode != null : !this$memberRegionCode.equals(other$memberRegionCode)) return false;
        final Object this$memberIntroduction = this.getMemberIntroduction();
        final Object other$memberIntroduction = other.getMemberIntroduction();
        if (this$memberIntroduction == null ? other$memberIntroduction != null : !this$memberIntroduction.equals(other$memberIntroduction)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $isLunarCalendar = this.getIsLunarCalendar();
        result = result * PRIME + ($isLunarCalendar == null ? 43 : $isLunarCalendar.hashCode());
        final Object $mobilePrivate = this.getMobilePrivate();
        result = result * PRIME + ($mobilePrivate == null ? 43 : $mobilePrivate.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $specialWork = this.getSpecialWork();
        result = result * PRIME + ($specialWork == null ? 43 : $specialWork.hashCode());
        final Object $englishName = this.getEnglishName();
        result = result * PRIME + ($englishName == null ? 43 : $englishName.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $birthday = this.getBirthday();
        result = result * PRIME + ($birthday == null ? 43 : $birthday.hashCode());
        final Object $bornPlace = this.getBornPlace();
        result = result * PRIME + ($bornPlace == null ? 43 : $bornPlace.hashCode());
        final Object $nativeCode = this.getNativeCode();
        result = result * PRIME + ($nativeCode == null ? 43 : $nativeCode.hashCode());
        final Object $nation = this.getNation();
        result = result * PRIME + ($nation == null ? 43 : $nation.hashCode());
        final Object $politicGroup = this.getPoliticGroup();
        result = result * PRIME + ($politicGroup == null ? 43 : $politicGroup.hashCode());
        final Object $positionalTitles = this.getPositionalTitles();
        result = result * PRIME + ($positionalTitles == null ? 43 : $positionalTitles.hashCode());
        final Object $education = this.getEducation();
        result = result * PRIME + ($education == null ? 43 : $education.hashCode());
        final Object $colleges = this.getColleges();
        result = result * PRIME + ($colleges == null ? 43 : $colleges.hashCode());
        final Object $interest = this.getInterest();
        result = result * PRIME + ($interest == null ? 43 : $interest.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $mobileAreaCode = this.getMobileAreaCode();
        result = result * PRIME + ($mobileAreaCode == null ? 43 : $mobileAreaCode.hashCode());
        final Object $telephone = this.getTelephone();
        result = result * PRIME + ($telephone == null ? 43 : $telephone.hashCode());
        final Object $fax = this.getFax();
        result = result * PRIME + ($fax == null ? 43 : $fax.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        final Object $wxNo = this.getWxNo();
        result = result * PRIME + ($wxNo == null ? 43 : $wxNo.hashCode());
        final Object $zipCode = this.getZipCode();
        result = result * PRIME + ($zipCode == null ? 43 : $zipCode.hashCode());
        final Object $qq = this.getQq();
        result = result * PRIME + ($qq == null ? 43 : $qq.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $degree = this.getDegree();
        result = result * PRIME + ($degree == null ? 43 : $degree.hashCode());
        final Object $graduateTime = this.getGraduateTime();
        result = result * PRIME + ($graduateTime == null ? 43 : $graduateTime.hashCode());
        final Object $specialStudy = this.getSpecialStudy();
        result = result * PRIME + ($specialStudy == null ? 43 : $specialStudy.hashCode());
        final Object $onJob = this.getOnJob();
        result = result * PRIME + ($onJob == null ? 43 : $onJob.hashCode());
        final Object $idCardPicFront = this.getIdCardPicFront();
        result = result * PRIME + ($idCardPicFront == null ? 43 : $idCardPicFront.hashCode());
        final Object $idCardPicBack = this.getIdCardPicBack();
        result = result * PRIME + ($idCardPicBack == null ? 43 : $idCardPicBack.hashCode());
        final Object $idPhoto = this.getIdPhoto();
        result = result * PRIME + ($idPhoto == null ? 43 : $idPhoto.hashCode());
        final Object $socialDuty = this.getSocialDuty();
        result = result * PRIME + ($socialDuty == null ? 43 : $socialDuty.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $userExpandFieldValue = this.getUserExpandFieldValue();
        result = result * PRIME + ($userExpandFieldValue == null ? 43 : $userExpandFieldValue.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $lunarBirthday = this.getLunarBirthday();
        result = result * PRIME + ($lunarBirthday == null ? 43 : $lunarBirthday.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $professional = this.getProfessional();
        result = result * PRIME + ($professional == null ? 43 : $professional.hashCode());
        final Object $memberInfos = this.getMemberInfos();
        result = result * PRIME + ($memberInfos == null ? 43 : $memberInfos.hashCode());
        final Object $industryTag = this.getIndustryTag();
        result = result * PRIME + ($industryTag == null ? 43 : $industryTag.hashCode());
        final Object $nativePlace = this.getNativePlace();
        result = result * PRIME + ($nativePlace == null ? 43 : $nativePlace.hashCode());
        final Object $memberRegionPlace = this.getMemberRegionPlace();
        result = result * PRIME + ($memberRegionPlace == null ? 43 : $memberRegionPlace.hashCode());
        final Object $memberRegionCode = this.getMemberRegionCode();
        result = result * PRIME + ($memberRegionCode == null ? 43 : $memberRegionCode.hashCode());
        final Object $memberIntroduction = this.getMemberIntroduction();
        result = result * PRIME + ($memberIntroduction == null ? 43 : $memberIntroduction.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserDto(id=" + this.getId() + ", shId=" + this.getShId() + ", username=" + this.getUsername() + ", specialWork=" + this.getSpecialWork() + ", englishName=" + this.getEnglishName() + ", gender=" + this.getGender() + ", birthday=" + this.getBirthday() + ", bornPlace=" + this.getBornPlace() + ", nativeCode=" + this.getNativeCode() + ", nation=" + this.getNation() + ", politicGroup=" + this.getPoliticGroup() + ", positionalTitles=" + this.getPositionalTitles() + ", companyId=" + this.getCompanyId() + ", education=" + this.getEducation() + ", colleges=" + this.getColleges() + ", interest=" + this.getInterest() + ", ownAvatar=" + this.getOwnAvatar() + ", idCard=" + this.getIdCard() + ", mobile=" + this.getMobile() + ", mobileAreaCode=" + this.getMobileAreaCode() + ", telephone=" + this.getTelephone() + ", fax=" + this.getFax() + ", email=" + this.getEmail() + ", wxNo=" + this.getWxNo() + ", zipCode=" + this.getZipCode() + ", qq=" + this.getQq() + ", address=" + this.getAddress() + ", degree=" + this.getDegree() + ", graduateTime=" + this.getGraduateTime() + ", specialStudy=" + this.getSpecialStudy() + ", onJob=" + this.getOnJob() + ", idCardPicFront=" + this.getIdCardPicFront() + ", idCardPicBack=" + this.getIdCardPicBack() + ", idPhoto=" + this.getIdPhoto() + ", socialDuty=" + this.getSocialDuty() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", userExpandFieldValue=" + this.getUserExpandFieldValue() + ", fieldAnswers=" + this.getFieldAnswers() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", lunarBirthday=" + this.getLunarBirthday() + ", isLunarCalendar=" + this.getIsLunarCalendar() + ", mobilePrivate=" + this.getMobilePrivate() + ", note=" + this.getNote() + ", professional=" + this.getProfessional() + ", memberId=" + this.getMemberId() + ", memberType=" + this.getMemberType() + ", memberInfos=" + this.getMemberInfos() + ", industryTag=" + this.getIndustryTag() + ", nativePlace=" + this.getNativePlace() + ", memberRegionPlace=" + this.getMemberRegionPlace() + ", memberRegionCode=" + this.getMemberRegionCode() + ", memberIntroduction=" + this.getMemberIntroduction() + ", memberNo=" + this.getMemberNo() + ")";
    }
}
