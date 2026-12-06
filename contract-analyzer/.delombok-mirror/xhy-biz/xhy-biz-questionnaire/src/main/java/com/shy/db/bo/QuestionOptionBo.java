package com.shy.db.bo;

/**
 * @author lxl
 * @Description
 * @createTime 2026年05月06日 14:28:00
 */
public class QuestionOptionBo {
    private String option;
    private boolean correct;

    public QuestionOptionBo() {
    }

    public String getOption() {
        return this.option;
    }

    public boolean isCorrect() {
        return this.correct;
    }

    public void setOption(final String option) {
        this.option = option;
    }

    public void setCorrect(final boolean correct) {
        this.correct = correct;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof QuestionOptionBo)) return false;
        final QuestionOptionBo other = (QuestionOptionBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isCorrect() != other.isCorrect()) return false;
        final Object this$option = this.getOption();
        final Object other$option = other.getOption();
        if (this$option == null ? other$option != null : !this$option.equals(other$option)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof QuestionOptionBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isCorrect() ? 79 : 97);
        final Object $option = this.getOption();
        result = result * PRIME + ($option == null ? 43 : $option.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "QuestionOptionBo(option=" + this.getOption() + ", correct=" + this.isCorrect() + ")";
    }
}
