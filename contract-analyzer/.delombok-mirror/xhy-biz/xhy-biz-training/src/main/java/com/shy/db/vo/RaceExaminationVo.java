package com.shy.db.vo;

import java.util.Date;

public class RaceExaminationVo {
    /**
     * 考试id
     */
    private Long examinationId;
    /**
     * 商会id
     */
    private Integer shId;
    /**
     * 考试名称
     */
    private String title;
    /**
     * 考试配图（thumb_img）
     */
    private String thumbImg;
    /**
     * 考试简介
     */
    private String description;
    /**
     * 正式考试抽题的题库id，多个题库逗号分隔
     */
    private String questionnaireId;
    /**
     * 满分
     */
    private Integer fullCredit;
    /**
     * 及格分
     */
    private Integer passCredit;
    /**
     * 考试时限
     */
    private Integer timeLimit;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 更新时间
     */
    private Date updateTime;
    /**
     * 考试类型 1 正常考试  2 知识竞赛的考试
     */
    private Integer type;
    /**
     * 考试轮次排序号
     */
    private Integer sortOrder;
    /**
     * 参加次数
     */
    private Integer partakeNum;
    /**
     * 通过次数
     */
    private Integer passNum;

    /**
     * 考试id
     */
    public void setExaminationId(final Long examinationId) {
        this.examinationId = examinationId;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 考试名称
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 考试配图（thumb_img）
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 考试简介
     */
    public void setDescription(final String description) {
        this.description = description;
    }

    /**
     * 正式考试抽题的题库id，多个题库逗号分隔
     */
    public void setQuestionnaireId(final String questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    /**
     * 满分
     */
    public void setFullCredit(final Integer fullCredit) {
        this.fullCredit = fullCredit;
    }

    /**
     * 及格分
     */
    public void setPassCredit(final Integer passCredit) {
        this.passCredit = passCredit;
    }

    /**
     * 考试时限
     */
    public void setTimeLimit(final Integer timeLimit) {
        this.timeLimit = timeLimit;
    }

    /**
     * 创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 更新时间
     */
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 考试类型 1 正常考试  2 知识竞赛的考试
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 考试轮次排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 参加次数
     */
    public void setPartakeNum(final Integer partakeNum) {
        this.partakeNum = partakeNum;
    }

    /**
     * 通过次数
     */
    public void setPassNum(final Integer passNum) {
        this.passNum = passNum;
    }

    /**
     * 考试id
     */
    public Long getExaminationId() {
        return this.examinationId;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 考试名称
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 考试配图（thumb_img）
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 考试简介
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * 正式考试抽题的题库id，多个题库逗号分隔
     */
    public String getQuestionnaireId() {
        return this.questionnaireId;
    }

    /**
     * 满分
     */
    public Integer getFullCredit() {
        return this.fullCredit;
    }

    /**
     * 及格分
     */
    public Integer getPassCredit() {
        return this.passCredit;
    }

    /**
     * 考试时限
     */
    public Integer getTimeLimit() {
        return this.timeLimit;
    }

    /**
     * 创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 更新时间
     */
    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 考试类型 1 正常考试  2 知识竞赛的考试
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 考试轮次排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 参加次数
     */
    public Integer getPartakeNum() {
        return this.partakeNum;
    }

    /**
     * 通过次数
     */
    public Integer getPassNum() {
        return this.passNum;
    }
}
