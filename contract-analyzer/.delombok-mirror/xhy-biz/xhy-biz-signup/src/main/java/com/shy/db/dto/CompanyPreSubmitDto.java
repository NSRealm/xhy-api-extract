package com.shy.db.dto;

import com.shy.db.entity.XhySignUpUser;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 单位预报名提交
 */
public class CompanyPreSubmitDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "suId不能为空")
    private Long suId;
    @NotNull(message = "companyId不能为空")
    private Long companyId;
    @NotNull(message = "signUpUser不能为空")
    private XhySignUpUser signUpUser;
    @NotEmpty(message = "请选择票种")
    private List<MultiFeeDto> multiFees;
    /**
     * 是否单位管理员代加（true 时校验管理员权限，不校验本人重复预报名）
     */
    private Boolean asAdmin;

    public CompanyPreSubmitDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getSuId() {
        return this.suId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public XhySignUpUser getSignUpUser() {
        return this.signUpUser;
    }

    public List<MultiFeeDto> getMultiFees() {
        return this.multiFees;
    }

    /**
     * 是否单位管理员代加（true 时校验管理员权限，不校验本人重复预报名）
     */
    public Boolean getAsAdmin() {
        return this.asAdmin;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setSignUpUser(final XhySignUpUser signUpUser) {
        this.signUpUser = signUpUser;
    }

    public void setMultiFees(final List<MultiFeeDto> multiFees) {
        this.multiFees = multiFees;
    }

    /**
     * 是否单位管理员代加（true 时校验管理员权限，不校验本人重复预报名）
     */
    public void setAsAdmin(final Boolean asAdmin) {
        this.asAdmin = asAdmin;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanyPreSubmitDto)) return false;
        final CompanyPreSubmitDto other = (CompanyPreSubmitDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$asAdmin = this.getAsAdmin();
        final Object other$asAdmin = other.getAsAdmin();
        if (this$asAdmin == null ? other$asAdmin != null : !this$asAdmin.equals(other$asAdmin)) return false;
        final Object this$signUpUser = this.getSignUpUser();
        final Object other$signUpUser = other.getSignUpUser();
        if (this$signUpUser == null ? other$signUpUser != null : !this$signUpUser.equals(other$signUpUser)) return false;
        final Object this$multiFees = this.getMultiFees();
        final Object other$multiFees = other.getMultiFees();
        if (this$multiFees == null ? other$multiFees != null : !this$multiFees.equals(other$multiFees)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanyPreSubmitDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $asAdmin = this.getAsAdmin();
        result = result * PRIME + ($asAdmin == null ? 43 : $asAdmin.hashCode());
        final Object $signUpUser = this.getSignUpUser();
        result = result * PRIME + ($signUpUser == null ? 43 : $signUpUser.hashCode());
        final Object $multiFees = this.getMultiFees();
        result = result * PRIME + ($multiFees == null ? 43 : $multiFees.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanyPreSubmitDto(shId=" + this.getShId() + ", suId=" + this.getSuId() + ", companyId=" + this.getCompanyId() + ", signUpUser=" + this.getSignUpUser() + ", multiFees=" + this.getMultiFees() + ", asAdmin=" + this.getAsAdmin() + ")";
    }
}
