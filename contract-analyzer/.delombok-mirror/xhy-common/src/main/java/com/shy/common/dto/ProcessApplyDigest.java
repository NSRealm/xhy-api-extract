package com.shy.common.dto;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 流程详情中「申请侧」展示摘要：动态表单答案 + 辅助键值（无大段原始业务对象）。
 * 申请事项一句话摘要仅在待办列表 {@code ProcessToDoVo#applySubject} 等渠道提供，不在此对象重复。
 */
public class ProcessApplyDigest {
    /**
     * 动态表单填写结果（多页多字段）；无表单时为 null
     */
    private SimpleFormAnswer formAnswer;
    /**
     * 非表单类流程的结构化展示项（如文章标题、积分说明）；键为中文标签
     */
    private Map<String, String> extra;

    public void putExtra(String label, String value) {
        if (label == null || value == null) {
            return;
        }
        String v = value.trim();
        if (v.isEmpty()) {
            return;
        }
        if (extra == null) {
            extra = new LinkedHashMap<>();
        }
        extra.put(label, v);
    }

    public ProcessApplyDigest() {
    }

    /**
     * 动态表单填写结果（多页多字段）；无表单时为 null
     */
    public SimpleFormAnswer getFormAnswer() {
        return this.formAnswer;
    }

    /**
     * 非表单类流程的结构化展示项（如文章标题、积分说明）；键为中文标签
     */
    public Map<String, String> getExtra() {
        return this.extra;
    }

    /**
     * 动态表单填写结果（多页多字段）；无表单时为 null
     */
    public void setFormAnswer(final SimpleFormAnswer formAnswer) {
        this.formAnswer = formAnswer;
    }

    /**
     * 非表单类流程的结构化展示项（如文章标题、积分说明）；键为中文标签
     */
    public void setExtra(final Map<String, String> extra) {
        this.extra = extra;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessApplyDigest)) return false;
        final ProcessApplyDigest other = (ProcessApplyDigest) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$formAnswer = this.getFormAnswer();
        final Object other$formAnswer = other.getFormAnswer();
        if (this$formAnswer == null ? other$formAnswer != null : !this$formAnswer.equals(other$formAnswer)) return false;
        final Object this$extra = this.getExtra();
        final Object other$extra = other.getExtra();
        if (this$extra == null ? other$extra != null : !this$extra.equals(other$extra)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessApplyDigest;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $formAnswer = this.getFormAnswer();
        result = result * PRIME + ($formAnswer == null ? 43 : $formAnswer.hashCode());
        final Object $extra = this.getExtra();
        result = result * PRIME + ($extra == null ? 43 : $extra.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessApplyDigest(formAnswer=" + this.getFormAnswer() + ", extra=" + this.getExtra() + ")";
    }
}
