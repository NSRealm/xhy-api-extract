package com.shy.common.dto.practitioner;

import com.shy.common.dto.bizForm.PractitionerFormDto;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Date;

public class PractitionerApplyCommitDto {
    /**
     * 1注册 2离职 3变更机构
     */
    @NotNull(message = "申请类型不能为空")
    private Integer applyType;
    @Valid
    @NotNull(message = "从业信息不能为空")
    private PractitionerFormDto practitionerForm;
    /**
     * 离职/变更时原登记ID
     */
    private Long registrationId;
    /**
     * 离职/变更时注销时间
     */
    private Date departTime;

    public PractitionerApplyCommitDto() {
    }

    /**
     * 1注册 2离职 3变更机构
     */
    public Integer getApplyType() {
        return this.applyType;
    }

    public PractitionerFormDto getPractitionerForm() {
        return this.practitionerForm;
    }

    /**
     * 离职/变更时原登记ID
     */
    public Long getRegistrationId() {
        return this.registrationId;
    }

    /**
     * 离职/变更时注销时间
     */
    public Date getDepartTime() {
        return this.departTime;
    }

    /**
     * 1注册 2离职 3变更机构
     */
    public void setApplyType(final Integer applyType) {
        this.applyType = applyType;
    }

    public void setPractitionerForm(final PractitionerFormDto practitionerForm) {
        this.practitionerForm = practitionerForm;
    }

    /**
     * 离职/变更时原登记ID
     */
    public void setRegistrationId(final Long registrationId) {
        this.registrationId = registrationId;
    }

    /**
     * 离职/变更时注销时间
     */
    public void setDepartTime(final Date departTime) {
        this.departTime = departTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PractitionerApplyCommitDto)) return false;
        final PractitionerApplyCommitDto other = (PractitionerApplyCommitDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$applyType = this.getApplyType();
        final Object other$applyType = other.getApplyType();
        if (this$applyType == null ? other$applyType != null : !this$applyType.equals(other$applyType)) return false;
        final Object this$registrationId = this.getRegistrationId();
        final Object other$registrationId = other.getRegistrationId();
        if (this$registrationId == null ? other$registrationId != null : !this$registrationId.equals(other$registrationId)) return false;
        final Object this$practitionerForm = this.getPractitionerForm();
        final Object other$practitionerForm = other.getPractitionerForm();
        if (this$practitionerForm == null ? other$practitionerForm != null : !this$practitionerForm.equals(other$practitionerForm)) return false;
        final Object this$departTime = this.getDepartTime();
        final Object other$departTime = other.getDepartTime();
        if (this$departTime == null ? other$departTime != null : !this$departTime.equals(other$departTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PractitionerApplyCommitDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $applyType = this.getApplyType();
        result = result * PRIME + ($applyType == null ? 43 : $applyType.hashCode());
        final Object $registrationId = this.getRegistrationId();
        result = result * PRIME + ($registrationId == null ? 43 : $registrationId.hashCode());
        final Object $practitionerForm = this.getPractitionerForm();
        result = result * PRIME + ($practitionerForm == null ? 43 : $practitionerForm.hashCode());
        final Object $departTime = this.getDepartTime();
        result = result * PRIME + ($departTime == null ? 43 : $departTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PractitionerApplyCommitDto(applyType=" + this.getApplyType() + ", practitionerForm=" + this.getPractitionerForm() + ", registrationId=" + this.getRegistrationId() + ", departTime=" + this.getDepartTime() + ")";
    }
}
