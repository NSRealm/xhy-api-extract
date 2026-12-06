package com.shy.db.vo;

import java.util.List;

/**
 * @author Administrator
 */
public class QuestionVo {
    private Long questionId;
    private String questionTitle;
    private String questionType;
    private Integer answerCount = 0;
    private List<QuestionnaireOptionsForExport> list;
    /**
     * 子表单类型字段对应的子题目统计，仅 questionType 为"子表单"时有值
     */
    private List<QuestionVo> subQuestions;

    public QuestionVo() {
    }

    public Long getQuestionId() {
        return this.questionId;
    }

    public String getQuestionTitle() {
        return this.questionTitle;
    }

    public String getQuestionType() {
        return this.questionType;
    }

    public Integer getAnswerCount() {
        return this.answerCount;
    }

    public List<QuestionnaireOptionsForExport> getList() {
        return this.list;
    }

    /**
     * 子表单类型字段对应的子题目统计，仅 questionType 为"子表单"时有值
     */
    public List<QuestionVo> getSubQuestions() {
        return this.subQuestions;
    }

    public void setQuestionId(final Long questionId) {
        this.questionId = questionId;
    }

    public void setQuestionTitle(final String questionTitle) {
        this.questionTitle = questionTitle;
    }

    public void setQuestionType(final String questionType) {
        this.questionType = questionType;
    }

    public void setAnswerCount(final Integer answerCount) {
        this.answerCount = answerCount;
    }

    public void setList(final List<QuestionnaireOptionsForExport> list) {
        this.list = list;
    }

    /**
     * 子表单类型字段对应的子题目统计，仅 questionType 为"子表单"时有值
     */
    public void setSubQuestions(final List<QuestionVo> subQuestions) {
        this.subQuestions = subQuestions;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof QuestionVo)) return false;
        final QuestionVo other = (QuestionVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$questionId = this.getQuestionId();
        final Object other$questionId = other.getQuestionId();
        if (this$questionId == null ? other$questionId != null : !this$questionId.equals(other$questionId)) return false;
        final Object this$answerCount = this.getAnswerCount();
        final Object other$answerCount = other.getAnswerCount();
        if (this$answerCount == null ? other$answerCount != null : !this$answerCount.equals(other$answerCount)) return false;
        final Object this$questionTitle = this.getQuestionTitle();
        final Object other$questionTitle = other.getQuestionTitle();
        if (this$questionTitle == null ? other$questionTitle != null : !this$questionTitle.equals(other$questionTitle)) return false;
        final Object this$questionType = this.getQuestionType();
        final Object other$questionType = other.getQuestionType();
        if (this$questionType == null ? other$questionType != null : !this$questionType.equals(other$questionType)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        final Object this$subQuestions = this.getSubQuestions();
        final Object other$subQuestions = other.getSubQuestions();
        if (this$subQuestions == null ? other$subQuestions != null : !this$subQuestions.equals(other$subQuestions)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof QuestionVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $questionId = this.getQuestionId();
        result = result * PRIME + ($questionId == null ? 43 : $questionId.hashCode());
        final Object $answerCount = this.getAnswerCount();
        result = result * PRIME + ($answerCount == null ? 43 : $answerCount.hashCode());
        final Object $questionTitle = this.getQuestionTitle();
        result = result * PRIME + ($questionTitle == null ? 43 : $questionTitle.hashCode());
        final Object $questionType = this.getQuestionType();
        result = result * PRIME + ($questionType == null ? 43 : $questionType.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        final Object $subQuestions = this.getSubQuestions();
        result = result * PRIME + ($subQuestions == null ? 43 : $subQuestions.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "QuestionVo(questionId=" + this.getQuestionId() + ", questionTitle=" + this.getQuestionTitle() + ", questionType=" + this.getQuestionType() + ", answerCount=" + this.getAnswerCount() + ", list=" + this.getList() + ", subQuestions=" + this.getSubQuestions() + ")";
    }
}
