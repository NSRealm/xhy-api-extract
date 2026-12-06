package com.shy.common.dto;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 多份答案顺序重排入参。
 * <p>按 answerIds 的顺序，把同一页、同一记录下 xhy_form_answer.idx 重写为 1..N；
 * 答案 id 与顺序解耦，历史/审计仍按 id 追踪。</p>
 */
public class FormAnswerReorderDto implements Serializable, TenantShIdBody {
    private static final long serialVersionUID = 1L;
    /**
     * 协会 id
     */
    @NotNull(message = "shId不能为空")
    private Integer shId;
    /**
     * 表单 id
     */
    @NotNull(message = "formId不能为空")
    private Long formId;
    /**
     * 表单页 id
     */
    @NotNull(message = "pageId不能为空")
    private Long pageId;
    /**
     * 业务记录 id
     */
    @NotNull(message = "recordId不能为空")
    private Long recordId;
    /**
     * 新的份次顺序（答案 id 按目标顺序排列）
     */
    @NotEmpty(message = "answerIds不能为空")
    private List<Long> answerIds;

    public FormAnswerReorderDto() {
    }

    /**
     * 协会 id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 表单 id
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 表单页 id
     */
    public Long getPageId() {
        return this.pageId;
    }

    /**
     * 业务记录 id
     */
    public Long getRecordId() {
        return this.recordId;
    }

    /**
     * 新的份次顺序（答案 id 按目标顺序排列）
     */
    public List<Long> getAnswerIds() {
        return this.answerIds;
    }

    /**
     * 协会 id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 表单 id
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 表单页 id
     */
    public void setPageId(final Long pageId) {
        this.pageId = pageId;
    }

    /**
     * 业务记录 id
     */
    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    /**
     * 新的份次顺序（答案 id 按目标顺序排列）
     */
    public void setAnswerIds(final List<Long> answerIds) {
        this.answerIds = answerIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormAnswerReorderDto)) return false;
        final FormAnswerReorderDto other = (FormAnswerReorderDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$pageId = this.getPageId();
        final Object other$pageId = other.getPageId();
        if (this$pageId == null ? other$pageId != null : !this$pageId.equals(other$pageId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$answerIds = this.getAnswerIds();
        final Object other$answerIds = other.getAnswerIds();
        if (this$answerIds == null ? other$answerIds != null : !this$answerIds.equals(other$answerIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormAnswerReorderDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $pageId = this.getPageId();
        result = result * PRIME + ($pageId == null ? 43 : $pageId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $answerIds = this.getAnswerIds();
        result = result * PRIME + ($answerIds == null ? 43 : $answerIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormAnswerReorderDto(shId=" + this.getShId() + ", formId=" + this.getFormId() + ", pageId=" + this.getPageId() + ", recordId=" + this.getRecordId() + ", answerIds=" + this.getAnswerIds() + ")";
    }
}
