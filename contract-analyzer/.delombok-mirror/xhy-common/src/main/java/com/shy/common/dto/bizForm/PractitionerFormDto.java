package com.shy.common.dto.bizForm;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.itfc.BizFormDtoToFieldAnswer;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2023年11月30日 14:41:00
 */
public class PractitionerFormDto implements BizFormDtoToFieldAnswer, TenantShIdBody {
    private Integer shId;
    private Long mcId;
    /**
     * 执业机构id
     */
    private Long companyId;
    private Integer certId;
    private Long subjectId;
    private Long id;
    private Long typeId;
    private String typeName;
    private String username;
    private Long formId;
    private Integer auditStatus;
    private Date auditTime;
    private String reason;
    /**
     * 最新登记信息
     */
    private PractitionerRegistrationFormDto registration;
    /**
     */
    private List<FormFieldBo> formAnswers;
    /**
     * 当前表单答案是否来自待审核暂存数据。
     */
    private Boolean pendingFormAnswers;
    private Long evaluationFormId;
    /**
     * 仪器设备列表；null 表示不改设备，空列表表示清空设备。
     * 仅从业机构（subjectType=2）注册/更新时生效。
     */
    private List<PractitionerEquipmentItem> equipmentList;
    /**
     * 该用户在该从业类型下正在处理中的申请（{@code applyStatus = 0}）；无则为 null。
     * <p>
     * 端侧进入办理页时据此把「申请审核中」直接显示到按钮上，不必等提交才被后端拦下。
     */
    private PendingPractitionerApplyBo pendingApply;

    public PractitionerFormDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getMcId() {
        return this.mcId;
    }

    /**
     * 执业机构id
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Long getId() {
        return this.id;
    }

    public Long getTypeId() {
        return this.typeId;
    }

    public String getTypeName() {
        return this.typeName;
    }

    public String getUsername() {
        return this.username;
    }

    public Long getFormId() {
        return this.formId;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public Date getAuditTime() {
        return this.auditTime;
    }

    public String getReason() {
        return this.reason;
    }

    /**
     * 最新登记信息
     */
    public PractitionerRegistrationFormDto getRegistration() {
        return this.registration;
    }

    /**
     */
    public List<FormFieldBo> getFormAnswers() {
        return this.formAnswers;
    }

    /**
     * 当前表单答案是否来自待审核暂存数据。
     */
    public Boolean getPendingFormAnswers() {
        return this.pendingFormAnswers;
    }

    public Long getEvaluationFormId() {
        return this.evaluationFormId;
    }

    /**
     * 仪器设备列表；null 表示不改设备，空列表表示清空设备。
     * 仅从业机构（subjectType=2）注册/更新时生效。
     */
    public List<PractitionerEquipmentItem> getEquipmentList() {
        return this.equipmentList;
    }

