package com.shy.common.bo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.EqualsAndHashCode;

/**
 * @author zhaoli
 * @date 2022/11/15
 * @desc
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class FormAnswerItemWithRecordId {
    public FormAnswerItemWithRecordId() {
    }

    public FormAnswerItemWithRecordId(Long recordId) {
        this.setRecordId(recordId);
    }

    private Long recordId;

    public Long getRecordId() {
        return this.recordId;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormAnswerItemWithRecordId)) return false;
        final FormAnswerItemWithRecordId other = (FormAnswerItemWithRecordId) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormAnswerItemWithRecordId;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormAnswerItemWithRecordId(recordId=" + this.getRecordId() + ")";
    }
}
