package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelProperty;

public class QuestionnaireImportVo {
    @ExcelProperty("题目")
    private String questionTitle;
    /**
     * 可选项数，0为全选，-2为填空
     */
    @ExcelProperty("可选项数")
    private Integer questionType;
    @ExcelProperty("选项")
    private String option;
    @ExcelProperty("选项详情")
    private String content;

    public QuestionnaireImportVo() {
    }

    public String getQuestionTitle() {
        return this.questionTitle;
    }

    /**
     * 可选项数，0为全选，-2为填空
     */
    public Integer getQuestionType() {
        return this.questionType;
    }

    public String getOption() {
        return this.option;
    }

    public String getContent() {
        return this.content;
    }

    public void setQuestionTitle(final String questionTitle) {
        this.questionTitle = questionTitle;
    }

    /**
     * 可选项数，0为全选，-2为填空
     */
    public void setQuestionType(final Integer questionType) {
        this.questionType = questionType;
    }

    public void setOption(final String option) {
        this.option = option;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof QuestionnaireImportVo)) return false;
        final QuestionnaireImportVo other = (QuestionnaireImportVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$questionType = this.getQuestionType();
        final Object other$questionType = other.getQuestionType();
        if (this$questionType == null ? other$questionType != null : !this$questionType.equals(other$questionType)) return false;
        final Object this$questionTitle = this.getQuestionTitle();
        final Object other$questionTitle = other.getQuestionTitle();
        if (this$questionTitle == null ? other$questionTitle != null : !this$questionTitle.equals(other$questionTitle)) return false;
        final Object this$option = this.getOption();
        final Object other$option = other.getOption();
        if (this$option == null ? other$option != null : !this$option.equals(other$option)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof QuestionnaireImportVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $questionType = this.getQuestionType();
        result = result * PRIME + ($questionType == null ? 43 : $questionType.hashCode());
        final Object $questionTitle = this.getQuestionTitle();
        result = result * PRIME + ($questionTitle == null ? 43 : $questionTitle.hashCode());
        final Object $option = this.getOption();
        result = result * PRIME + ($option == null ? 43 : $option.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "QuestionnaireImportVo(questionTitle=" + this.getQuestionTitle() + ", questionType=" + this.getQuestionType() + ", option=" + this.getOption() + ", content=" + this.getContent() + ")";
    }
}
