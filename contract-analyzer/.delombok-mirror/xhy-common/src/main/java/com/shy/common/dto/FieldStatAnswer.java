package com.shy.common.dto;

import java.util.List;

/**
 * @author lxl
 * @Description 字段分析查询结果集接收类
 * @createTime 2024年09月11日 18:46:00
 */
public class FieldStatAnswer {
    private List<String> answers;

    public FieldStatAnswer() {
    }

    public List<String> getAnswers() {
        return this.answers;
    }

    public void setAnswers(final List<String> answers) {
        this.answers = answers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FieldStatAnswer)) return false;
        final FieldStatAnswer other = (FieldStatAnswer) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$answers = this.getAnswers();
        final Object other$answers = other.getAnswers();
        if (this$answers == null ? other$answers != null : !this$answers.equals(other$answers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FieldStatAnswer;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $answers = this.getAnswers();
        result = result * PRIME + ($answers == null ? 43 : $answers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FieldStatAnswer(answers=" + this.getAnswers() + ")";
    }
}
