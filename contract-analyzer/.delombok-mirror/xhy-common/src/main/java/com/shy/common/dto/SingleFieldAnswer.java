package com.shy.common.dto;

import com.shy.common.bo.FormAnswerItem;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description 单个字段答案
 * @createTime 2024年12月24日 10:43:00
 */
public class SingleFieldAnswer {
    @NotNull(message = "fieldId不能为空")
    private Long fieldId;
    private Long recordId;
    /**
     * 4.5
     */
    private Long answerId;
    @NotNull(message = "answers不能为空")
    private List<FormAnswerItem> answers;
    private Integer processType;

    public SingleFieldAnswer() {
    }

    public Long getFieldId() {
        return this.fieldId;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    /**
     * 4.5
     */
    public Long getAnswerId() {
        return this.answerId;
    }

    public List<FormAnswerItem> getAnswers() {
        return this.answers;
    }

    public Integer getProcessType() {
        return this.processType;
    }

    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    /**
     * 4.5
     */
    public void setAnswerId(final Long answerId) {
        this.answerId = answerId;
    }

    public void setAnswers(final List<FormAnswerItem> answers) {
        this.answers = answers;
    }

    public void setProcessType(final Integer processType) {
        this.processType = processType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SingleFieldAnswer)) return false;
        final SingleFieldAnswer other = (SingleFieldAnswer) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$answerId = this.getAnswerId();
        final Object other$answerId = other.getAnswerId();
        if (this$answerId == null ? other$answerId != null : !this$answerId.equals(other$answerId)) return false;
        final Object this$processType = this.getProcessType();
        final Object other$processType = other.getProcessType();
        if (this$processType == null ? other$processType != null : !this$processType.equals(other$processType)) return false;
        final Object this$answers = this.getAnswers();
        final Object other$answers = other.getAnswers();
        if (this$answers == null ? other$answers != null : !this$answers.equals(other$answers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SingleFieldAnswer;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $answerId = this.getAnswerId();
        result = result * PRIME + ($answerId == null ? 43 : $answerId.hashCode());
        final Object $processType = this.getProcessType();
        result = result * PRIME + ($processType == null ? 43 : $processType.hashCode());
        final Object $answers = this.getAnswers();
        result = result * PRIME + ($answers == null ? 43 : $answers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SingleFieldAnswer(fieldId=" + this.getFieldId() + ", recordId=" + this.getRecordId() + ", answerId=" + this.getAnswerId() + ", answers=" + this.getAnswers() + ", processType=" + this.getProcessType() + ")";
    }
}
