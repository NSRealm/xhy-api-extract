package com.shy.db.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.shy.common.annotation.Ignore;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.PractitionerInfo;
import com.shy.db.entity.XhyMember;
import com.shy.db.vo.ExpertDetail;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class PersonVo {
    private Integer rowIndex;
    /**
     * userId
     */
    @Ignore
    private Long id;
    @Ignore
    private Long userId;
    @NotNull(message = "商会id不能为空")
    @Ignore
    private Integer shId;
    @Ignore
    private Long companyId;
    /**
     * 用户关联会员单位时 用的 会员的memberId
     */
    @Ignore
    private Long companyMemberId;
    private String username;
    private String specialWork;
    private String englishName;
    @NotBlank(message = "手机号不能为空")
    private String mobile;
    @Ignore
    private Integer mobilePrivate;
    private String companyName;
    private String companyJob;
    private String positionalTitles;
    private String gender;
    private String telephone;
    private String fax;
    private String email;
    private String wxNo;
    private String qq;
    private String nativeCode;
    private String ownAvatar;
    private String idPhoto;
    private String professional;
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
    private String idCard;
    private String socialDuty;
    private String note;
    @Ignore
    private Integer isAdmin;
    /**
     * 是否接收通知 0不接受 1接收入会通知 2 接收缴费通知 3全部接收
     */
    @Ignore
    private Integer receiveSms;
    /**
     * 管理员的分会id
     */
    @Ignore
    private Integer adminBranch;
    /**
     * 拓展字段.3.1.1弃用
     */
    @Ignore
    private Map<String, String> userExpandFieldValue;
    /**
     * 3.1.1以后使用这个字段
     */
    @Transient
    private List<FormFieldBo> fieldAnswers;
    /**
     * 从业字段
     */
    @Ignore
    private List<PractitionerInfo> practitionerInfos;
    /**
     * 生日
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate birthday;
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
    @Ignore
    private Date createTime;
    @Ignore
    private Date updateTime;
    /**
     * 生日，用户输入，九月十三，用于统计生日提醒
     */
    private String lunarBirthday;
    /**
     * 1-为阴历生日，0-阳历生日，默认是阳历
     */
    @Ignore
    private Integer isLunarCalendar;
    @Ignore
    private List<XhyMember> memberInfos;
    //专家信息
    @Ignore
    private ExpertDetail expertDetail;

    public PersonVo() {
    }

    public Integer getRowIndex() {
        return this.rowIndex;
    }

    /**
     * userId
     */
    public Long getId() {
        return this.id;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 用户关联会员单位时 用的 会员的memberId
     */
    public Long getCompanyMemberId() {
        return this.companyMemberId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getSpecialWork() {
        return this.specialWork;
    }

    public String getEnglishName() {
        return this.englishName;
    }

    public String getMobile() {
        return this.mobile;
    }

    public Integer getMobilePrivate() {
        return this.mobilePrivate;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getPositionalTitles() {
        return this.positionalTitles;
    }

    public String getGender() {
        return this.gender;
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

    public String getNativeCode() {
        return this.nativeCode;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public String getIdPhoto() {
        return this.idPhoto;
    }

    public String getProfessional() {
        return this.professional;
    }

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

    public String getIdCard() {
        return this.idCard;
    }

    public String getSocialDuty() {
        return this.socialDuty;
    }

    public String getNote() {
        return this.note;
    }

    public Integer getIsAdmin() {
        return this.isAdmin;
    }

    /**
     * 是否接收通知 0不接受 1接收入会通知 2 接收缴费通知 3全部接收
     */
    public Integer getReceiveSms() {
        return this.receiveSms;
    }

    /**
     * 管理员的分会id
     */
    public Integer getAdminBranch() {
        return this.adminBranch;
    }

    /**
     * 拓展字段.3.1.1弃用
     */
    public Map<String, String> getUserExpandFieldValue() {
        return this.userExpandFieldValue;
    }

    /**
     * 3.1.1以后使用这个字段
     */
    public List<FormFieldBo> getFieldAnswers() {
        return this.fieldAnswers;
    }

    /**
     * 从业字段
     */
    public List<PractitionerInfo> getPractitionerInfos() {
        return this.practitionerInfos;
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

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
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

    public List<XhyMember> getMemberInfos() {
        return this.memberInfos;
    }

    public ExpertDetail getExpertDetail() {
        return this.expertDetail;
    }

    public void setRowIndex(final Integer rowIndex) {
        this.rowIndex = rowIndex;
    }

    /**
     * userId
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 用户关联会员单位时 用的 会员的memberId
     */
    public void setCompanyMemberId(final Long companyMemberId) {
        this.companyMemberId = companyMemberId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setSpecialWork(final String specialWork) {
        this.specialWork = specialWork;
    }

    public void setEnglishName(final String englishName) {
        this.englishName = englishName;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setMobilePrivate(final Integer mobilePrivate) {
        this.mobilePrivate = mobilePrivate;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setPositionalTitles(final String positionalTitles) {
        this.positionalTitles = positionalTitles;
    }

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

    public void setNativeCode(final String nativeCode) {
        this.nativeCode = nativeCode;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setIdPhoto(final String idPhoto) {
        this.idPhoto = idPhoto;
    }

    public void setProfessional(final String professional) {
        this.professional = professional;
    }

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

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    public void setSocialDuty(final String socialDuty) {
        this.socialDuty = socialDuty;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setIsAdmin(final Integer isAdmin) {
        this.isAdmin = isAdmin;
    }

    /**
     * 是否接收通知 0不接受 1接收入会通知 2 接收缴费通知 3全部接收
     */
    public void setReceiveSms(final Integer receiveSms) {
        this.receiveSms = receiveSms;
    }

    /**
     * 管理员的分会id
     */
    public void setAdminBranch(final Integer adminBranch) {
        this.adminBranch = adminBranch;
    }

    /**
     * 拓展字段.3.1.1弃用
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

    /**
     * 从业字段
     */
    public void setPractitionerInfos(final List<PractitionerInfo> practitionerInfos) {
        this.practitionerInfos = practitionerInfos;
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

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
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

    public void setMemberInfos(final List<XhyMember> memberInfos) {
        this.memberInfos = memberInfos;
    }

    public void setExpertDetail(final ExpertDetail expertDetail) {
        this.expertDetail = expertDetail;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PersonVo)) return false;
        final PersonVo other = (PersonVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$rowIndex = this.getRowIndex();
        final Object other$rowIndex = other.getRowIndex();
        if (this$rowIndex == null ? other$rowIndex != null : !this$rowIndex.equals(other$rowIndex)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$companyMemberId = this.getCompanyMemberId();
        final Object other$companyMemberId = other.getCompanyMemberId();
        if (this$companyMemberId == null ? other$companyMemberId != null : !this$companyMemberId.equals(other$companyMemberId)) return false;
        final Object this$mobilePrivate = this.getMobilePrivate();
        final Object other$mobilePrivate = other.getMobilePrivate();
        if (this$mobilePrivate == null ? other$mobilePrivate != null : !this$mobilePrivate.equals(other$mobilePrivate)) return false;
        final Object this$isAdmin = this.getIsAdmin();
        final Object other$isAdmin = other.getIsAdmin();
        if (this$isAdmin == null ? other$isAdmin != null : !this$isAdmin.equals(other$isAdmin)) return false;
        final Object this$receiveSms = this.getReceiveSms();
        final Object other$receiveSms = other.getReceiveSms();
        if (this$receiveSms == null ? other$receiveSms != null : !this$receiveSms.equals(other$receiveSms)) return false;
        final Object this$adminBranch = this.getAdminBranch();
        final Object other$adminBranch = other.getAdminBranch();
        if (this$adminBranch == null ? other$adminBranch != null : !this$adminBranch.equals(other$adminBranch)) return false;
        final Object this$isLunarCalendar = this.getIsLunarCalendar();
        final Object other$isLunarCalendar = other.getIsLunarCalendar();
        if (this$isLunarCalendar == null ? other$isLunarCalendar != null : !this$isLunarCalendar.equals(other$isLunarCalendar)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$specialWork = this.getSpecialWork();
        final Object other$specialWork = other.getSpecialWork();
        if (this$specialWork == null ? other$specialWork != null : !this$specialWork.equals(other$specialWork)) return false;
        final Object this$englishName = this.getEnglishName();
        final Object other$englishName = other.getEnglishName();
        if (this$englishName == null ? other$englishName != null : !this$englishName.equals(other$englishName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$positionalTitles = this.getPositionalTitles();
        final Object other$positionalTitles = other.getPositionalTitles();
        if (this$positionalTitles == null ? other$positionalTitles != null : !this$positionalTitles.equals(other$positionalTitles)) return false;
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
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$socialDuty = this.getSocialDuty();
        final Object other$socialDuty = other.getSocialDuty();
        if (this$socialDuty == null ? other$socialDuty != null : !this$socialDuty.equals(other$socialDuty)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$userExpandFieldValue = this.getUserExpandFieldValue();
        final Object other$userExpandFieldValue = other.getUserExpandFieldValue();
        if (this$userExpandFieldValue == null ? other$userExpandFieldValue != null : !this$userExpandFieldValue.equals(other$userExpandFieldValue)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        final Object this$practitionerInfos = this.getPractitionerInfos();
        final Object other$practitionerInfos = other.getPractitionerInfos();
        if (this$practitionerInfos == null ? other$practitionerInfos != null : !this$practitionerInfos.equals(other$practitionerInfos)) return false;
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
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$lunarBirthday = this.getLunarBirthday();
        final Object other$lunarBirthday = other.getLunarBirthday();
        if (this$lunarBirthday == null ? other$lunarBirthday != null : !this$lunarBirthday.equals(other$lunarBirthday)) return false;
        final Object this$memberInfos = this.getMemberInfos();
        final Object other$memberInfos = other.getMemberInfos();
        if (this$memberInfos == null ? other$memberInfos != null : !this$memberInfos.equals(other$memberInfos)) return false;
        final Object this$expertDetail = this.getExpertDetail();
        final Object other$expertDetail = other.getExpertDetail();
        if (this$expertDetail == null ? other$expertDetail != null : !this$expertDetail.equals(other$expertDetail)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PersonVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $rowIndex = this.getRowIndex();
        result = result * PRIME + ($rowIndex == null ? 43 : $rowIndex.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $companyMemberId = this.getCompanyMemberId();
        result = result * PRIME + ($companyMemberId == null ? 43 : $companyMemberId.hashCode());
        final Object $mobilePrivate = this.getMobilePrivate();
        result = result * PRIME + ($mobilePrivate == null ? 43 : $mobilePrivate.hashCode());
        final Object $isAdmin = this.getIsAdmin();
        result = result * PRIME + ($isAdmin == null ? 43 : $isAdmin.hashCode());
        final Object $receiveSms = this.getReceiveSms();
        result = result * PRIME + ($receiveSms == null ? 43 : $receiveSms.hashCode());
        final Object $adminBranch = this.getAdminBranch();
        result = result * PRIME + ($adminBranch == null ? 43 : $adminBranch.hashCode());
        final Object $isLunarCalendar = this.getIsLunarCalendar();
        result = result * PRIME + ($isLunarCalendar == null ? 43 : $isLunarCalendar.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $specialWork = this.getSpecialWork();
        result = result * PRIME + ($specialWork == null ? 43 : $specialWork.hashCode());
        final Object $englishName = this.getEnglishName();
        result = result * PRIME + ($englishName == null ? 43 : $englishName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $positionalTitles = this.getPositionalTitles();
        result = result * PRIME + ($positionalTitles == null ? 43 : $positionalTitles.hashCode());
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
        final Object $degree = this.getDegree();
        result = result * PRIME + ($degree == null ? 43 : $degree.hashCode());
        final Object $graduateTime = this.getGraduateTime();
        result = result * PRIME + ($graduateTime == null ? 43 : $graduateTime.hashCode());
        final Object $specialStudy = this.getSpecialStudy();
        result = result * PRIME + ($specialStudy == null ? 43 : $specialStudy.hashCode());
        final Object $onJob = this.getOnJob();
        result = result * PRIME + ($onJob == null ? 43 : $onJob.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $socialDuty = this.getSocialDuty();
        result = result * PRIME + ($socialDuty == null ? 43 : $socialDuty.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $userExpandFieldValue = this.getUserExpandFieldValue();
        result = result * PRIME + ($userExpandFieldValue == null ? 43 : $userExpandFieldValue.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        final Object $practitionerInfos = this.getPractitionerInfos();
        result = result * PRIME + ($practitionerInfos == null ? 43 : $practitionerInfos.hashCode());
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
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $lunarBirthday = this.getLunarBirthday();
        result = result * PRIME + ($lunarBirthday == null ? 43 : $lunarBirthday.hashCode());
        final Object $memberInfos = this.getMemberInfos();
        result = result * PRIME + ($memberInfos == null ? 43 : $memberInfos.hashCode());
        final Object $expertDetail = this.getExpertDetail();
        result = result * PRIME + ($expertDetail == null ? 43 : $expertDetail.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PersonVo(rowIndex=" + this.getRowIndex() + ", id=" + this.getId() + ", userId=" + this.getUserId() + ", shId=" + this.getShId() + ", companyId=" + this.getCompanyId() + ", companyMemberId=" + this.getCompanyMemberId() + ", username=" + this.getUsername() + ", specialWork=" + this.getSpecialWork() + ", englishName=" + this.getEnglishName() + ", mobile=" + this.getMobile() + ", mobilePrivate=" + this.getMobilePrivate() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", positionalTitles=" + this.getPositionalTitles() + ", gender=" + this.getGender() + ", telephone=" + this.getTelephone() + ", fax=" + this.getFax() + ", email=" + this.getEmail() + ", wxNo=" + this.getWxNo() + ", qq=" + this.getQq() + ", nativeCode=" + this.getNativeCode() + ", ownAvatar=" + this.getOwnAvatar() + ", idPhoto=" + this.getIdPhoto() + ", professional=" + this.getProfessional() + ", address=" + this.getAddress() + ", degree=" + this.getDegree() + ", graduateTime=" + this.getGraduateTime() + ", specialStudy=" + this.getSpecialStudy() + ", onJob=" + this.getOnJob() + ", idCard=" + this.getIdCard() + ", socialDuty=" + this.getSocialDuty() + ", note=" + this.getNote() + ", isAdmin=" + this.getIsAdmin() + ", receiveSms=" + this.getReceiveSms() + ", adminBranch=" + this.getAdminBranch() + ", userExpandFieldValue=" + this.getUserExpandFieldValue() + ", fieldAnswers=" + this.getFieldAnswers() + ", practitionerInfos=" + this.getPractitionerInfos() + ", birthday=" + this.getBirthday() + ", bornPlace=" + this.getBornPlace() + ", nation=" + this.getNation() + ", politicGroup=" + this.getPoliticGroup() + ", education=" + this.getEducation() + ", colleges=" + this.getColleges() + ", interest=" + this.getInterest() + ", wxAvatar=" + this.getWxAvatar() + ", zipCode=" + this.getZipCode() + ", idCardPicFront=" + this.getIdCardPicFront() + ", idCardPicBack=" + this.getIdCardPicBack() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", lunarBirthday=" + this.getLunarBirthday() + ", isLunarCalendar=" + this.getIsLunarCalendar() + ", memberInfos=" + this.getMemberInfos() + ", expertDetail=" + this.getExpertDetail() + ")";
    }
}
