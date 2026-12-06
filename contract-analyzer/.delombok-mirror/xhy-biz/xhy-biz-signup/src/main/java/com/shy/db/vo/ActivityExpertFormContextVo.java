package com.shy.db.vo;

import com.shy.common.bo.FormFieldBo;
import java.math.BigDecimal;
import java.util.List;

/**
 * 小程序活动专家提交表单：进入页所需上下文（与控制台「专家提交表单」同一套 form）
 */
public class ActivityExpertFormContextVo {
    /**
     * xhy_sign_up_info.id
     */
    private Long suId;
    /**
     * 活动等业务主题 id（如活动 id）
     */
    private Long subjectId;
    /**
     * 报名业务类型，与 xhy_sign_up_info.type 一致：1 活动 2 培训 3 考试 4 展会…
     */
    private Integer signUpType;
    /**
     * 报名事项标题
     */
    private String signTitle;
    /**
     * 专家提交表单 id（xhy_sign_up_info.expert_form）
     */
    private Long expertForm;
    /**
     * 表单答案关联主键：xhy_sign_up_expert.id，
     * 与 /wx/form_new/pageWithAnswer 的 recordId 一致
     */
    private Long recordId;
    /**
     * 当前专家在该活动下是否已标记确认
     */
    private Boolean signStatus;
    private String expertTask;
    private String laborFeeItem;
    private BigDecimal laborAmount;
    private Boolean expertContractEnabled;
    private Boolean expertInvoiceEnabled;
    private List<FormFieldBo> fields;

    public ActivityExpertFormContextVo() {
    }

    /**
     * xhy_sign_up_info.id
     */
    public Long getSuId() {
        return this.suId;
    }

    /**
     * 活动等业务主题 id（如活动 id）
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 报名业务类型，与 xhy_sign_up_info.type 一致：1 活动 2 培训 3 考试 4 展会…
     */
    public Integer getSignUpType() {
        return this.signUpType;
    }

    /**
     * 报名事项标题
     */
    public String getSignTitle() {
        return this.signTitle;
    }

    /**
     * 专家提交表单 id（xhy_sign_up_info.expert_form）
     */
    public Long getExpertForm() {
        return this.expertForm;
    }

    /**
     * 表单答案关联主键：xhy_sign_up_expert.id，
     * 与 /wx/form_new/pageWithAnswer 的 recordId 一致
     */
    public Long getRecordId() {
        return this.recordId;
    }

    /**
     * 当前专家在该活动下是否已标记确认
     */
    public Boolean getSignStatus() {
        return this.signStatus;
    }

    public String getExpertTask() {
        return this.expertTask;
    }

    public String getLaborFeeItem() {
        return this.laborFeeItem;
    }

    public BigDecimal getLaborAmount() {
        return this.laborAmount;
    }

    public Boolean getExpertContractEnabled() {
        return this.expertContractEnabled;
    }

    public Boolean getExpertInvoiceEnabled() {
        return this.expertInvoiceEnabled;
    }

    public List<FormFieldBo> getFields() {
        return this.fields;
    }

    /**
     * xhy_sign_up_info.id
     */
    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    /**
     * 活动等业务主题 id（如活动 id）
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 报名业务类型，与 xhy_sign_up_info.type 一致：1 活动 2 培训 3 考试 4 展会…
     */
    public void setSignUpType(final Integer signUpType) {
        this.signUpType = signUpType;
    }

    /**
     * 报名事项标题
     */
    public void setSignTitle(final String signTitle) {
        this.signTitle = signTitle;
    }

    /**
     * 专家提交表单 id（xhy_sign_up_info.expert_form）
     */
    public void setExpertForm(final Long expertForm) {
        this.expertForm = expertForm;
    }

    /**
     * 表单答案关联主键：xhy_sign_up_expert.id，
     * 与 /wx/form_new/pageWithAnswer 的 recordId 一致
     */
    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    /**
     * 当前专家在该活动下是否已标记确认
     */
    public void setSignStatus(final Boolean signStatus) {
        this.signStatus = signStatus;
    }

    public void setExpertTask(final String expertTask) {
        this.expertTask = expertTask;
    }

    public void setLaborFeeItem(final String laborFeeItem) {
        this.laborFeeItem = laborFeeItem;
    }

    public void setLaborAmount(final BigDecimal laborAmount) {
        this.laborAmount = laborAmount;
    }

    public void setExpertContractEnabled(final Boolean expertContractEnabled) {
        this.expertContractEnabled = expertContractEnabled;
    }

    public void setExpertInvoiceEnabled(final Boolean expertInvoiceEnabled) {
        this.expertInvoiceEnabled = expertInvoiceEnabled;
    }

