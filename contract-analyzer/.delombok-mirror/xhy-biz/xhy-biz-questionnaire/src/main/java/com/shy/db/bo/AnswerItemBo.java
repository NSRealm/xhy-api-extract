package com.shy.db.bo;

import com.fasterxml.jackson.annotation.JsonInclude;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/09/13
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class AnswerItemBo {
    private Integer optionId;
    @NotNull
    private Integer questionId;
    private String otherOption;
    private Double score;
    private Integer sortOrder;
    private Integer shId;
    private String title;
    private String option;
    private Integer questionType;
    @NotNull
    private Long resultId;

    public AnswerItemBo() {
    }

    public Integer getOptionId() {
        return this.optionId;
    }

    public Integer getQuestionId() {
        return this.questionId;
    }

    public String getOtherOption() {
        return this.otherOption;
    }

    public Double getScore() {
        return this.score;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getTitle() {
        return this.title;
    }

    public String getOption() {
        return this.option;
    }

    public Integer getQuestionType() {
        return this.questionType;
    }

    public Long getResultId() {
        return this.resultId;
    }

    public void setOptionId(final Integer optionId) {
        this.optionId = optionId;
    }

    public void setQuestionId(final Integer questionId) {
        this.questionId = questionId;
    }

    public void setOtherOption(final String otherOption) {
        this.otherOption = otherOption;
    }

    public void setScore(final Double score) {
        this.score = score;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setOption(final String option) {
        this.option = option;
    }

    public void setQuestionType(final Integer questionType) {
        this.questionType = questionType;
    }

    public void setResultId(final Long resultId) {
        this.resultId = resultId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AnswerItemBo)) return false;
        final AnswerItemBo other = (AnswerItemBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$optionId = this.getOptionId();
        final Object other$optionId = other.getOptionId();
        if (this$optionId == null ? other$optionId != null : !this$optionId.equals(other$optionId)) return false;
        final Object this$questionId = this.getQuestionId();
        final Object other$questionId = other.getQuestionId();
        if (this$questionId == null ? other$questionId != null : !this$questionId.equals(other$questionId)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$questionType = this.getQuestionType();
        final Object other$questionType = other.getQuestionType();
        if (this$questionType == null ? other$questionType != null : !this$questionType.equals(other$questionType)) return false;
        final Object this$resultId = this.getResultId();
        final Object other$resultId = other.getResultId();
        if (this$resultId == null ? other$resultId != null : !this$resultId.equals(other$resultId)) return false;
        final Object this$otherOption = this.getOtherOption();
        final Object other$otherOption = other.getOtherOption();
        if (this$otherOption == null ? other$otherOption != null : !this$otherOption.equals(other$otherOption)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$option = this.getOption();
        final Object other$option = other.getOption();
        if (this$option == null ? other$option != null : !this$option.equals(other$option)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AnswerItemBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $optionId = this.getOptionId();
        result = result * PRIME + ($optionId == null ? 43 : $optionId.hashCode());
        final Object $questionId = this.getQuestionId();
        result = result * PRIME + ($questionId == null ? 43 : $questionId.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $questionType = this.getQuestionType();
        result = result * PRIME + ($questionType == null ? 43 : $questionType.hashCode());
        final Object $resultId = this.getResultId();
        result = result * PRIME + ($resultId == null ? 43 : $resultId.hashCode());
        final Object $otherOption = this.getOtherOption();
        result = result * PRIME + ($otherOption == null ? 43 : $otherOption.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $option = this.getOption();
        result = result * PRIME + ($option == null ? 43 : $option.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AnswerItemBo(optionId=" + this.getOptionId() + ", questionId=" + this.getQuestionId() + ", otherOption=" + this.getOtherOption() + ", score=" + this.getScore() + ", sortOrder=" + this.getSortOrder() + ", shId=" + this.getShId() + ", title=" + this.getTitle() + ", option=" + this.getOption() + ", questionType=" + this.getQuestionType() + ", resultId=" + this.getResultId() + ")";
    }
}
