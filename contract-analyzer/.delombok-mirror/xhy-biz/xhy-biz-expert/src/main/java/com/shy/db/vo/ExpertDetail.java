package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.shy.common.bo.FormFieldBo;
import com.shy.db.bo.LocalDateConverter;
import com.shy.db.dto.UserDto;
import com.shy.common.util.Valid;
import org.hibernate.validator.constraints.Length;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @date 2022/1/25
 * @desc
 */
public class ExpertDetail {
    @NotNull(groups = {Valid.Update.class}, message = "id can\'t be null!")
    @ExcelIgnore
    private Long id;
    @NotNull(groups = {Valid.Update.class}, message = "userId can\'t be null!")
    @ExcelIgnore
    private Long userId;
    /**
     * 专家id
     */
    @ExcelIgnore
    private Long expertId;
    @ExcelIgnore
    private Integer level;
    /**
     * 商会id
     */
    @NotNull(groups = {Valid.Create.class}, message = "shId can\'t be null!")
    @ExcelIgnore
    private Integer shId;
    @ExcelIgnore
    private Integer rowNum;
    /**
     * 用户名称
     */
    @ExcelProperty("姓名")
    @Length(max = 64)
    private String username;
    //    @ExcelProperty("专家分类标签名称")
//    @Length(max = 2)
//    private String levelStr;
    @ExcelProperty("专家分类")
    @Length(max = 100)
    private String classificationTag;
    /**
     * 专家分类标签名称id
     */
    @ExcelIgnore
    private String classificationIds;
    @ExcelIgnore
    private List<Integer> classificationIdList;
    @ExcelIgnore
    private String idPhoto;
    @ExcelIgnore
    private String ownAvatar;
    /**
     * 性别：0 未知， 1男，2 女
     */
    @ExcelProperty("性别")
    @Length(max = 3)
    private String gender;
    /**
     * 籍贯
     */
    @ExcelProperty("籍贯")
    @Length(max = 128)
    private String nativePlace;
    /**
     * 用户手机号码
     */
    @ExcelProperty("手机号")
    @Length(max = 64)
    private String mobile;
    /**
     * 具体通讯地址
     */
    @ExcelProperty("联系地址")
    @Length(max = 255)
    private String address;
    /**
     * 企业名称
     */
    @ExcelProperty("工作单位")
    @Length(max = 255)
    private String companyName;
    /**
     * 企业职务
     */
    @ExcelProperty("单位职务")
    @Length(max = 255)
    private String companyJob;
    @ExcelIgnore
    private Date createTime;
    @ExcelIgnore
    private Date updateTime;
    /**
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @ExcelProperty(value = "出生年月", converter = LocalDateConverter.class)
    private Date birthday;
    /**
     * 民族
     */
    @ExcelProperty("民族")
    @Length(max = 50)
    private String nation;
    /**
     * 政治面貌
     */
    @ExcelProperty("政治面貌")
    @Length(max = 20)
    private String politicGroup;
    /**
     * 身份证号
     */
    @ExcelProperty("身份证号")
    @Length(max = 255)
    private String idCard;
    /**
     * 身份证正面照片
     */
    @ExcelIgnore
    private String idCardPicFront;
    /**
     * 身份证反面照片
     */
    @ExcelIgnore
    private String idCardPicBack;
    /**
     * 学历
     */
    @ExcelProperty("学历")
    @Length(max = 50)
    private String education;
    /**
     * 籍贯行政编码
     */
    @ExcelIgnore
    private String nativeCode;
    /**
     * 毕业院校
     */
    @ExcelProperty("毕业院校")
    @Length(max = 255)
    private String colleges;
    /**
     * 学位
     */
    @ExcelProperty("学位")
    @Length(max = 64)
    private String degree;
    /**
     * 毕业时间
     */
    @ExcelProperty("毕业时间")
    private Date graduateTime;
    /**
     * 所学专业
     */
    @ExcelProperty("所学专业")
    @Length(max = 255)
    private String specialStudy;
    @ExcelProperty("专业特长")
    @Length(max = 255)
    private String specialty;
    /**
     * 从事专业
     */
    @ExcelProperty("从事专业")
    @Length(max = 255)
    private String specialWork;
    /**
     * 从事年限
     */
    @ExcelProperty("从事年限")
    @Length(max = 2)
    private Byte workYears;
    /**
     * 职称
     */
    @ExcelProperty("职称")
    @Length(max = 255)
    private String positionalTitles;
    /**
     * 资格证书
     */
    @ExcelProperty("资格证书")
    @Length(max = 255)
    private String qualification;
    /**
     * 单位类别
     */
    @ExcelProperty("单位类别")
    @Length(max = 64)
    private String companyCategory;
    /**
     * 单位性质
     */
    @ExcelProperty("单位性质")
    @Length(max = 64)
    private String companyNature;
    @ExcelProperty("单位行业")
    @Length(max = 255)
    private String companyIndustry;
    /**
     * 在岗状态
     */
    @ExcelProperty("在岗状态")
    @Length(max = 64)
    private String onJob;
    /**
     * 工作经历
     */
    @ExcelProperty("工作经历")
    @Length(max = 15000)
    private String workExperience;
    /**
     * 业绩成果
     */
    @ExcelProperty("业绩成果")
    @Length(max = 15000)
    private String performanceResults;
    /**
     * 获奖记录
     */
    @ExcelProperty("获奖记录")
    @Length(max = 15000)
    private String awardRecord;
    /**
     * 论著列表
     */
    @ExcelProperty("论著列表")
    @Length(max = 15000)
    private String treatise;
    /**
     * 申报时间
     */
    @ExcelProperty("申报时间")
    private Date declareTime;
    /**
     * 申报专业
     */
    @ExcelProperty("申报专业")
    @Length(max = 64)
    private String declareSpecial;
    /**
     * 申报结果
     */
    @ExcelIgnore
    private Boolean declarePass;
    @ExcelProperty("申报结果")
    private String declarePassed;
    @ExcelIgnore
    private String appendix;
    @ExcelProperty("备注")
    @Length(max = 1024)
    private String note;
    /**
     * 用户信息
     */
    @ExcelIgnore
    private UserDto userInfo;
    @ExcelIgnore
    private Map<String, String> extFieldValues;
    /**
     * 3.1.1以后使用这个字段
     */
    @Transient
    private List<FormFieldBo> fieldAnswers;