    public void setFields(final List<FormFieldBo> fields) {
        this.fields = fields;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityExpertFormContextVo)) return false;
        final ActivityExpertFormContextVo other = (ActivityExpertFormContextVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$signUpType = this.getSignUpType();
        final Object other$signUpType = other.getSignUpType();
        if (this$signUpType == null ? other$signUpType != null : !this$signUpType.equals(other$signUpType)) return false;
        final Object this$expertForm = this.getExpertForm();
        final Object other$expertForm = other.getExpertForm();
        if (this$expertForm == null ? other$expertForm != null : !this$expertForm.equals(other$expertForm)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$signStatus = this.getSignStatus();
        final Object other$signStatus = other.getSignStatus();
        if (this$signStatus == null ? other$signStatus != null : !this$signStatus.equals(other$signStatus)) return false;
        final Object this$expertContractEnabled = this.getExpertContractEnabled();
        final Object other$expertContractEnabled = other.getExpertContractEnabled();
        if (this$expertContractEnabled == null ? other$expertContractEnabled != null : !this$expertContractEnabled.equals(other$expertContractEnabled)) return false;
        final Object this$expertInvoiceEnabled = this.getExpertInvoiceEnabled();
        final Object other$expertInvoiceEnabled = other.getExpertInvoiceEnabled();
        if (this$expertInvoiceEnabled == null ? other$expertInvoiceEnabled != null : !this$expertInvoiceEnabled.equals(other$expertInvoiceEnabled)) return false;
        final Object this$signTitle = this.getSignTitle();
        final Object other$signTitle = other.getSignTitle();
        if (this$signTitle == null ? other$signTitle != null : !this$signTitle.equals(other$signTitle)) return false;
        final Object this$expertTask = this.getExpertTask();
        final Object other$expertTask = other.getExpertTask();
        if (this$expertTask == null ? other$expertTask != null : !this$expertTask.equals(other$expertTask)) return false;
        final Object this$laborFeeItem = this.getLaborFeeItem();
        final Object other$laborFeeItem = other.getLaborFeeItem();
        if (this$laborFeeItem == null ? other$laborFeeItem != null : !this$laborFeeItem.equals(other$laborFeeItem)) return false;
        final Object this$laborAmount = this.getLaborAmount();
        final Object other$laborAmount = other.getLaborAmount();
        if (this$laborAmount == null ? other$laborAmount != null : !this$laborAmount.equals(other$laborAmount)) return false;
        final Object this$fields = this.getFields();
        final Object other$fields = other.getFields();
        if (this$fields == null ? other$fields != null : !this$fields.equals(other$fields)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityExpertFormContextVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $signUpType = this.getSignUpType();
        result = result * PRIME + ($signUpType == null ? 43 : $signUpType.hashCode());
        final Object $expertForm = this.getExpertForm();
        result = result * PRIME + ($expertForm == null ? 43 : $expertForm.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $signStatus = this.getSignStatus();
        result = result * PRIME + ($signStatus == null ? 43 : $signStatus.hashCode());
        final Object $expertContractEnabled = this.getExpertContractEnabled();
        result = result * PRIME + ($expertContractEnabled == null ? 43 : $expertContractEnabled.hashCode());
        final Object $expertInvoiceEnabled = this.getExpertInvoiceEnabled();
        result = result * PRIME + ($expertInvoiceEnabled == null ? 43 : $expertInvoiceEnabled.hashCode());
        final Object $signTitle = this.getSignTitle();
        result = result * PRIME + ($signTitle == null ? 43 : $signTitle.hashCode());
        final Object $expertTask = this.getExpertTask();
        result = result * PRIME + ($expertTask == null ? 43 : $expertTask.hashCode());
        final Object $laborFeeItem = this.getLaborFeeItem();
        result = result * PRIME + ($laborFeeItem == null ? 43 : $laborFeeItem.hashCode());
        final Object $laborAmount = this.getLaborAmount();
        result = result * PRIME + ($laborAmount == null ? 43 : $laborAmount.hashCode());
        final Object $fields = this.getFields();
        result = result * PRIME + ($fields == null ? 43 : $fields.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityExpertFormContextVo(suId=" + this.getSuId() + ", subjectId=" + this.getSubjectId() + ", signUpType=" + this.getSignUpType() + ", signTitle=" + this.getSignTitle() + ", expertForm=" + this.getExpertForm() + ", recordId=" + this.getRecordId() + ", signStatus=" + this.getSignStatus() + ", expertTask=" + this.getExpertTask() + ", laborFeeItem=" + this.getLaborFeeItem() + ", laborAmount=" + this.getLaborAmount() + ", expertContractEnabled=" + this.getExpertContractEnabled() + ", expertInvoiceEnabled=" + this.getExpertInvoiceEnabled() + ", fields=" + this.getFields() + ")";
    }
}
