package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelProperty;

/**
 * 每日答题题目统计导出
 */
public class DailyAnswerQuestionStatExportVo {
    @ExcelProperty("题型")
    private String questionTypeName;
    @ExcelProperty("题目")
    private String questionTitle;
    @ExcelProperty("被抽中次数")
    private Integer answerTimes;
    @ExcelProperty("答对次数")
    private Integer rightTimes;
    @ExcelProperty("准确率(%)")
    private String precision;

    public DailyAnswerQuestionStatExportVo() {
    }

    public String getQuestionTypeName() {
        return this.questionTypeName;
    }

    public String getQuestionTitle() {
        return this.questionTitle;
    }

    public Integer getAnswerTimes() {
        return this.answerTimes;
    }

    public Integer getRightTimes() {
        return this.rightTimes;
    }

    public String getPrecision() {
        return this.precision;
    }

    public void setQuestionTypeName(final String questionTypeName) {
        this.questionTypeName = questionTypeName;
    }

    public void setQuestionTitle(final String questionTitle) {
        this.questionTitle = questionTitle;
    }

    public void setAnswerTimes(final Integer answerTimes) {
        this.answerTimes = answerTimes;
    }

    public void setRightTimes(final Integer rightTimes) {
        this.rightTimes = rightTimes;
    }

    public void setPrecision(final String precision) {
        this.precision = precision;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DailyAnswerQuestionStatExportVo)) return false;
        final DailyAnswerQuestionStatExportVo other = (DailyAnswerQuestionStatExportVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$answerTimes = this.getAnswerTimes();
        final Object other$answerTimes = other.getAnswerTimes();
        if (this$answerTimes == null ? other$answerTimes != null : !this$answerTimes.equals(other$answerTimes)) return false;
        final Object this$rightTimes = this.getRightTimes();
        final Object other$rightTimes = other.getRightTimes();
        if (this$rightTimes == null ? other$rightTimes != null : !this$rightTimes.equals(other$rightTimes)) return false;
        final Object this$questionTypeName = this.getQuestionTypeName();
        final Object other$questionTypeName = other.getQuestionTypeName();
        if (this$questionTypeName == null ? other$questionTypeName != null : !this$questionTypeName.equals(other$questionTypeName)) return false;
        final Object this$questionTitle = this.getQuestionTitle();
        final Object other$questionTitle = other.getQuestionTitle();
        if (this$questionTitle == null ? other$questionTitle != null : !this$questionTitle.equals(other$questionTitle)) return false;
        final Object this$precision = this.getPrecision();
        final Object other$precision = other.getPrecision();
        if (this$precision == null ? other$precision != null : !this$precision.equals(other$precision)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DailyAnswerQuestionStatExportVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $answerTimes = this.getAnswerTimes();
        result = result * PRIME + ($answerTimes == null ? 43 : $answerTimes.hashCode());
        final Object $rightTimes = this.getRightTimes();
        result = result * PRIME + ($rightTimes == null ? 43 : $rightTimes.hashCode());
        final Object $questionTypeName = this.getQuestionTypeName();
        result = result * PRIME + ($questionTypeName == null ? 43 : $questionTypeName.hashCode());
        final Object $questionTitle = this.getQuestionTitle();
        result = result * PRIME + ($questionTitle == null ? 43 : $questionTitle.hashCode());
        final Object $precision = this.getPrecision();
        result = result * PRIME + ($precision == null ? 43 : $precision.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DailyAnswerQuestionStatExportVo(questionTypeName=" + this.getQuestionTypeName() + ", questionTitle=" + this.getQuestionTitle() + ", answerTimes=" + this.getAnswerTimes() + ", rightTimes=" + this.getRightTimes() + ", precision=" + this.getPrecision() + ")";
    }
}
