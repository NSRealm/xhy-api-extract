package com.shy.common.bo;

import java.util.List;

/**
 * 发票动态表单答案 BO，供报名域向订单域传递，避免公共模块依赖表单实体。
 */
public class InvoiceFormAnswerBo {
    private List<FormFieldBo> answers;

    public InvoiceFormAnswerBo() {
    }

    public List<FormFieldBo> getAnswers() {
        return this.answers;
    }

    public void setAnswers(final List<FormFieldBo> answers) {
        this.answers = answers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof InvoiceFormAnswerBo)) return false;
        final InvoiceFormAnswerBo other = (InvoiceFormAnswerBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$answers = this.getAnswers();
        final Object other$answers = other.getAnswers();
        if (this$answers == null ? other$answers != null : !this$answers.equals(other$answers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof InvoiceFormAnswerBo;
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
        return "InvoiceFormAnswerBo(answers=" + this.getAnswers() + ")";
    }
}
