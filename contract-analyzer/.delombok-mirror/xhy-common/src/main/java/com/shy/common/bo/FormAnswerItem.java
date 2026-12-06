package com.shy.common.bo;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author zhaoli
 * @date 2022/11/15
 * @desc
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class FormAnswerItem extends FormAnswerItemWithRecordId {
    public FormAnswerItem() {
    }

    public FormAnswerItem(Long recordId) {
        super(recordId);
    }

    public FormAnswerItem(String answer) {
        this.answer = answer;
    }

    public FormAnswerItem(String answer, String bizValue) {
        this.answer = answer;
        this.bizValue = bizValue;
    }

    public FormAnswerItem(String answer, String bizValue, String otherOption) {
        this.answer = answer;
        this.bizValue = bizValue;
        this.otherOption = otherOption;
    }

    /**
     * 答案label
     */
    private String answer;
    /**
     * 答案value/选项id
     */
    private String bizValue;
    /**
     * 其他，可以填写
     */
    private String otherOption;
    /**
     * 选项数量
     */
    private Integer selectNum;

    public String getAnswer() {
        return answer == null ? "" : answer;
    }

    public FormAnswerItem clone() {
        return new FormAnswerItem(getAnswer(), getBizValue(), getOtherOption());
    }

    public Integer safeSelectNum() {
        return selectNum == null ? 1 : selectNum;
    }

    /**
     * 答案value/选项id
     */
    public String getBizValue() {
        return this.bizValue;
    }

    /**
     * 其他，可以填写
     */
    public String getOtherOption() {
        return this.otherOption;
    }

    /**
     * 选项数量
     */
    public Integer getSelectNum() {
        return this.selectNum;
    }

    /**
     * 答案label
     */
    public void setAnswer(final String answer) {
        this.answer = answer;
    }

    /**
     * 答案value/选项id
     */
    public void setBizValue(final String bizValue) {
        this.bizValue = bizValue;
    }

    /**
     * 其他，可以填写
     */
    public void setOtherOption(final String otherOption) {
        this.otherOption = otherOption;
    }

    /**
     * 选项数量
     */
    public void setSelectNum(final Integer selectNum) {
        this.selectNum = selectNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormAnswerItem)) return false;
        final FormAnswerItem other = (FormAnswerItem) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$selectNum = this.getSelectNum();
        final Object other$selectNum = other.getSelectNum();
        if (this$selectNum == null ? other$selectNum != null : !this$selectNum.equals(other$selectNum)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        final Object this$bizValue = this.getBizValue();
        final Object other$bizValue = other.getBizValue();
        if (this$bizValue == null ? other$bizValue != null : !this$bizValue.equals(other$bizValue)) return false;
        final Object this$otherOption = this.getOtherOption();
        final Object other$otherOption = other.getOtherOption();
        if (this$otherOption == null ? other$otherOption != null : !this$otherOption.equals(other$otherOption)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormAnswerItem;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $selectNum = this.getSelectNum();
        result = result * PRIME + ($selectNum == null ? 43 : $selectNum.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        final Object $bizValue = this.getBizValue();
        result = result * PRIME + ($bizValue == null ? 43 : $bizValue.hashCode());
        final Object $otherOption = this.getOtherOption();
        result = result * PRIME + ($otherOption == null ? 43 : $otherOption.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormAnswerItem(answer=" + this.getAnswer() + ", bizValue=" + this.getBizValue() + ", otherOption=" + this.getOtherOption() + ", selectNum=" + this.getSelectNum() + ")";
    }
}
