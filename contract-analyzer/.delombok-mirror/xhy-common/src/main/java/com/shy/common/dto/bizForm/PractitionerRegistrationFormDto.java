package com.shy.common.dto.bizForm;

import com.shy.common.annotation.BizField;
import com.shy.common.annotation.Ignore;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.itfc.BizFormDtoToFieldAnswer;
import com.shy.common.itfc.FormAnswerTransfer;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description
 * @createTime 2024年06月24日 09:57:00
 */
public class PractitionerRegistrationFormDto implements BizFormDtoToFieldAnswer {
    @Ignore
    private Long practitionerType;
    @Ignore
    private Long practitionerId;
    @Ignore
    private Long id;
    @Ignore
    private Integer auditStatus;
    /**
     * 执业机构
     */
    @BizField(BizField.BizType.COMPANY_ID)
    @NotNull(message = "执业机构不能为空")
    private Long companyId;
    @Ignore
    private String companyName;
    /**
     * 登记编号
     */
    private String registrationNo;
    /**
     * 登记类型
     */
    @BizField(BizField.BizType.REGISTRATION_TYPE)
    private Integer registrationType;
    @Ignore
    private String registrationTypeName;
    /**
     * 登记状态  1 正常 0 注销
     */
    @BizField(BizField.BizType.STATUS)
    private Boolean status;
    /**
     * 登记时间/年审时间
     */
    private Date registrationTime;
    /**
     * 注销时间/年审有效期
     */
    private Date departTime;
    /**
     */
    @Ignore
    @NotNull(message = "表单答案不能为空")
    private List<FormFieldBo> formAnswers;

    public PractitionerRegistrationFormDto() {
    }

    public Long getPractitionerType() {
        return this.practitionerType;
    }

    public Long getPractitionerId() {
        return this.practitionerId;
    }

    public Long getId() {
        return this.id;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 执业机构
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 登记编号
     */
    public String getRegistrationNo() {
        return this.registrationNo;
    }

    /**
     * 登记类型
     */
    public Integer getRegistrationType() {
        return this.registrationType;
    }

    public String getRegistrationTypeName() {
        return this.registrationTypeName;
    }

    /**
     * 登记状态  1 正常 0 注销
     */
    public Boolean getStatus() {
        return this.status;
    }

    /**
     * 登记时间/年审时间
     */
    public Date getRegistrationTime() {
        return this.registrationTime;
    }

    /**
     * 注销时间/年审有效期
     */
    public Date getDepartTime() {
        return this.departTime;
    }

    /**
     */
    public List<FormFieldBo> getFormAnswers() {
        return this.formAnswers;
    }

    public void setPractitionerType(final Long practitionerType) {
        this.practitionerType = practitionerType;
    }

    public void setPractitionerId(final Long practitionerId) {
        this.practitionerId = practitionerId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 执业机构
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 登记编号
     */
    public void setRegistrationNo(final String registrationNo) {
        this.registrationNo = registrationNo;
    }

    /**
     * 登记类型
     */
    public void setRegistrationType(final Integer registrationType) {
        this.registrationType = registrationType;
    }

    public void setRegistrationTypeName(final String registrationTypeName) {
        this.registrationTypeName = registrationTypeName;
    }

    /**
     * 登记状态  1 正常 0 注销
     */
    public void setStatus(final Boolean status) {
        this.status = status;
    }

    /**
     * 登记时间/年审时间
     */
    public void setRegistrationTime(final Date registrationTime) {
        this.registrationTime = registrationTime;
    }

    /**
     * 注销时间/年审有效期
     */
    public void setDepartTime(final Date departTime) {
        this.departTime = departTime;
    }

    /**
     */
    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PractitionerRegistrationFormDto)) return false;
        final PractitionerRegistrationFormDto other = (PractitionerRegistrationFormDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$practitionerType = this.getPractitionerType();
        final Object other$practitionerType = other.getPractitionerType();
        if (this$practitionerType == null ? other$practitionerType != null : !this$practitionerType.equals(other$practitionerType)) return false;
        final Object this$practitionerId = this.getPractitionerId();
        final Object other$practitionerId = other.getPractitionerId();
        if (this$practitionerId == null ? other$practitionerId != null : !this$practitionerId.equals(other$practitionerId)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$registrationType = this.getRegistrationType();
        final Object other$registrationType = other.getRegistrationType();
        if (this$registrationType == null ? other$registrationType != null : !this$registrationType.equals(other$registrationType)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$registrationNo = this.getRegistrationNo();
        final Object other$registrationNo = other.getRegistrationNo();
        if (this$registrationNo == null ? other$registrationNo != null : !this$registrationNo.equals(other$registrationNo)) return false;
        final Object this$registrationTypeName = this.getRegistrationTypeName();
        final Object other$registrationTypeName = other.getRegistrationTypeName();
        if (this$registrationTypeName == null ? other$registrationTypeName != null : !this$registrationTypeName.equals(other$registrationTypeName)) return false;
        final Object this$registrationTime = this.getRegistrationTime();
        final Object other$registrationTime = other.getRegistrationTime();
        if (this$registrationTime == null ? other$registrationTime != null : !this$registrationTime.equals(other$registrationTime)) return false;
        final Object this$departTime = this.getDepartTime();
        final Object other$departTime = other.getDepartTime();
        if (this$departTime == null ? other$departTime != null : !this$departTime.equals(other$departTime)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PractitionerRegistrationFormDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $practitionerType = this.getPractitionerType();
        result = result * PRIME + ($practitionerType == null ? 43 : $practitionerType.hashCode());
        final Object $practitionerId = this.getPractitionerId();
        result = result * PRIME + ($practitionerId == null ? 43 : $practitionerId.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $registrationType = this.getRegistrationType();
        result = result * PRIME + ($registrationType == null ? 43 : $registrationType.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $registrationNo = this.getRegistrationNo();
        result = result * PRIME + ($registrationNo == null ? 43 : $registrationNo.hashCode());
        final Object $registrationTypeName = this.getRegistrationTypeName();
        result = result * PRIME + ($registrationTypeName == null ? 43 : $registrationTypeName.hashCode());
        final Object $registrationTime = this.getRegistrationTime();
        result = result * PRIME + ($registrationTime == null ? 43 : $registrationTime.hashCode());
        final Object $departTime = this.getDepartTime();
        result = result * PRIME + ($departTime == null ? 43 : $departTime.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PractitionerRegistrationFormDto(practitionerType=" + this.getPractitionerType() + ", practitionerId=" + this.getPractitionerId() + ", id=" + this.getId() + ", auditStatus=" + this.getAuditStatus() + ", companyId=" + this.getCompanyId() + ", companyName=" + this.getCompanyName() + ", registrationNo=" + this.getRegistrationNo() + ", registrationType=" + this.getRegistrationType() + ", registrationTypeName=" + this.getRegistrationTypeName() + ", status=" + this.getStatus() + ", registrationTime=" + this.getRegistrationTime() + ", departTime=" + this.getDepartTime() + ", formAnswers=" + this.getFormAnswers() + ")";
    }
}
