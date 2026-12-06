package com.shy.db.bo;

import java.io.Serializable;

/**
 * 手动选题试卷按题型设置的分值（前端传参 / 详情回显）。
 */
public class ExamPaperTypeScoreBo implements Serializable {
    /**
     * 题型，取值见 ExaminationQuestionType
     */
    private Integer questionType;
    /**
     * 该题型每题分值
     */
    private Double score;
    private static final long serialVersionUID = 1L;

    public ExamPaperTypeScoreBo() {
    }

    /**
     * 题型，取值见 ExaminationQuestionType
     */
    public Integer getQuestionType() {
        return this.questionType;
    }

    /**
     * 该题型每题分值
     */
    public Double getScore() {
        return this.score;
    }

    /**
     * 题型，取值见 ExaminationQuestionType
     */
    public void setQuestionType(final Integer questionType) {
        this.questionType = questionType;
    }

    /**
     * 该题型每题分值
     */
    public void setScore(final Double score) {
        this.score = score;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExamPaperTypeScoreBo)) return false;
        final ExamPaperTypeScoreBo other = (ExamPaperTypeScoreBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$questionType = this.getQuestionType();
        final Object other$questionType = other.getQuestionType();
        if (this$questionType == null ? other$questionType != null : !this$questionType.equals(other$questionType)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExamPaperTypeScoreBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $questionType = this.getQuestionType();
        result = result * PRIME + ($questionType == null ? 43 : $questionType.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExamPaperTypeScoreBo(questionType=" + this.getQuestionType() + ", score=" + this.getScore() + ")";
    }
}
