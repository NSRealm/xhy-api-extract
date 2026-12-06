package com.shy.db.vo;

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
     * 用户id
     */
    private Long userId;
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
    private String mark;
    /**
     * 评审意见
     */
    private String reviewComments;
    /**
     * 附件
     */
    private String attachment;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 修改时间
     */
    private Date updateTime;
    /**
     * 逻辑删除
     */
    private Boolean deleted;

    /**
     * 专家分配的项目申报id
     */
    public void setExpertRecordId(final Long expertRecordId) {
        this.expertRecordId = expertRecordId;
    }

    /**
     * 用户id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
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
    public void setMark(final String mark) {
        this.mark = mark;
    }

    /**
     * 评审意见
     */
    public void setReviewComments(final String reviewComments) {
        this.reviewComments = reviewComments;
    }

    /**
     * 附件
     */
    public void setAttachment(final String attachment) {
        this.attachment = attachment;
    }

    /**
     * 创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 修改时间
     */
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 逻辑删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 专家分配的项目申报id
     */
    public Long getExpertRecordId() {
        return this.expertRecordId;
    }

    /**
     * 用户id
     */
    public Long getUserId() {
        return this.userId;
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
    public String getMark() {
        return this.mark;
    }

    /**
     * 评审意见
     */
    public String getReviewComments() {
        return this.reviewComments;
    }

    /**
     * 附件
     */
    public String getAttachment() {
        return this.attachment;
    }

    /**
     * 创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 修改时间
     */
    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 逻辑删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }
}
