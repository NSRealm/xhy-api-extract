package com.shy.db.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 试卷列表展示对象。
 */
public class ExamPaperListVo implements Serializable {
    private Long id;
    private String title;
    /**
     * 组卷方式 1随机抽取 2手动选题
     */
    private Integer composeType;
    private Integer fullCredit;
    private Integer passCredit;
    /**
     * 来源题库id，多个逗号分隔
     */
    private String questionnaireId;
    /**
     * 试卷固定题目数量
     */
    private Integer questionCount;
    private Date updateTime;
    private static final long serialVersionUID = 1L;

    public ExamPaperListVo() {
    }

    public Long getId() {
        return this.id;
    }

    public String getTitle() {
        return this.title;
    }

    /**
     * 组卷方式 1随机抽取 2手动选题
     */
    public Integer getComposeType() {
        return this.composeType;
    }

    public Integer getFullCredit() {
        return this.fullCredit;
    }

    public Integer getPassCredit() {
        return this.passCredit;
    }

    /**
     * 来源题库id，多个逗号分隔
     */
    public String getQuestionnaireId() {
        return this.questionnaireId;
    }

    /**
     * 试卷固定题目数量
     */
    public Integer getQuestionCount() {
        return this.questionCount;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 组卷方式 1随机抽取 2手动选题
     */
    public void setComposeType(final Integer composeType) {
        this.composeType = composeType;
    }

    public void setFullCredit(final Integer fullCredit) {
        this.fullCredit = fullCredit;
    }

    public void setPassCredit(final Integer passCredit) {
        this.passCredit = passCredit;
    }

    /**
     * 来源题库id，多个逗号分隔
     */
    public void setQuestionnaireId(final String questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    /**
     * 试卷固定题目数量
     */
    public void setQuestionCount(final Integer questionCount) {
        this.questionCount = questionCount;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExamPaperListVo)) return false;
        final ExamPaperListVo other = (ExamPaperListVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$composeType = this.getComposeType();
        final Object other$composeType = other.getComposeType();
        if (this$composeType == null ? other$composeType != null : !this$composeType.equals(other$composeType)) return false;
        final Object this$fullCredit = this.getFullCredit();
        final Object other$fullCredit = other.getFullCredit();
        if (this$fullCredit == null ? other$fullCredit != null : !this$fullCredit.equals(other$fullCredit)) return false;
        final Object this$passCredit = this.getPassCredit();
        final Object other$passCredit = other.getPassCredit();
        if (this$passCredit == null ? other$passCredit != null : !this$passCredit.equals(other$passCredit)) return false;
        final Object this$questionCount = this.getQuestionCount();
        final Object other$questionCount = other.getQuestionCount();
        if (this$questionCount == null ? other$questionCount != null : !this$questionCount.equals(other$questionCount)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExamPaperListVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $composeType = this.getComposeType();
        result = result * PRIME + ($composeType == null ? 43 : $composeType.hashCode());
        final Object $fullCredit = this.getFullCredit();
        result = result * PRIME + ($fullCredit == null ? 43 : $fullCredit.hashCode());
        final Object $passCredit = this.getPassCredit();
        result = result * PRIME + ($passCredit == null ? 43 : $passCredit.hashCode());
        final Object $questionCount = this.getQuestionCount();
        result = result * PRIME + ($questionCount == null ? 43 : $questionCount.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExamPaperListVo(id=" + this.getId() + ", title=" + this.getTitle() + ", composeType=" + this.getComposeType() + ", fullCredit=" + this.getFullCredit() + ", passCredit=" + this.getPassCredit() + ", questionnaireId=" + this.getQuestionnaireId() + ", questionCount=" + this.getQuestionCount() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
