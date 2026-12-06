package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.shy.db.vo.QuestionnaireOptionsForExport;
import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/9/16
 */
public class QuestionImportBo {
    @ExcelProperty("题号")
    private Integer rowIndex;
    @ExcelProperty("题型")
    private String questionType;
    @ExcelProperty("题干")
    private String questionTile;
    @ExcelProperty("选项")
    private String option;
    @ExcelProperty("分值")
    private Double score;
    @ExcelProperty("正确答案")
    private String correctOption;
    @ExcelProperty("解析")
    private String analysis;
    @ExcelProperty("关键词")
    private String keywords;
    @ExcelIgnore
    private List<QuestionOptionBo> options;
    @ExcelIgnore
    private Integer answerNum;
    @ExcelIgnore
    private Integer questionTypeValue;

    public String getAnalysis() {
        return analysis == null ? "" : analysis;
    }

    public String getKeywords() {
        return keywords == null ? "" : keywords;
    }

    public Integer getAnswerNum() {
        return answerNum == null ? 0 : answerNum;
    }

    public QuestionImportBo() {
    }

    public Integer getRowIndex() {
        return this.rowIndex;
    }

    public String getQuestionType() {
        return this.questionType;
    }

    public String getQuestionTile() {
        return this.questionTile;
    }

    public String getOption() {
        return this.option;
    }

    public Double getScore() {
        return this.score;
    }

    public String getCorrectOption() {
        return this.correctOption;
    }

    public List<QuestionOptionBo> getOptions() {
        return this.options;
    }

    public Integer getQuestionTypeValue() {
        return this.questionTypeValue;
    }

    public void setRowIndex(final Integer rowIndex) {
        this.rowIndex = rowIndex;
    }

    public void setQuestionType(final String questionType) {
        this.questionType = questionType;
    }

    public void setQuestionTile(final String questionTile) {
        this.questionTile = questionTile;
    }

    public void setOption(final String option) {
        this.option = option;
    }

    public void setScore(final Double score) {
        this.score = score;
    }

    public void setCorrectOption(final String correctOption) {
        this.correctOption = correctOption;
    }

    public void setAnalysis(final String analysis) {
        this.analysis = analysis;
    }

    public void setKeywords(final String keywords) {
        this.keywords = keywords;
    }

    public void setOptions(final List<QuestionOptionBo> options) {
        this.options = options;
    }

    public void setAnswerNum(final Integer answerNum) {
        this.answerNum = answerNum;
    }

    public void setQuestionTypeValue(final Integer questionTypeValue) {
        this.questionTypeValue = questionTypeValue;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof QuestionImportBo)) return false;
        final QuestionImportBo other = (QuestionImportBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$rowIndex = this.getRowIndex();
        final Object other$rowIndex = other.getRowIndex();
        if (this$rowIndex == null ? other$rowIndex != null : !this$rowIndex.equals(other$rowIndex)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$answerNum = this.getAnswerNum();
        final Object other$answerNum = other.getAnswerNum();
        if (this$answerNum == null ? other$answerNum != null : !this$answerNum.equals(other$answerNum)) return false;
        final Object this$questionTypeValue = this.getQuestionTypeValue();
        final Object other$questionTypeValue = other.getQuestionTypeValue();
        if (this$questionTypeValue == null ? other$questionTypeValue != null : !this$questionTypeValue.equals(other$questionTypeValue)) return false;
        final Object this$questionType = this.getQuestionType();
        final Object other$questionType = other.getQuestionType();
        if (this$questionType == null ? other$questionType != null : !this$questionType.equals(other$questionType)) return false;
        final Object this$questionTile = this.getQuestionTile();
        final Object other$questionTile = other.getQuestionTile();
        if (this$questionTile == null ? other$questionTile != null : !this$questionTile.equals(other$questionTile)) return false;
        final Object this$option = this.getOption();
        final Object other$option = other.getOption();
        if (this$option == null ? other$option != null : !this$option.equals(other$option)) return false;
        final Object this$correctOption = this.getCorrectOption();
        final Object other$correctOption = other.getCorrectOption();
        if (this$correctOption == null ? other$correctOption != null : !this$correctOption.equals(other$correctOption)) return false;
        final Object this$analysis = this.getAnalysis();
        final Object other$analysis = other.getAnalysis();
        if (this$analysis == null ? other$analysis != null : !this$analysis.equals(other$analysis)) return false;
        final Object this$keywords = this.getKeywords();
        final Object other$keywords = other.getKeywords();
        if (this$keywords == null ? other$keywords != null : !this$keywords.equals(other$keywords)) return false;
        final Object this$options = this.getOptions();
        final Object other$options = other.getOptions();
        if (this$options == null ? other$options != null : !this$options.equals(other$options)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof QuestionImportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $rowIndex = this.getRowIndex();
        result = result * PRIME + ($rowIndex == null ? 43 : $rowIndex.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $answerNum = this.getAnswerNum();
        result = result * PRIME + ($answerNum == null ? 43 : $answerNum.hashCode());
        final Object $questionTypeValue = this.getQuestionTypeValue();
        result = result * PRIME + ($questionTypeValue == null ? 43 : $questionTypeValue.hashCode());
        final Object $questionType = this.getQuestionType();
        result = result * PRIME + ($questionType == null ? 43 : $questionType.hashCode());
        final Object $questionTile = this.getQuestionTile();
        result = result * PRIME + ($questionTile == null ? 43 : $questionTile.hashCode());
        final Object $option = this.getOption();
        result = result * PRIME + ($option == null ? 43 : $option.hashCode());
        final Object $correctOption = this.getCorrectOption();
        result = result * PRIME + ($correctOption == null ? 43 : $correctOption.hashCode());
        final Object $analysis = this.getAnalysis();
        result = result * PRIME + ($analysis == null ? 43 : $analysis.hashCode());
        final Object $keywords = this.getKeywords();
        result = result * PRIME + ($keywords == null ? 43 : $keywords.hashCode());
        final Object $options = this.getOptions();
        result = result * PRIME + ($options == null ? 43 : $options.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "QuestionImportBo(rowIndex=" + this.getRowIndex() + ", questionType=" + this.getQuestionType() + ", questionTile=" + this.getQuestionTile() + ", option=" + this.getOption() + ", score=" + this.getScore() + ", correctOption=" + this.getCorrectOption() + ", analysis=" + this.getAnalysis() + ", keywords=" + this.getKeywords() + ", options=" + this.getOptions() + ", answerNum=" + this.getAnswerNum() + ", questionTypeValue=" + this.getQuestionTypeValue() + ")";
    }
}
