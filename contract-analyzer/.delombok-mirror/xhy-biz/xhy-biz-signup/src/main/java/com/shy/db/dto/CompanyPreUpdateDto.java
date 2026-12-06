package com.shy.db.dto;

import com.shy.db.entity.XhySignUpUser;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 单位管理员修改待报名池预报名
 */
public class CompanyPreUpdateDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "preId不能为空")
    private Long preId;
    @NotNull(message = "signUpUser不能为空")
    private XhySignUpUser signUpUser;
    @NotEmpty(message = "请选择票种")
    private List<MultiFeeDto> multiFees;

    public CompanyPreUpdateDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getPreId() {
        return this.preId;
    }

    public XhySignUpUser getSignUpUser() {
        return this.signUpUser;
    }

    public List<MultiFeeDto> getMultiFees() {
        return this.multiFees;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setPreId(final Long preId) {
        this.preId = preId;
    }

    public void setSignUpUser(final XhySignUpUser signUpUser) {
        this.signUpUser = signUpUser;
    }

    public void setMultiFees(final List<MultiFeeDto> multiFees) {
        this.multiFees = multiFees;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanyPreUpdateDto)) return false;
        final CompanyPreUpdateDto other = (CompanyPreUpdateDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$preId = this.getPreId();
        final Object other$preId = other.getPreId();
        if (this$preId == null ? other$preId != null : !this$preId.equals(other$preId)) return false;
        final Object this$signUpUser = this.getSignUpUser();
        final Object other$signUpUser = other.getSignUpUser();
        if (this$signUpUser == null ? other$signUpUser != null : !this$signUpUser.equals(other$signUpUser)) return false;
        final Object this$multiFees = this.getMultiFees();
        final Object other$multiFees = other.getMultiFees();
        if (this$multiFees == null ? other$multiFees != null : !this$multiFees.equals(other$multiFees)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanyPreUpdateDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $preId = this.getPreId();
        result = result * PRIME + ($preId == null ? 43 : $preId.hashCode());
        final Object $signUpUser = this.getSignUpUser();
        result = result * PRIME + ($signUpUser == null ? 43 : $signUpUser.hashCode());
        final Object $multiFees = this.getMultiFees();
        result = result * PRIME + ($multiFees == null ? 43 : $multiFees.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanyPreUpdateDto(shId=" + this.getShId() + ", preId=" + this.getPreId() + ", signUpUser=" + this.getSignUpUser() + ", multiFees=" + this.getMultiFees() + ")";
    }
}
