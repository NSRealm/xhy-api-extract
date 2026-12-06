package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelProperty;

/**
 * @Description 题目统计
 */
public class StatQuestionExportBo {
    @ExcelProperty("题目")
    private String title;
    @ExcelProperty("类型")
    private String type;
    @ExcelProperty("选项")
    private String options;
    @ExcelProperty("答案")
    private String answer;
    @ExcelProperty("解析")
    private String analysis;
    @ExcelProperty("回答次数")
    private Integer allAnswerNum;
    @ExcelProperty("正确次数")
    private Integer rightAnswerNum;

    public StatQuestionExportBo() {
    }

    public String getTitle() {
        return this.title;
    }

    public String getType() {
        return this.type;
    }

    public String getOptions() {
        return this.options;
    }

    public String getAnswer() {
        return this.answer;
    }

    public String getAnalysis() {
        return this.analysis;
    }

    public Integer getAllAnswerNum() {
        return this.allAnswerNum;
    }

    public Integer getRightAnswerNum() {
        return this.rightAnswerNum;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setType(final String type) {
        this.type = type;
    }

    public void setOptions(final String options) {
        this.options = options;
    }

    public void setAnswer(final String answer) {
        this.answer = answer;
    }

    public void setAnalysis(final String analysis) {
        this.analysis = analysis;
    }

    public void setAllAnswerNum(final Integer allAnswerNum) {
        this.allAnswerNum = allAnswerNum;
    }

    public void setRightAnswerNum(final Integer rightAnswerNum) {
        this.rightAnswerNum = rightAnswerNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StatQuestionExportBo)) return false;
        final StatQuestionExportBo other = (StatQuestionExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$allAnswerNum = this.getAllAnswerNum();
        final Object other$allAnswerNum = other.getAllAnswerNum();
        if (this$allAnswerNum == null ? other$allAnswerNum != null : !this$allAnswerNum.equals(other$allAnswerNum)) return false;
        final Object this$rightAnswerNum = this.getRightAnswerNum();
        final Object other$rightAnswerNum = other.getRightAnswerNum();
        if (this$rightAnswerNum == null ? other$rightAnswerNum != null : !this$rightAnswerNum.equals(other$rightAnswerNum)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$options = this.getOptions();
        final Object other$options = other.getOptions();
        if (this$options == null ? other$options != null : !this$options.equals(other$options)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        final Object this$analysis = this.getAnalysis();
        final Object other$analysis = other.getAnalysis();
        if (this$analysis == null ? other$analysis != null : !this$analysis.equals(other$analysis)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StatQuestionExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $allAnswerNum = this.getAllAnswerNum();
        result = result * PRIME + ($allAnswerNum == null ? 43 : $allAnswerNum.hashCode());
        final Object $rightAnswerNum = this.getRightAnswerNum();
        result = result * PRIME + ($rightAnswerNum == null ? 43 : $rightAnswerNum.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $options = this.getOptions();
        result = result * PRIME + ($options == null ? 43 : $options.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        final Object $analysis = this.getAnalysis();
        result = result * PRIME + ($analysis == null ? 43 : $analysis.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StatQuestionExportBo(title=" + this.getTitle() + ", type=" + this.getType() + ", options=" + this.getOptions() + ", answer=" + this.getAnswer() + ", analysis=" + this.getAnalysis() + ", allAnswerNum=" + this.getAllAnswerNum() + ", rightAnswerNum=" + this.getRightAnswerNum() + ")";
    }
}
