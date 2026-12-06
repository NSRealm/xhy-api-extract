package com.shy.db.bo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.shy.common.bo.FormAnswerItem;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/09/13
 */
public class SingleQuestionCommitDto {
    @NotNull
    private Integer questionId;
    @NotNull
    private Long resultId;
    /**
     * 允许空列表：切题时清空已填答案需把该题还原为未作答。
     * 仍要求字段本身存在，避免漏传 answers。
     */
    @NotNull
    private List<AnswerItem> answers;


    public static class AnswerItem {
        private Integer optionId;
        private Integer sortOrder;
        private String otherOption;

        public AnswerItem() {
        }

        public Integer getOptionId() {
            return this.optionId;
        }

        public Integer getSortOrder() {
            return this.sortOrder;
        }

        public String getOtherOption() {
            return this.otherOption;
        }

        public void setOptionId(final Integer optionId) {
            this.optionId = optionId;
        }

        public void setSortOrder(final Integer sortOrder) {
            this.sortOrder = sortOrder;
        }

        public void setOtherOption(final String otherOption) {
            this.otherOption = otherOption;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof SingleQuestionCommitDto.AnswerItem)) return false;
            final SingleQuestionCommitDto.AnswerItem other = (SingleQuestionCommitDto.AnswerItem) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$optionId = this.getOptionId();
            final Object other$optionId = other.getOptionId();
            if (this$optionId == null ? other$optionId != null : !this$optionId.equals(other$optionId)) return false;
            final Object this$sortOrder = this.getSortOrder();
            final Object other$sortOrder = other.getSortOrder();
            if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
            final Object this$otherOption = this.getOtherOption();
            final Object other$otherOption = other.getOtherOption();
            if (this$otherOption == null ? other$otherOption != null : !this$otherOption.equals(other$otherOption)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof SingleQuestionCommitDto.AnswerItem;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $optionId = this.getOptionId();
            result = result * PRIME + ($optionId == null ? 43 : $optionId.hashCode());
            final Object $sortOrder = this.getSortOrder();
            result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
            final Object $otherOption = this.getOtherOption();
            result = result * PRIME + ($otherOption == null ? 43 : $otherOption.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "SingleQuestionCommitDto.AnswerItem(optionId=" + this.getOptionId() + ", sortOrder=" + this.getSortOrder() + ", otherOption=" + this.getOtherOption() + ")";
        }
    }

    public SingleQuestionCommitDto() {
    }

    public Integer getQuestionId() {
        return this.questionId;
    }

    public Long getResultId() {
        return this.resultId;
    }

    /**
     * 允许空列表：切题时清空已填答案需把该题还原为未作答。
     * 仍要求字段本身存在，避免漏传 answers。
     */
    public List<AnswerItem> getAnswers() {
        return this.answers;
    }

    public void setQuestionId(final Integer questionId) {
        this.questionId = questionId;
    }

    public void setResultId(final Long resultId) {
        this.resultId = resultId;
    }

    /**
     * 允许空列表：切题时清空已填答案需把该题还原为未作答。
     * 仍要求字段本身存在，避免漏传 answers。
     */
    public void setAnswers(final List<AnswerItem> answers) {
        this.answers = answers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SingleQuestionCommitDto)) return false;
        final SingleQuestionCommitDto other = (SingleQuestionCommitDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$questionId = this.getQuestionId();
        final Object other$questionId = other.getQuestionId();
        if (this$questionId == null ? other$questionId != null : !this$questionId.equals(other$questionId)) return false;
        final Object this$resultId = this.getResultId();
        final Object other$resultId = other.getResultId();
        if (this$resultId == null ? other$resultId != null : !this$resultId.equals(other$resultId)) return false;
        final Object this$answers = this.getAnswers();
        final Object other$answers = other.getAnswers();
        if (this$answers == null ? other$answers != null : !this$answers.equals(other$answers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SingleQuestionCommitDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $questionId = this.getQuestionId();
        result = result * PRIME + ($questionId == null ? 43 : $questionId.hashCode());
        final Object $resultId = this.getResultId();
        result = result * PRIME + ($resultId == null ? 43 : $resultId.hashCode());
        final Object $answers = this.getAnswers();
        result = result * PRIME + ($answers == null ? 43 : $answers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SingleQuestionCommitDto(questionId=" + this.getQuestionId() + ", resultId=" + this.getResultId() + ", answers=" + this.getAnswers() + ")";
    }
}
