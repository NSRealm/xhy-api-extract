package com.shy.db.dto;

import com.shy.common.bo.FormFieldBo;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 小程序提交活动专家表单
 * <p>传 {@code suId}（与扫码 scene 一致）</p>
 */
public class ActivityExpertFormSubmitDto {
    @NotNull
    private Long id;
    /**
     * 报名配置 id，与 xhy_sign_up_info.id 一致；与 scene=suId 的入口配套
     */
    @NotNull
    private Long suId;
    @NotNull
    private Long formId;
    @NotEmpty(message = "表单答案不能为空")
    private List<FormFieldBo> answers;

    public ActivityExpertFormSubmitDto() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 报名配置 id，与 xhy_sign_up_info.id 一致；与 scene=suId 的入口配套
     */
    public Long getSuId() {
        return this.suId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public List<FormFieldBo> getAnswers() {
        return this.answers;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 报名配置 id，与 xhy_sign_up_info.id 一致；与 scene=suId 的入口配套
     */
    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setAnswers(final List<FormFieldBo> answers) {
        this.answers = answers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityExpertFormSubmitDto)) return false;
        final ActivityExpertFormSubmitDto other = (ActivityExpertFormSubmitDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$answers = this.getAnswers();
        final Object other$answers = other.getAnswers();
        if (this$answers == null ? other$answers != null : !this$answers.equals(other$answers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityExpertFormSubmitDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $answers = this.getAnswers();
        result = result * PRIME + ($answers == null ? 43 : $answers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityExpertFormSubmitDto(id=" + this.getId() + ", suId=" + this.getSuId() + ", formId=" + this.getFormId() + ", answers=" + this.getAnswers() + ")";
    }
}
