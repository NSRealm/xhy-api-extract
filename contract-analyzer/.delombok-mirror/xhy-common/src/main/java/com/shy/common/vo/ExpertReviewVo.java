package com.shy.common.vo;

import java.util.Date;

/**
 * 专家评审项目申报数据传输类
 */
public class ExpertReviewVo {
    /**
     * 专家分配的项目申报id
     */
    private Long expertRecordId;
    /**
     * 项目申报记录id
     */
    private Long declarationRecordId;
    /**
     * 用户id
     */
    private Long userId;
    private Long processLogId;
    /**
     * 专家id
     */
    private Long expertId;
    private String username;
    private String mobile;
    private String education;
    private String gender;
    private java.sql.Date birthday;
    private String companyName;
    private String companyJob;
    private String specialStudy;
    private String specialWork;
    private String positionalTitles;
    private String qualification;
    private String idPhoto;
    private String ownAvatar;
    private Date declareTime;
    private Integer sortOrder;
    private Integer level;
    private Integer age;
    private String tagNames;
    /**
     * 评分
     */
    private Double reviewScore;
    /**
     * 评审意见
     */
    private String reviewComments;
    //评审表单ID
    private Long reviewFormId;
    /**
     * 评审人状态 0 待审核 -1 不通过 1 通过
     */
    private Integer reviewStatus = 0;

    /**
     * 专家分配的项目申报id
     */
    public void setExpertRecordId(final Long expertRecordId) {
        this.expertRecordId = expertRecordId;
    }

    /**
     * 项目申报记录id
     */
    public void setDeclarationRecordId(final Long declarationRecordId) {
        this.declarationRecordId = declarationRecordId;
    }

    /**
     * 用户id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setProcessLogId(final Long processLogId) {
        this.processLogId = processLogId;
    }

    /**
     * 专家id
     */
    public void setExpertId(final Long expertId) {
        this.expertId = expertId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setEducation(final String education) {
        this.education = education;
    }

    public void setGender(final String gender) {
        this.gender = gender;
    }

    public void setBirthday(final java.sql.Date birthday) {
        this.birthday = birthday;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setSpecialStudy(final String specialStudy) {
        this.specialStudy = specialStudy;
    }

    public void setSpecialWork(final String specialWork) {
        this.specialWork = specialWork;
    }

    public void setPositionalTitles(final String positionalTitles) {
        this.positionalTitles = positionalTitles;
    }

    public void setQualification(final String qualification) {
        this.qualification = qualification;
    }

    public void setIdPhoto(final String idPhoto) {
        this.idPhoto = idPhoto;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setDeclareTime(final Date declareTime) {
        this.declareTime = declareTime;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setLevel(final Integer level) {
        this.level = level;
    }

    public void setAge(final Integer age) {
        this.age = age;
    }

    public void setTagNames(final String tagNames) {
        this.tagNames = tagNames;
    }

    /**
     * 评分
     */
    public void setReviewScore(final Double reviewScore) {
        this.reviewScore = reviewScore;
    }

    /**
     * 评审意见
     */
    public void setReviewComments(final String reviewComments) {
        this.reviewComments = reviewComments;
    }

    public void setReviewFormId(final Long reviewFormId) {
        this.reviewFormId = reviewFormId;
    }

    /**
     * 评审人状态 0 待审核 -1 不通过 1 通过
     */
    public void setReviewStatus(final Integer reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    /**
     * 专家分配的项目申报id
     */
    public Long getExpertRecordId() {
        return this.expertRecordId;
    }

    /**
     * 项目申报记录id
     */
    public Long getDeclarationRecordId() {
        return this.declarationRecordId;
    }

    /**
     * 用户id
     */
    public Long getUserId() {
        return this.userId;
    }

    public Long getProcessLogId() {
        return this.processLogId;
    }

    /**
     * 专家id
     */
    public Long getExpertId() {
        return this.expertId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getEducation() {
        return this.education;
    }

    public String getGender() {
        return this.gender;
    }

    public java.sql.Date getBirthday() {
        return this.birthday;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getSpecialStudy() {
        return this.specialStudy;
    }

    public String getSpecialWork() {
        return this.specialWork;
    }

    public String getPositionalTitles() {
        return this.positionalTitles;
    }

    public String getQualification() {
        return this.qualification;
    }

    public String getIdPhoto() {
        return this.idPhoto;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public Date getDeclareTime() {
        return this.declareTime;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Integer getLevel() {
        return this.level;
    }

    public Integer getAge() {
        return this.age;
    }

    public String getTagNames() {
        return this.tagNames;
    }

    /**
     * 评分
     */
    public Double getReviewScore() {
        return this.reviewScore;
    }

    /**
     * 评审意见
     */
    public String getReviewComments() {
        return this.reviewComments;
    }

    public Long getReviewFormId() {
        return this.reviewFormId;
    }

    /**
     * 评审人状态 0 待审核 -1 不通过 1 通过
     */
    public Integer getReviewStatus() {
        return this.reviewStatus;
    }
}
