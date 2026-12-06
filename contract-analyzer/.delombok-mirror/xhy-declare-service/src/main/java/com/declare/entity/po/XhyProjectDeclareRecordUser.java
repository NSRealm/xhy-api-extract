package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.shy.common.enums.GenderEnum;
import lombok.Getter;
import lombok.Setter;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 *
 * </p>
 *
 * @author
 * @since 2024-02-22
 */
@TableName("xhy_project_declare_record_user")
public class XhyProjectDeclareRecordUser implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private Integer shId;
    private Long recordId;
    private Long formAnswerId;
    private Integer answerType;
    /**
     * 用户名称
     */
    private String username;
    /**
     * 英文名
     */
    private String englishName;
    /**
     * 用户名称首字母
     */
    private String firstLetter;
    /**
     * 用户手机号码
     */
    private String mobile;
    /**
     * 用户手机区号
     */
    private String mobileAreaCode;
    /**
     * 手机号是否可见  1可见 2默认 3不可见
     */
    private Integer mobilePrivate;
    /**
     * 企业名称
     */
    private String companyName;
    /**
     * 企业职务
     */
    private String companyJob;
    /**
     * 性別 0未知 1男 2女
     */
    private String gender;
    private String telephone;
    private String fax;
    private String email;
    private String wxNo;
    private String qq;
    /**
     * 籍贯行政编码
     */
    private String nativeCode;
    /**
     * 用户个人头像
     */
    private String ownAvatar;
    /**
     * 个人证件照
     */
    private String idPhoto;
    /**
     * 专业方向
     */
    private String professional;
    /**
     * 具体通讯地址
     */
    private String address;
    /**
     * 身份证号
     */
    private String idCard;
    /**
     * 社会职务
     */
    private String socialDuty;
    /**
     * 生日
     */
    private Date birthday;
    /**
     * 出生地
     */
    private String bornPlace;
    /**
     * 民族
     */
    private String nation;
    /**
     * 政治面貌
     */
    private String politicGroup;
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
     * 用户微信头像图片
     */
    private String wxAvatar;
    /**
     * 邮编
     */
    private String zipCode;
    /**
     * 身份证正面照片
     */
    private String idCardPicFront;
    /**
     * 身份证反面照片
     */
    private String idCardPicBack;
    /**
     * 申请职务
     */
    private String applyJob;
    /**
     * 申请表扫描件
     */
    private String applyScanResource;
    /**
     * 推荐人姓名
     */
    private String referenceName;
    /**
     * 推荐人电话
     */
    private String referenceMobile;
    /**
     * 推荐人单位
     */
    private String referenceCompany;
    /**
     * 生日，用户输入，九月十三，用于统计生日提醒
     */
    private String lunarBirthday;
    /**
     * 1-为阴历生日，0-阳历生日，默认是阳历
     */
    private Integer isLunarCalendar;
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
    private Integer sortOrder;
    private Date createTime;
    private Date updateTime;
    @TableLogic
    private Boolean deleted;

    public String getGender() {
        return GenderEnum.getByDesc(this.gender);
    }

    public XhyProjectDeclareRecordUser() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public Long getFormAnswerId() {
        return this.formAnswerId;
    }

    public Integer getAnswerType() {
        return this.answerType;
    }

    /**
     * 用户名称
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 英文名
     */
    public String getEnglishName() {
        return this.englishName;
    }

    /**
     * 用户名称首字母
     */
    public String getFirstLetter() {
        return this.firstLetter;
    }

    /**
     * 用户手机号码
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 用户手机区号
     */
    public String getMobileAreaCode() {
        return this.mobileAreaCode;
    }

    /**
     * 手机号是否可见  1可见 2默认 3不可见
     */
    public Integer getMobilePrivate() {
        return this.mobilePrivate;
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

    public String getTelephone() {
        return this.telephone;
    }

    public String getFax() {
        return this.fax;
    }

    public String getEmail() {
        return this.email;
    }

    public String getWxNo() {
        return this.wxNo;
    }

    public String getQq() {
        return this.qq;
    }

    /**
     * 籍贯行政编码
     */
    public String getNativeCode() {
        return this.nativeCode;
    }

    /**
     * 用户个人头像
     */
    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    /**
     * 个人证件照
     */
    public String getIdPhoto() {
        return this.idPhoto;
    }

    /**
     * 专业方向
     */
    public String getProfessional() {
        return this.professional;
    }

    /**
     * 具体通讯地址
     */
    public String getAddress() {
        return this.address;
    }

    /**
     * 身份证号
     */
    public String getIdCard() {
        return this.idCard;
    }

    /**
     * 社会职务
     */
    public String getSocialDuty() {
        return this.socialDuty;
    }

    /**
     * 生日
     */
    public Date getBirthday() {
        return this.birthday;
    }

    /**
     * 出生地
     */
    public String getBornPlace() {
        return this.bornPlace;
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
     * 用户微信头像图片
     */
    public String getWxAvatar() {
        return this.wxAvatar;
    }

    /**
     * 邮编
     */
    public String getZipCode() {
        return this.zipCode;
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
     * 申请职务
     */
    public String getApplyJob() {
        return this.applyJob;
    }

    /**
     * 申请表扫描件
     */
    public String getApplyScanResource() {
        return this.applyScanResource;
    }

    /**
     * 推荐人姓名
     */
    public String getReferenceName() {
        return this.referenceName;
    }

    /**
     * 推荐人电话
     */
    public String getReferenceMobile() {
        return this.referenceMobile;
    }

    /**
     * 推荐人单位
     */
    public String getReferenceCompany() {
        return this.referenceCompany;
    }

    /**
     * 生日，用户输入，九月十三，用于统计生日提醒
     */
    public String getLunarBirthday() {
        return this.lunarBirthday;
    }

    /**
     * 1-为阴历生日，0-阳历生日，默认是阳历
     */
    public Integer getIsLunarCalendar() {
        return this.isLunarCalendar;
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

    public Integer getSortOrder() {
        return this.sortOrder;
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

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setFormAnswerId(final Long formAnswerId) {
        this.formAnswerId = formAnswerId;
    }

    public void setAnswerType(final Integer answerType) {
        this.answerType = answerType;
    }

    /**
     * 用户名称
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 英文名
     */
    public void setEnglishName(final String englishName) {
        this.englishName = englishName;
    }

    /**
     * 用户名称首字母
     */
    public void setFirstLetter(final String firstLetter) {
        this.firstLetter = firstLetter;
    }

    /**
     * 用户手机号码
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 用户手机区号
     */
    public void setMobileAreaCode(final String mobileAreaCode) {
        this.mobileAreaCode = mobileAreaCode;
    }

    /**
     * 手机号是否可见  1可见 2默认 3不可见
     */
    public void setMobilePrivate(final Integer mobilePrivate) {
        this.mobilePrivate = mobilePrivate;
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
     * 性別 0未知 1男 2女
     */
    public void setGender(final String gender) {
        this.gender = gender;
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

    public void setWxNo(final String wxNo) {
        this.wxNo = wxNo;
    }

    public void setQq(final String qq) {
        this.qq = qq;
    }

    /**
     * 籍贯行政编码
     */
    public void setNativeCode(final String nativeCode) {
        this.nativeCode = nativeCode;
    }

    /**
     * 用户个人头像
     */
    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    /**
     * 个人证件照
     */
    public void setIdPhoto(final String idPhoto) {
        this.idPhoto = idPhoto;
    }

    /**
     * 专业方向
     */
    public void setProfessional(final String professional) {
        this.professional = professional;
    }

    /**
     * 具体通讯地址
     */
    public void setAddress(final String address) {
        this.address = address;
    }

    /**
     * 身份证号
     */
    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    /**
     * 社会职务
     */
    public void setSocialDuty(final String socialDuty) {
        this.socialDuty = socialDuty;
    }

    /**
     * 生日
     */
    public void setBirthday(final Date birthday) {
        this.birthday = birthday;
    }

    /**
     * 出生地
     */
    public void setBornPlace(final String bornPlace) {
        this.bornPlace = bornPlace;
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
     * 用户微信头像图片
     */
    public void setWxAvatar(final String wxAvatar) {
        this.wxAvatar = wxAvatar;
    }

    /**
     * 邮编
     */
    public void setZipCode(final String zipCode) {
        this.zipCode = zipCode;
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
     * 申请职务
     */
    public void setApplyJob(final String applyJob) {
        this.applyJob = applyJob;
    }

    /**
     * 申请表扫描件
     */
    public void setApplyScanResource(final String applyScanResource) {
        this.applyScanResource = applyScanResource;
    }

    /**
     * 推荐人姓名
     */
    public void setReferenceName(final String referenceName) {
        this.referenceName = referenceName;
    }

    /**
     * 推荐人电话
     */
    public void setReferenceMobile(final String referenceMobile) {
        this.referenceMobile = referenceMobile;
    }

    /**
     * 推荐人单位
     */
    public void setReferenceCompany(final String referenceCompany) {
        this.referenceCompany = referenceCompany;
    }

    /**
     * 生日，用户输入，九月十三，用于统计生日提醒
     */
    public void setLunarBirthday(final String lunarBirthday) {
        this.lunarBirthday = lunarBirthday;
    }

    /**
     * 1-为阴历生日，0-阳历生日，默认是阳历
     */
    public void setIsLunarCalendar(final Integer isLunarCalendar) {
        this.isLunarCalendar = isLunarCalendar;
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

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectDeclareRecordUser)) return false;
        final XhyProjectDeclareRecordUser other = (XhyProjectDeclareRecordUser) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$formAnswerId = this.getFormAnswerId();
        final Object other$formAnswerId = other.getFormAnswerId();
        if (this$formAnswerId == null ? other$formAnswerId != null : !this$formAnswerId.equals(other$formAnswerId)) return false;
        final Object this$answerType = this.getAnswerType();
        final Object other$answerType = other.getAnswerType();
        if (this$answerType == null ? other$answerType != null : !this$answerType.equals(other$answerType)) return false;
        final Object this$mobilePrivate = this.getMobilePrivate();
        final Object other$mobilePrivate = other.getMobilePrivate();
        if (this$mobilePrivate == null ? other$mobilePrivate != null : !this$mobilePrivate.equals(other$mobilePrivate)) return false;
        final Object this$isLunarCalendar = this.getIsLunarCalendar();
        final Object other$isLunarCalendar = other.getIsLunarCalendar();
        if (this$isLunarCalendar == null ? other$isLunarCalendar != null : !this$isLunarCalendar.equals(other$isLunarCalendar)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$englishName = this.getEnglishName();
        final Object other$englishName = other.getEnglishName();
        if (this$englishName == null ? other$englishName != null : !this$englishName.equals(other$englishName)) return false;
        final Object this$firstLetter = this.getFirstLetter();
        final Object other$firstLetter = other.getFirstLetter();
        if (this$firstLetter == null ? other$firstLetter != null : !this$firstLetter.equals(other$firstLetter)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$mobileAreaCode = this.getMobileAreaCode();
        final Object other$mobileAreaCode = other.getMobileAreaCode();
        if (this$mobileAreaCode == null ? other$mobileAreaCode != null : !this$mobileAreaCode.equals(other$mobileAreaCode)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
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
        final Object this$qq = this.getQq();
        final Object other$qq = other.getQq();
        if (this$qq == null ? other$qq != null : !this$qq.equals(other$qq)) return false;
        final Object this$nativeCode = this.getNativeCode();
        final Object other$nativeCode = other.getNativeCode();
        if (this$nativeCode == null ? other$nativeCode != null : !this$nativeCode.equals(other$nativeCode)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$idPhoto = this.getIdPhoto();
        final Object other$idPhoto = other.getIdPhoto();
        if (this$idPhoto == null ? other$idPhoto != null : !this$idPhoto.equals(other$idPhoto)) return false;
        final Object this$professional = this.getProfessional();
        final Object other$professional = other.getProfessional();
        if (this$professional == null ? other$professional != null : !this$professional.equals(other$professional)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$socialDuty = this.getSocialDuty();
        final Object other$socialDuty = other.getSocialDuty();
        if (this$socialDuty == null ? other$socialDuty != null : !this$socialDuty.equals(other$socialDuty)) return false;
        final Object this$birthday = this.getBirthday();
        final Object other$birthday = other.getBirthday();
        if (this$birthday == null ? other$birthday != null : !this$birthday.equals(other$birthday)) return false;
        final Object this$bornPlace = this.getBornPlace();
        final Object other$bornPlace = other.getBornPlace();
        if (this$bornPlace == null ? other$bornPlace != null : !this$bornPlace.equals(other$bornPlace)) return false;
        final Object this$nation = this.getNation();
        final Object other$nation = other.getNation();
        if (this$nation == null ? other$nation != null : !this$nation.equals(other$nation)) return false;
        final Object this$politicGroup = this.getPoliticGroup();
        final Object other$politicGroup = other.getPoliticGroup();
        if (this$politicGroup == null ? other$politicGroup != null : !this$politicGroup.equals(other$politicGroup)) return false;
        final Object this$education = this.getEducation();
        final Object other$education = other.getEducation();
        if (this$education == null ? other$education != null : !this$education.equals(other$education)) return false;
        final Object this$colleges = this.getColleges();
        final Object other$colleges = other.getColleges();
        if (this$colleges == null ? other$colleges != null : !this$colleges.equals(other$colleges)) return false;
        final Object this$interest = this.getInterest();
        final Object other$interest = other.getInterest();
        if (this$interest == null ? other$interest != null : !this$interest.equals(other$interest)) return false;
        final Object this$wxAvatar = this.getWxAvatar();
        final Object other$wxAvatar = other.getWxAvatar();
        if (this$wxAvatar == null ? other$wxAvatar != null : !this$wxAvatar.equals(other$wxAvatar)) return false;
        final Object this$zipCode = this.getZipCode();
        final Object other$zipCode = other.getZipCode();
        if (this$zipCode == null ? other$zipCode != null : !this$zipCode.equals(other$zipCode)) return false;
        final Object this$idCardPicFront = this.getIdCardPicFront();
        final Object other$idCardPicFront = other.getIdCardPicFront();
        if (this$idCardPicFront == null ? other$idCardPicFront != null : !this$idCardPicFront.equals(other$idCardPicFront)) return false;
        final Object this$idCardPicBack = this.getIdCardPicBack();
        final Object other$idCardPicBack = other.getIdCardPicBack();
        if (this$idCardPicBack == null ? other$idCardPicBack != null : !this$idCardPicBack.equals(other$idCardPicBack)) return false;
        final Object this$applyJob = this.getApplyJob();
        final Object other$applyJob = other.getApplyJob();
        if (this$applyJob == null ? other$applyJob != null : !this$applyJob.equals(other$applyJob)) return false;
        final Object this$applyScanResource = this.getApplyScanResource();
        final Object other$applyScanResource = other.getApplyScanResource();
        if (this$applyScanResource == null ? other$applyScanResource != null : !this$applyScanResource.equals(other$applyScanResource)) return false;
        final Object this$referenceName = this.getReferenceName();
        final Object other$referenceName = other.getReferenceName();
        if (this$referenceName == null ? other$referenceName != null : !this$referenceName.equals(other$referenceName)) return false;
        final Object this$referenceMobile = this.getReferenceMobile();
        final Object other$referenceMobile = other.getReferenceMobile();
        if (this$referenceMobile == null ? other$referenceMobile != null : !this$referenceMobile.equals(other$referenceMobile)) return false;
        final Object this$referenceCompany = this.getReferenceCompany();
        final Object other$referenceCompany = other.getReferenceCompany();
        if (this$referenceCompany == null ? other$referenceCompany != null : !this$referenceCompany.equals(other$referenceCompany)) return false;
        final Object this$lunarBirthday = this.getLunarBirthday();
        final Object other$lunarBirthday = other.getLunarBirthday();
        if (this$lunarBirthday == null ? other$lunarBirthday != null : !this$lunarBirthday.equals(other$lunarBirthday)) return false;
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
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclareRecordUser;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $formAnswerId = this.getFormAnswerId();
        result = result * PRIME + ($formAnswerId == null ? 43 : $formAnswerId.hashCode());
        final Object $answerType = this.getAnswerType();
        result = result * PRIME + ($answerType == null ? 43 : $answerType.hashCode());
        final Object $mobilePrivate = this.getMobilePrivate();
        result = result * PRIME + ($mobilePrivate == null ? 43 : $mobilePrivate.hashCode());
        final Object $isLunarCalendar = this.getIsLunarCalendar();
        result = result * PRIME + ($isLunarCalendar == null ? 43 : $isLunarCalendar.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $englishName = this.getEnglishName();
        result = result * PRIME + ($englishName == null ? 43 : $englishName.hashCode());
        final Object $firstLetter = this.getFirstLetter();
        result = result * PRIME + ($firstLetter == null ? 43 : $firstLetter.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $mobileAreaCode = this.getMobileAreaCode();
        result = result * PRIME + ($mobileAreaCode == null ? 43 : $mobileAreaCode.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $telephone = this.getTelephone();
        result = result * PRIME + ($telephone == null ? 43 : $telephone.hashCode());
        final Object $fax = this.getFax();
        result = result * PRIME + ($fax == null ? 43 : $fax.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        final Object $wxNo = this.getWxNo();
        result = result * PRIME + ($wxNo == null ? 43 : $wxNo.hashCode());
        final Object $qq = this.getQq();
        result = result * PRIME + ($qq == null ? 43 : $qq.hashCode());
        final Object $nativeCode = this.getNativeCode();
        result = result * PRIME + ($nativeCode == null ? 43 : $nativeCode.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $idPhoto = this.getIdPhoto();
        result = result * PRIME + ($idPhoto == null ? 43 : $idPhoto.hashCode());
        final Object $professional = this.getProfessional();
        result = result * PRIME + ($professional == null ? 43 : $professional.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $socialDuty = this.getSocialDuty();
        result = result * PRIME + ($socialDuty == null ? 43 : $socialDuty.hashCode());
        final Object $birthday = this.getBirthday();
        result = result * PRIME + ($birthday == null ? 43 : $birthday.hashCode());
        final Object $bornPlace = this.getBornPlace();
        result = result * PRIME + ($bornPlace == null ? 43 : $bornPlace.hashCode());
        final Object $nation = this.getNation();
        result = result * PRIME + ($nation == null ? 43 : $nation.hashCode());
        final Object $politicGroup = this.getPoliticGroup();
        result = result * PRIME + ($politicGroup == null ? 43 : $politicGroup.hashCode());
        final Object $education = this.getEducation();
        result = result * PRIME + ($education == null ? 43 : $education.hashCode());
        final Object $colleges = this.getColleges();
        result = result * PRIME + ($colleges == null ? 43 : $colleges.hashCode());
        final Object $interest = this.getInterest();
        result = result * PRIME + ($interest == null ? 43 : $interest.hashCode());
        final Object $wxAvatar = this.getWxAvatar();
        result = result * PRIME + ($wxAvatar == null ? 43 : $wxAvatar.hashCode());
        final Object $zipCode = this.getZipCode();
        result = result * PRIME + ($zipCode == null ? 43 : $zipCode.hashCode());
        final Object $idCardPicFront = this.getIdCardPicFront();
        result = result * PRIME + ($idCardPicFront == null ? 43 : $idCardPicFront.hashCode());
        final Object $idCardPicBack = this.getIdCardPicBack();
        result = result * PRIME + ($idCardPicBack == null ? 43 : $idCardPicBack.hashCode());
        final Object $applyJob = this.getApplyJob();
        result = result * PRIME + ($applyJob == null ? 43 : $applyJob.hashCode());
        final Object $applyScanResource = this.getApplyScanResource();
        result = result * PRIME + ($applyScanResource == null ? 43 : $applyScanResource.hashCode());
        final Object $referenceName = this.getReferenceName();
        result = result * PRIME + ($referenceName == null ? 43 : $referenceName.hashCode());
        final Object $referenceMobile = this.getReferenceMobile();
        result = result * PRIME + ($referenceMobile == null ? 43 : $referenceMobile.hashCode());
        final Object $referenceCompany = this.getReferenceCompany();
        result = result * PRIME + ($referenceCompany == null ? 43 : $referenceCompany.hashCode());
        final Object $lunarBirthday = this.getLunarBirthday();
        result = result * PRIME + ($lunarBirthday == null ? 43 : $lunarBirthday.hashCode());
        final Object $degree = this.getDegree();
        result = result * PRIME + ($degree == null ? 43 : $degree.hashCode());
        final Object $graduateTime = this.getGraduateTime();
        result = result * PRIME + ($graduateTime == null ? 43 : $graduateTime.hashCode());
        final Object $specialStudy = this.getSpecialStudy();
        result = result * PRIME + ($specialStudy == null ? 43 : $specialStudy.hashCode());
        final Object $onJob = this.getOnJob();
        result = result * PRIME + ($onJob == null ? 43 : $onJob.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProjectDeclareRecordUser(id=" + this.getId() + ", shId=" + this.getShId() + ", recordId=" + this.getRecordId() + ", formAnswerId=" + this.getFormAnswerId() + ", answerType=" + this.getAnswerType() + ", username=" + this.getUsername() + ", englishName=" + this.getEnglishName() + ", firstLetter=" + this.getFirstLetter() + ", mobile=" + this.getMobile() + ", mobileAreaCode=" + this.getMobileAreaCode() + ", mobilePrivate=" + this.getMobilePrivate() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", gender=" + this.getGender() + ", telephone=" + this.getTelephone() + ", fax=" + this.getFax() + ", email=" + this.getEmail() + ", wxNo=" + this.getWxNo() + ", qq=" + this.getQq() + ", nativeCode=" + this.getNativeCode() + ", ownAvatar=" + this.getOwnAvatar() + ", idPhoto=" + this.getIdPhoto() + ", professional=" + this.getProfessional() + ", address=" + this.getAddress() + ", idCard=" + this.getIdCard() + ", socialDuty=" + this.getSocialDuty() + ", birthday=" + this.getBirthday() + ", bornPlace=" + this.getBornPlace() + ", nation=" + this.getNation() + ", politicGroup=" + this.getPoliticGroup() + ", education=" + this.getEducation() + ", colleges=" + this.getColleges() + ", interest=" + this.getInterest() + ", wxAvatar=" + this.getWxAvatar() + ", zipCode=" + this.getZipCode() + ", idCardPicFront=" + this.getIdCardPicFront() + ", idCardPicBack=" + this.getIdCardPicBack() + ", applyJob=" + this.getApplyJob() + ", applyScanResource=" + this.getApplyScanResource() + ", referenceName=" + this.getReferenceName() + ", referenceMobile=" + this.getReferenceMobile() + ", referenceCompany=" + this.getReferenceCompany() + ", lunarBirthday=" + this.getLunarBirthday() + ", isLunarCalendar=" + this.getIsLunarCalendar() + ", degree=" + this.getDegree() + ", graduateTime=" + this.getGraduateTime() + ", specialStudy=" + this.getSpecialStudy() + ", onJob=" + this.getOnJob() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
