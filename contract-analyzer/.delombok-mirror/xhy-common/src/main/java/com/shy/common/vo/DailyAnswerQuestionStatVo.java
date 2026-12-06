package com.shy.common.vo;

import java.math.BigDecimal;

/**
 * 每日答题题目准确率统计
 */
public class DailyAnswerQuestionStatVo {
    private Integer questionId;
    /**
     * 题干
     */
    private String questionTitle;
    /**
     * 题型
     */
    private Integer questionType;
    /**
     * 题型名称
     */
    private String questionTypeName;
    /**
     * 被抽中作答次数
     */
    private Integer answerTimes;
    /**
     * 答对次数
     */
    private Integer rightTimes;
    /**
     * 准确率（百分比，保留一位小数）
     */
    private BigDecimal precision;

    public DailyAnswerQuestionStatVo() {
    }

    public Integer getQuestionId() {
        return this.questionId;
    }

    /**
     * 题干
     */
    public String getQuestionTitle() {
        return this.questionTitle;
    }

    /**
     * 题型
     */
    public Integer getQuestionType() {
        return this.questionType;
    }

    /**
     * 题型名称
     */
    public String getQuestionTypeName() {
        return this.questionTypeName;
    }

    /**
     * 被抽中作答次数
     */
    public Integer getAnswerTimes() {
        return this.answerTimes;
    }

    /**
     * 答对次数
     */
    public Integer getRightTimes() {
        return this.rightTimes;
    }

    /**
     * 准确率（百分比，保留一位小数）
     */
    public BigDecimal getPrecision() {
        return this.precision;
    }

    public void setQuestionId(final Integer questionId) {
        this.questionId = questionId;
    }

    /**
     * 题干
     */
    public void setQuestionTitle(final String questionTitle) {
        this.questionTitle = questionTitle;
    }

    /**
     * 题型
     */
    public void setQuestionType(final Integer questionType) {
        this.questionType = questionType;
    }

    /**
     * 题型名称
     */
    public void setQuestionTypeName(final String questionTypeName) {
        this.questionTypeName = questionTypeName;
    }

    /**
     * 被抽中作答次数
     */
    public void setAnswerTimes(final Integer answerTimes) {
        this.answerTimes = answerTimes;
    }

    /**
     * 答对次数
     */
    public void setRightTimes(final Integer rightTimes) {
        this.rightTimes = rightTimes;
    }

    /**
     * 准确率（百分比，保留一位小数）
     */
    public void setPrecision(final BigDecimal precision) {
        this.precision = precision;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DailyAnswerQuestionStatVo)) return false;
        final DailyAnswerQuestionStatVo other = (DailyAnswerQuestionStatVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$questionId = this.getQuestionId();
        final Object other$questionId = other.getQuestionId();
        if (this$questionId == null ? other$questionId != null : !this$questionId.equals(other$questionId)) return false;
        final Object this$questionType = this.getQuestionType();
        final Object other$questionType = other.getQuestionType();
        if (this$questionType == null ? other$questionType != null : !this$questionType.equals(other$questionType)) return false;
        final Object this$answerTimes = this.getAnswerTimes();
        final Object other$answerTimes = other.getAnswerTimes();
        if (this$answerTimes == null ? other$answerTimes != null : !this$answerTimes.equals(other$answerTimes)) return false;
        final Object this$rightTimes = this.getRightTimes();
        final Object other$rightTimes = other.getRightTimes();
        if (this$rightTimes == null ? other$rightTimes != null : !this$rightTimes.equals(other$rightTimes)) return false;
        final Object this$questionTitle = this.getQuestionTitle();
        final Object other$questionTitle = other.getQuestionTitle();
        if (this$questionTitle == null ? other$questionTitle != null : !this$questionTitle.equals(other$questionTitle)) return false;
        final Object this$questionTypeName = this.getQuestionTypeName();
        final Object other$questionTypeName = other.getQuestionTypeName();
        if (this$questionTypeName == null ? other$questionTypeName != null : !this$questionTypeName.equals(other$questionTypeName)) return false;
        final Object this$precision = this.getPrecision();
        final Object other$precision = other.getPrecision();
        if (this$precision == null ? other$precision != null : !this$precision.equals(other$precision)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DailyAnswerQuestionStatVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $questionId = this.getQuestionId();
        result = result * PRIME + ($questionId == null ? 43 : $questionId.hashCode());
        final Object $questionType = this.getQuestionType();
        result = result * PRIME + ($questionType == null ? 43 : $questionType.hashCode());
        final Object $answerTimes = this.getAnswerTimes();
        result = result * PRIME + ($answerTimes == null ? 43 : $answerTimes.hashCode());
        final Object $rightTimes = this.getRightTimes();
        result = result * PRIME + ($rightTimes == null ? 43 : $rightTimes.hashCode());
        final Object $questionTitle = this.getQuestionTitle();
        result = result * PRIME + ($questionTitle == null ? 43 : $questionTitle.hashCode());
        final Object $questionTypeName = this.getQuestionTypeName();
        result = result * PRIME + ($questionTypeName == null ? 43 : $questionTypeName.hashCode());
        final Object $precision = this.getPrecision();
        result = result * PRIME + ($precision == null ? 43 : $precision.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DailyAnswerQuestionStatVo(questionId=" + this.getQuestionId() + ", questionTitle=" + this.getQuestionTitle() + ", questionType=" + this.getQuestionType() + ", questionTypeName=" + this.getQuestionTypeName() + ", answerTimes=" + this.getAnswerTimes() + ", rightTimes=" + this.getRightTimes() + ", precision=" + this.getPrecision() + ")";
    }
}