    public List<Integer> getClassificationIdList() {
        return this.getClassificationIds() == null ? null : Arrays.stream(this.getClassificationIds().split(",")).map(Integer::valueOf).collect(Collectors.toList());
    }

    public ExpertDetail() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getUserId() {
        return this.userId;
    }

    /**
     * 专家id
     */
    public Long getExpertId() {
        return this.expertId;
    }

    public Integer getLevel() {
        return this.level;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    public Integer getRowNum() {
        return this.rowNum;
    }

    /**
     * 用户名称
     */
    public String getUsername() {
        return this.username;
    }

    public String getClassificationTag() {
        return this.classificationTag;
    }

    /**
     * 专家分类标签名称id
     */
    public String getClassificationIds() {
        return this.classificationIds;
    }

    public String getIdPhoto() {
        return this.idPhoto;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    /**
     * 性别：0 未知， 1男，2 女
     */
    public String getGender() {
        return this.gender;
    }

    /**
     * 籍贯
     */
    public String getNativePlace() {
        return this.nativePlace;
    }

    /**
     * 用户手机号码
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 具体通讯地址
     */
    public String getAddress() {
        return this.address;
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

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     */
    public Date getBirthday() {
        return this.birthday;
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
     * 身份证号
     */
    public String getIdCard() {
        return this.idCard;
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
     * 学历
     */
    public String getEducation() {
        return this.education;
    }

    /**
     * 籍贯行政编码
     */
    public String getNativeCode() {
        return this.nativeCode;
    }

    /**
     * 毕业院校
     */
    public String getColleges() {
        return this.colleges;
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

    public String getSpecialty() {
        return this.specialty;
    }

    /**
     * 从事专业
     */
    public String getSpecialWork() {
        return this.specialWork;
    }

    /**
     * 从事年限
     */
    public Byte getWorkYears() {
        return this.workYears;
    }

    /**
     * 职称
     */
    public String getPositionalTitles() {
        return this.positionalTitles;
    }

    /**
     * 资格证书
     */
    public String getQualification() {
        return this.qualification;
    }

    /**
     * 单位类别
     */
    public String getCompanyCategory() {
        return this.companyCategory;
    }

    /**
     * 单位性质
     */
    public String getCompanyNature() {
        return this.companyNature;
    }

    public String getCompanyIndustry() {
        return this.companyIndustry;
    }

    /**
     * 在岗状态
     */
    public String getOnJob() {
        return this.onJob;
    }

    /**
     * 工作经历
     */
    public String getWorkExperience() {
        return this.workExperience;
    }

    /**
     * 业绩成果
     */
    public String getPerformanceResults() {
        return this.performanceResults;
    }

    /**
     * 获奖记录
     */
    public String getAwardRecord() {
        return this.awardRecord;
    }

    /**
     * 论著列表
     */
    public String getTreatise() {
        return this.treatise;
    }

    /**
     * 申报时间
     */
    public Date getDeclareTime() {
        return this.declareTime;
    }

    /**
     * 申报专业
     */
    public String getDeclareSpecial() {
        return this.declareSpecial;
    }

    /**
     * 申报结果
     */
    public Boolean getDeclarePass() {
        return this.declarePass;
    }

    public String getDeclarePassed() {
        return this.declarePassed;
    }

    public String getAppendix() {
        return this.appendix;
    }

    public String getNote() {
        return this.note;
    }

    /**
     * 用户信息
     */
    public UserDto getUserInfo() {
        return this.userInfo;
    }

    public Map<String, String> getExtFieldValues() {
        return this.extFieldValues;
    }

    /**
     * 3.1.1以后使用这个字段
     */
    public List<FormFieldBo> getFieldAnswers() {
        return this.fieldAnswers;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 专家id
     */
    public void setExpertId(final Long expertId) {
        this.expertId = expertId;
    }

    public void setLevel(final Integer level) {
        this.level = level;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setRowNum(final Integer rowNum) {
        this.rowNum = rowNum;
    }

    /**
     * 用户名称
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    public void setClassificationTag(final String classificationTag) {
        this.classificationTag = classificationTag;
    }

    /**
     * 专家分类标签名称id
     */
    public void setClassificationIds(final String classificationIds) {
        this.classificationIds = classificationIds;
    }

    public void setClassificationIdList(final List<Integer> classificationIdList) {
        this.classificationIdList = classificationIdList;
    }

    public void setIdPhoto(final String idPhoto) {
        this.idPhoto = idPhoto;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    /**
     * 性别：0 未知， 1男，2 女
     */
    public void setGender(final String gender) {
        this.gender = gender;
    }

    /**
     * 籍贯
     */
    public void setNativePlace(final String nativePlace) {
        this.nativePlace = nativePlace;
    }

    /**
     * 用户手机号码
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 具体通讯地址
     */
    public void setAddress(final String address) {
        this.address = address;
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

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    public void setBirthday(final Date birthday) {
        this.birthday = birthday;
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
     * 身份证号
     */
    public void setIdCard(final String idCard) {
        this.idCard = idCard;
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
     * 学历
     */
    public void setEducation(final String education) {
        this.education = education;
    }

    /**
     * 籍贯行政编码
     */
    public void setNativeCode(final String nativeCode) {
        this.nativeCode = nativeCode;
    }

    /**
     * 毕业院校
     */
    public void setColleges(final String colleges) {
        this.colleges = colleges;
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

    public void setSpecialty(final String specialty) {
        this.specialty = specialty;
    }

    /**
     * 从事专业
     */
    public void setSpecialWork(final String specialWork) {
        this.specialWork = specialWork;
    }

    /**
     * 从事年限
     */
    public void setWorkYears(final Byte workYears) {
        this.workYears = workYears;
    }

    /**
     * 职称
     */
    public void setPositionalTitles(final String positionalTitles) {
        this.positionalTitles = positionalTitles;
    }

    /**
     * 资格证书
     */
    public void setQualification(final String qualification) {
        this.qualification = qualification;
    }

    /**
     * 单位类别
     */
    public void setCompanyCategory(final String companyCategory) {
        this.companyCategory = companyCategory;
    }

    /**
     * 单位性质
     */
    public void setCompanyNature(final String companyNature) {
        this.companyNature = companyNature;
    }

    public void setCompanyIndustry(final String companyIndustry) {
        this.companyIndustry = companyIndustry;
    }

    /**
     * 在岗状态
     */
    public void setOnJob(final String onJob) {
        this.onJob = onJob;
    }

    /**
     * 工作经历
     */
    public void setWorkExperience(final String workExperience) {
        this.workExperience = workExperience;
    }

    /**
     * 业绩成果
     */
    public void setPerformanceResults(final String performanceResults) {
        this.performanceResults = performanceResults;
    }

    /**
     * 获奖记录
     */
    public void setAwardRecord(final String awardRecord) {
        this.awardRecord = awardRecord;
    }

    /**
     * 论著列表
     */
    public void setTreatise(final String treatise) {
        this.treatise = treatise;
    }

    /**
     * 申报时间
     */
    public void setDeclareTime(final Date declareTime) {
        this.declareTime = declareTime;
    }

    /**
     * 申报专业
     */
    public void setDeclareSpecial(final String declareSpecial) {
        this.declareSpecial = declareSpecial;
    }

    /**
     * 申报结果
     */
    public void setDeclarePass(final Boolean declarePass) {
        this.declarePass = declarePass;
    }

    public void setDeclarePassed(final String declarePassed) {
        this.declarePassed = declarePassed;
    }

    public void setAppendix(final String appendix) {
        this.appendix = appendix;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    /**
     * 用户信息
     */
    public void setUserInfo(final UserDto userInfo) {
        this.userInfo = userInfo;
    }

    public void setExtFieldValues(final Map<String, String> extFieldValues) {
        this.extFieldValues = extFieldValues;
    }

    /**
     * 3.1.1以后使用这个字段
     */
    public void setFieldAnswers(final List<FormFieldBo> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertDetail)) return false;
        final ExpertDetail other = (ExpertDetail) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$expertId = this.getExpertId();
        final Object other$expertId = other.getExpertId();
        if (this$expertId == null ? other$expertId != null : !this$expertId.equals(other$expertId)) return false;
        final Object this$level = this.getLevel();
        final Object other$level = other.getLevel();
        if (this$level == null ? other$level != null : !this$level.equals(other$level)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$rowNum = this.getRowNum();
        final Object other$rowNum = other.getRowNum();
        if (this$rowNum == null ? other$rowNum != null : !this$rowNum.equals(other$rowNum)) return false;
        final Object this$workYears = this.getWorkYears();
        final Object other$workYears = other.getWorkYears();
        if (this$workYears == null ? other$workYears != null : !this$workYears.equals(other$workYears)) return false;
        final Object this$declarePass = this.getDeclarePass();
        final Object other$declarePass = other.getDeclarePass();
        if (this$declarePass == null ? other$declarePass != null : !this$declarePass.equals(other$declarePass)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$classificationTag = this.getClassificationTag();
        final Object other$classificationTag = other.getClassificationTag();
        if (this$classificationTag == null ? other$classificationTag != null : !this$classificationTag.equals(other$classificationTag)) return false;
        final Object this$classificationIds = this.getClassificationIds();
        final Object other$classificationIds = other.getClassificationIds();
        if (this$classificationIds == null ? other$classificationIds != null : !this$classificationIds.equals(other$classificationIds)) return false;
        final Object this$classificationIdList = this.getClassificationIdList();
        final Object other$classificationIdList = other.getClassificationIdList();
        if (this$classificationIdList == null ? other$classificationIdList != null : !this$classificationIdList.equals(other$classificationIdList)) return false;
        final Object this$idPhoto = this.getIdPhoto();
        final Object other$idPhoto = other.getIdPhoto();
        if (this$idPhoto == null ? other$idPhoto != null : !this$idPhoto.equals(other$idPhoto)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$nativePlace = this.getNativePlace();
        final Object other$nativePlace = other.getNativePlace();
        if (this$nativePlace == null ? other$nativePlace != null : !this$nativePlace.equals(other$nativePlace)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$birthday = this.getBirthday();
        final Object other$birthday = other.getBirthday();
        if (this$birthday == null ? other$birthday != null : !this$birthday.equals(other$birthday)) return false;
        final Object this$nation = this.getNation();
        final Object other$nation = other.getNation();
        if (this$nation == null ? other$nation != null : !this$nation.equals(other$nation)) return false;
        final Object this$politicGroup = this.getPoliticGroup();
        final Object other$politicGroup = other.getPoliticGroup();
        if (this$politicGroup == null ? other$politicGroup != null : !this$politicGroup.equals(other$politicGroup)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$idCardPicFront = this.getIdCardPicFront();
        final Object other$idCardPicFront = other.getIdCardPicFront();
        if (this$idCardPicFront == null ? other$idCardPicFront != null : !this$idCardPicFront.equals(other$idCardPicFront)) return false;
        final Object this$idCardPicBack = this.getIdCardPicBack();
        final Object other$idCardPicBack = other.getIdCardPicBack();
        if (this$idCardPicBack == null ? other$idCardPicBack != null : !this$idCardPicBack.equals(other$idCardPicBack)) return false;
        final Object this$education = this.getEducation();
        final Object other$education = other.getEducation();
        if (this$education == null ? other$education != null : !this$education.equals(other$education)) return false;
        final Object this$nativeCode = this.getNativeCode();
        final Object other$nativeCode = other.getNativeCode();
        if (this$nativeCode == null ? other$nativeCode != null : !this$nativeCode.equals(other$nativeCode)) return false;
        final Object this$colleges = this.getColleges();
        final Object other$colleges = other.getColleges();
        if (this$colleges == null ? other$colleges != null : !this$colleges.equals(other$colleges)) return false;
        final Object this$degree = this.getDegree();
        final Object other$degree = other.getDegree();
        if (this$degree == null ? other$degree != null : !this$degree.equals(other$degree)) return false;
        final Object this$graduateTime = this.getGraduateTime();
        final Object other$graduateTime = other.getGraduateTime();
        if (this$graduateTime == null ? other$graduateTime != null : !this$graduateTime.equals(other$graduateTime)) return false;
        final Object this$specialStudy = this.getSpecialStudy();
        final Object other$specialStudy = other.getSpecialStudy();
        if (this$specialStudy == null ? other$specialStudy != null : !this$specialStudy.equals(other$specialStudy)) return false;
        final Object this$specialty = this.getSpecialty();
        final Object other$specialty = other.getSpecialty();
        if (this$specialty == null ? other$specialty != null : !this$specialty.equals(other$specialty)) return false;
        final Object this$specialWork = this.getSpecialWork();
        final Object other$specialWork = other.getSpecialWork();
        if (this$specialWork == null ? other$specialWork != null : !this$specialWork.equals(other$specialWork)) return false;
        final Object this$positionalTitles = this.getPositionalTitles();
        final Object other$positionalTitles = other.getPositionalTitles();
        if (this$positionalTitles == null ? other$positionalTitles != null : !this$positionalTitles.equals(other$positionalTitles)) return false;
        final Object this$qualification = this.getQualification();
        final Object other$qualification = other.getQualification();
        if (this$qualification == null ? other$qualification != null : !this$qualification.equals(other$qualification)) return false;
        final Object this$companyCategory = this.getCompanyCategory();
        final Object other$companyCategory = other.getCompanyCategory();
        if (this$companyCategory == null ? other$companyCategory != null : !this$companyCategory.equals(other$companyCategory)) return false;
        final Object this$companyNature = this.getCompanyNature();
        final Object other$companyNature = other.getCompanyNature();
        if (this$companyNature == null ? other$companyNature != null : !this$companyNature.equals(other$companyNature)) return false;
        final Object this$companyIndustry = this.getCompanyIndustry();
        final Object other$companyIndustry = other.getCompanyIndustry();
        if (this$companyIndustry == null ? other$companyIndustry != null : !this$companyIndustry.equals(other$companyIndustry)) return false;
        final Object this$onJob = this.getOnJob();
        final Object other$onJob = other.getOnJob();
        if (this$onJob == null ? other$onJob != null : !this$onJob.equals(other$onJob)) return false;
        final Object this$workExperience = this.getWorkExperience();
        final Object other$workExperience = other.getWorkExperience();
        if (this$workExperience == null ? other$workExperience != null : !this$workExperience.equals(other$workExperience)) return false;
        final Object this$performanceResults = this.getPerformanceResults();
        final Object other$performanceResults = other.getPerformanceResults();
        if (this$performanceResults == null ? other$performanceResults != null : !this$performanceResults.equals(other$performanceResults)) return false;
        final Object this$awardRecord = this.getAwardRecord();
        final Object other$awardRecord = other.getAwardRecord();
        if (this$awardRecord == null ? other$awardRecord != null : !this$awardRecord.equals(other$awardRecord)) return false;
        final Object this$treatise = this.getTreatise();
        final Object other$treatise = other.getTreatise();
        if (this$treatise == null ? other$treatise != null : !this$treatise.equals(other$treatise)) return false;
        final Object this$declareTime = this.getDeclareTime();
        final Object other$declareTime = other.getDeclareTime();
        if (this$declareTime == null ? other$declareTime != null : !this$declareTime.equals(other$declareTime)) return false;
        final Object this$declareSpecial = this.getDeclareSpecial();
        final Object other$declareSpecial = other.getDeclareSpecial();
        if (this$declareSpecial == null ? other$declareSpecial != null : !this$declareSpecial.equals(other$declareSpecial)) return false;
        final Object this$declarePassed = this.getDeclarePassed();
        final Object other$declarePassed = other.getDeclarePassed();
        if (this$declarePassed == null ? other$declarePassed != null : !this$declarePassed.equals(other$declarePassed)) return false;
        final Object this$appendix = this.getAppendix();
        final Object other$appendix = other.getAppendix();
        if (this$appendix == null ? other$appendix != null : !this$appendix.equals(other$appendix)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$userInfo = this.getUserInfo();
        final Object other$userInfo = other.getUserInfo();
        if (this$userInfo == null ? other$userInfo != null : !this$userInfo.equals(other$userInfo)) return false;
        final Object this$extFieldValues = this.getExtFieldValues();
        final Object other$extFieldValues = other.getExtFieldValues();
        if (this$extFieldValues == null ? other$extFieldValues != null : !this$extFieldValues.equals(other$extFieldValues)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertDetail;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $expertId = this.getExpertId();
        result = result * PRIME + ($expertId == null ? 43 : $expertId.hashCode());
        final Object $level = this.getLevel();
        result = result * PRIME + ($level == null ? 43 : $level.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $rowNum = this.getRowNum();
        result = result * PRIME + ($rowNum == null ? 43 : $rowNum.hashCode());
        final Object $workYears = this.getWorkYears();
        result = result * PRIME + ($workYears == null ? 43 : $workYears.hashCode());
        final Object $declarePass = this.getDeclarePass();
        result = result * PRIME + ($declarePass == null ? 43 : $declarePass.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $classificationTag = this.getClassificationTag();
        result = result * PRIME + ($classificationTag == null ? 43 : $classificationTag.hashCode());
        final Object $classificationIds = this.getClassificationIds();
        result = result * PRIME + ($classificationIds == null ? 43 : $classificationIds.hashCode());
        final Object $classificationIdList = this.getClassificationIdList();
        result = result * PRIME + ($classificationIdList == null ? 43 : $classificationIdList.hashCode());
        final Object $idPhoto = this.getIdPhoto();
        result = result * PRIME + ($idPhoto == null ? 43 : $idPhoto.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $nativePlace = this.getNativePlace();
        result = result * PRIME + ($nativePlace == null ? 43 : $nativePlace.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $birthday = this.getBirthday();
        result = result * PRIME + ($birthday == null ? 43 : $birthday.hashCode());
        final Object $nation = this.getNation();
        result = result * PRIME + ($nation == null ? 43 : $nation.hashCode());
        final Object $politicGroup = this.getPoliticGroup();
        result = result * PRIME + ($politicGroup == null ? 43 : $politicGroup.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $idCardPicFront = this.getIdCardPicFront();
        result = result * PRIME + ($idCardPicFront == null ? 43 : $idCardPicFront.hashCode());
        final Object $idCardPicBack = this.getIdCardPicBack();
        result = result * PRIME + ($idCardPicBack == null ? 43 : $idCardPicBack.hashCode());
        final Object $education = this.getEducation();
        result = result * PRIME + ($education == null ? 43 : $education.hashCode());
        final Object $nativeCode = this.getNativeCode();
        result = result * PRIME + ($nativeCode == null ? 43 : $nativeCode.hashCode());
        final Object $colleges = this.getColleges();
        result = result * PRIME + ($colleges == null ? 43 : $colleges.hashCode());
        final Object $degree = this.getDegree();
        result = result * PRIME + ($degree == null ? 43 : $degree.hashCode());
        final Object $graduateTime = this.getGraduateTime();
        result = result * PRIME + ($graduateTime == null ? 43 : $graduateTime.hashCode());
        final Object $specialStudy = this.getSpecialStudy();
        result = result * PRIME + ($specialStudy == null ? 43 : $specialStudy.hashCode());
        final Object $specialty = this.getSpecialty();
        result = result * PRIME + ($specialty == null ? 43 : $specialty.hashCode());
        final Object $specialWork = this.getSpecialWork();
        result = result * PRIME + ($specialWork == null ? 43 : $specialWork.hashCode());
        final Object $positionalTitles = this.getPositionalTitles();
        result = result * PRIME + ($positionalTitles == null ? 43 : $positionalTitles.hashCode());
        final Object $qualification = this.getQualification();
        result = result * PRIME + ($qualification == null ? 43 : $qualification.hashCode());
        final Object $companyCategory = this.getCompanyCategory();
        result = result * PRIME + ($companyCategory == null ? 43 : $companyCategory.hashCode());
        final Object $companyNature = this.getCompanyNature();
        result = result * PRIME + ($companyNature == null ? 43 : $companyNature.hashCode());
        final Object $companyIndustry = this.getCompanyIndustry();
        result = result * PRIME + ($companyIndustry == null ? 43 : $companyIndustry.hashCode());
        final Object $onJob = this.getOnJob();
        result = result * PRIME + ($onJob == null ? 43 : $onJob.hashCode());
        final Object $workExperience = this.getWorkExperience();
        result = result * PRIME + ($workExperience == null ? 43 : $workExperience.hashCode());
        final Object $performanceResults = this.getPerformanceResults();
        result = result * PRIME + ($performanceResults == null ? 43 : $performanceResults.hashCode());
        final Object $awardRecord = this.getAwardRecord();
        result = result * PRIME + ($awardRecord == null ? 43 : $awardRecord.hashCode());
        final Object $treatise = this.getTreatise();
        result = result * PRIME + ($treatise == null ? 43 : $treatise.hashCode());
        final Object $declareTime = this.getDeclareTime();
        result = result * PRIME + ($declareTime == null ? 43 : $declareTime.hashCode());
        final Object $declareSpecial = this.getDeclareSpecial();
        result = result * PRIME + ($declareSpecial == null ? 43 : $declareSpecial.hashCode());
        final Object $declarePassed = this.getDeclarePassed();
        result = result * PRIME + ($declarePassed == null ? 43 : $declarePassed.hashCode());
        final Object $appendix = this.getAppendix();
        result = result * PRIME + ($appendix == null ? 43 : $appendix.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $userInfo = this.getUserInfo();
        result = result * PRIME + ($userInfo == null ? 43 : $userInfo.hashCode());
        final Object $extFieldValues = this.getExtFieldValues();
        result = result * PRIME + ($extFieldValues == null ? 43 : $extFieldValues.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertDetail(id=" + this.getId() + ", userId=" + this.getUserId() + ", expertId=" + this.getExpertId() + ", level=" + this.getLevel() + ", shId=" + this.getShId() + ", rowNum=" + this.getRowNum() + ", username=" + this.getUsername() + ", classificationTag=" + this.getClassificationTag() + ", classificationIds=" + this.getClassificationIds() + ", classificationIdList=" + this.getClassificationIdList() + ", idPhoto=" + this.getIdPhoto() + ", ownAvatar=" + this.getOwnAvatar() + ", gender=" + this.getGender() + ", nativePlace=" + this.getNativePlace() + ", mobile=" + this.getMobile() + ", address=" + this.getAddress() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", birthday=" + this.getBirthday() + ", nation=" + this.getNation() + ", politicGroup=" + this.getPoliticGroup() + ", idCard=" + this.getIdCard() + ", idCardPicFront=" + this.getIdCardPicFront() + ", idCardPicBack=" + this.getIdCardPicBack() + ", education=" + this.getEducation() + ", nativeCode=" + this.getNativeCode() + ", colleges=" + this.getColleges() + ", degree=" + this.getDegree() + ", graduateTime=" + this.getGraduateTime() + ", specialStudy=" + this.getSpecialStudy() + ", specialty=" + this.getSpecialty() + ", specialWork=" + this.getSpecialWork() + ", workYears=" + this.getWorkYears() + ", positionalTitles=" + this.getPositionalTitles() + ", qualification=" + this.getQualification() + ", companyCategory=" + this.getCompanyCategory() + ", companyNature=" + this.getCompanyNature() + ", companyIndustry=" + this.getCompanyIndustry() + ", onJob=" + this.getOnJob() + ", workExperience=" + this.getWorkExperience() + ", performanceResults=" + this.getPerformanceResults() + ", awardRecord=" + this.getAwardRecord() + ", treatise=" + this.getTreatise() + ", declareTime=" + this.getDeclareTime() + ", declareSpecial=" + this.getDeclareSpecial() + ", declarePass=" + this.getDeclarePass() + ", declarePassed=" + this.getDeclarePassed() + ", appendix=" + this.getAppendix() + ", note=" + this.getNote() + ", userInfo=" + this.getUserInfo() + ", extFieldValues=" + this.getExtFieldValues() + ", fieldAnswers=" + this.getFieldAnswers() + ")";
    }
}