    /**
     * 该用户在该从业类型下正在处理中的申请（{@code applyStatus = 0}）；无则为 null。
     * <p>
     * 端侧进入办理页时据此把「申请审核中」直接显示到按钮上，不必等提交才被后端拦下。
     */
    public PendingPractitionerApplyBo getPendingApply() {
        return this.pendingApply;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    /**
     * 执业机构id
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setTypeId(final Long typeId) {
        this.typeId = typeId;
    }

    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setAuditTime(final Date auditTime) {
        this.auditTime = auditTime;
    }

    public void setReason(final String reason) {
        this.reason = reason;
    }

    /**
     * 最新登记信息
     */
    public void setRegistration(final PractitionerRegistrationFormDto registration) {
        this.registration = registration;
    }

    /**
     */
    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    /**
     * 当前表单答案是否来自待审核暂存数据。
     */
    public void setPendingFormAnswers(final Boolean pendingFormAnswers) {
        this.pendingFormAnswers = pendingFormAnswers;
    }

    public void setEvaluationFormId(final Long evaluationFormId) {
        this.evaluationFormId = evaluationFormId;
    }

    /**
     * 仪器设备列表；null 表示不改设备，空列表表示清空设备。
     * 仅从业机构（subjectType=2）注册/更新时生效。
     */
    public void setEquipmentList(final List<PractitionerEquipmentItem> equipmentList) {
        this.equipmentList = equipmentList;
    }

    /**
     * 该用户在该从业类型下正在处理中的申请（{@code applyStatus = 0}）；无则为 null。
     * <p>
     * 端侧进入办理页时据此把「申请审核中」直接显示到按钮上，不必等提交才被后端拦下。
     */
    public void setPendingApply(final PendingPractitionerApplyBo pendingApply) {
        this.pendingApply = pendingApply;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PractitionerFormDto)) return false;
        final PractitionerFormDto other = (PractitionerFormDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$typeId = this.getTypeId();
        final Object other$typeId = other.getTypeId();
        if (this$typeId == null ? other$typeId != null : !this$typeId.equals(other$typeId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$pendingFormAnswers = this.getPendingFormAnswers();
        final Object other$pendingFormAnswers = other.getPendingFormAnswers();
        if (this$pendingFormAnswers == null ? other$pendingFormAnswers != null : !this$pendingFormAnswers.equals(other$pendingFormAnswers)) return false;
        final Object this$evaluationFormId = this.getEvaluationFormId();
        final Object other$evaluationFormId = other.getEvaluationFormId();
        if (this$evaluationFormId == null ? other$evaluationFormId != null : !this$evaluationFormId.equals(other$evaluationFormId)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$auditTime = this.getAuditTime();
        final Object other$auditTime = other.getAuditTime();
        if (this$auditTime == null ? other$auditTime != null : !this$auditTime.equals(other$auditTime)) return false;
        final Object this$reason = this.getReason();
        final Object other$reason = other.getReason();
        if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) return false;
        final Object this$registration = this.getRegistration();
        final Object other$registration = other.getRegistration();
        if (this$registration == null ? other$registration != null : !this$registration.equals(other$registration)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        final Object this$equipmentList = this.getEquipmentList();
        final Object other$equipmentList = other.getEquipmentList();
        if (this$equipmentList == null ? other$equipmentList != null : !this$equipmentList.equals(other$equipmentList)) return false;
        final Object this$pendingApply = this.getPendingApply();
        final Object other$pendingApply = other.getPendingApply();
        if (this$pendingApply == null ? other$pendingApply != null : !this$pendingApply.equals(other$pendingApply)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PractitionerFormDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $typeId = this.getTypeId();
        result = result * PRIME + ($typeId == null ? 43 : $typeId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $pendingFormAnswers = this.getPendingFormAnswers();
        result = result * PRIME + ($pendingFormAnswers == null ? 43 : $pendingFormAnswers.hashCode());
        final Object $evaluationFormId = this.getEvaluationFormId();
        result = result * PRIME + ($evaluationFormId == null ? 43 : $evaluationFormId.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $auditTime = this.getAuditTime();
        result = result * PRIME + ($auditTime == null ? 43 : $auditTime.hashCode());
        final Object $reason = this.getReason();
        result = result * PRIME + ($reason == null ? 43 : $reason.hashCode());
        final Object $registration = this.getRegistration();
        result = result * PRIME + ($registration == null ? 43 : $registration.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        final Object $equipmentList = this.getEquipmentList();
        result = result * PRIME + ($equipmentList == null ? 43 : $equipmentList.hashCode());
        final Object $pendingApply = this.getPendingApply();
        result = result * PRIME + ($pendingApply == null ? 43 : $pendingApply.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PractitionerFormDto(shId=" + this.getShId() + ", mcId=" + this.getMcId() + ", companyId=" + this.getCompanyId() + ", certId=" + this.getCertId() + ", subjectId=" + this.getSubjectId() + ", id=" + this.getId() + ", typeId=" + this.getTypeId() + ", typeName=" + this.getTypeName() + ", username=" + this.getUsername() + ", formId=" + this.getFormId() + ", auditStatus=" + this.getAuditStatus() + ", auditTime=" + this.getAuditTime() + ", reason=" + this.getReason() + ", registration=" + this.getRegistration() + ", formAnswers=" + this.getFormAnswers() + ", pendingFormAnswers=" + this.getPendingFormAnswers() + ", evaluationFormId=" + this.getEvaluationFormId() + ", equipmentList=" + this.getEquipmentList() + ", pendingApply=" + this.getPendingApply() + ")";
    }
}
