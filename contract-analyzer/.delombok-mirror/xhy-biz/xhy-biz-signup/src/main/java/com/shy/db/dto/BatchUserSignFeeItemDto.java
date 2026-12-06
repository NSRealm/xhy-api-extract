package com.shy.db.dto;

import com.shy.common.dto.bizForm.UserFormDto;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 会员端批量费用预览中的单个人员费用参数。
 *
 * @author lxl
 */
public class BatchUserSignFeeItemDto {
    @NotNull(message = "报名人员信息不能为空")
    private UserFormDto userInfo;
    /**
     * 当前人员选择的票种和附加费用；允许为空列表以兼容无费用报名事项。
     */
    @NotNull(message = "费用信息不能为空")
    private List<MultiFeeDto> multiFees;
    /**
     * 直接单位报名代表单位 id（字段收敛：统一用 companyId，参与单位折扣计算）。
     */
    private Long companyId;
    /**
     * 兼容老端字段（4.4 引入 delegateCompany，4.9 收敛到 companyId）；老版本小程序仍传，暂保留，观察后移除。
     */
    private Long delegateCompany;
    /**
     * 是否直接单位报名（无需单位审核）。
     */
    private Boolean directCompanyRegister;
    /**
     * 当前人员使用的代金券，仅用于本次费用预览。
     */
    private Long voucherId;

    public BatchUserSignFeeItemDto() {
    }

    public UserFormDto getUserInfo() {
        return this.userInfo;
    }

    /**
     * 当前人员选择的票种和附加费用；允许为空列表以兼容无费用报名事项。
     */
    public List<MultiFeeDto> getMultiFees() {
        return this.multiFees;
    }

    /**
     * 直接单位报名代表单位 id（字段收敛：统一用 companyId，参与单位折扣计算）。
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 兼容老端字段（4.4 引入 delegateCompany，4.9 收敛到 companyId）；老版本小程序仍传，暂保留，观察后移除。
     */
    public Long getDelegateCompany() {
        return this.delegateCompany;
    }

    /**
     * 是否直接单位报名（无需单位审核）。
     */
    public Boolean getDirectCompanyRegister() {
        return this.directCompanyRegister;
    }

    /**
     * 当前人员使用的代金券，仅用于本次费用预览。
     */
    public Long getVoucherId() {
        return this.voucherId;
    }

    public void setUserInfo(final UserFormDto userInfo) {
        this.userInfo = userInfo;
    }

    /**
     * 当前人员选择的票种和附加费用；允许为空列表以兼容无费用报名事项。
     */
    public void setMultiFees(final List<MultiFeeDto> multiFees) {
        this.multiFees = multiFees;
    }

    /**
     * 直接单位报名代表单位 id（字段收敛：统一用 companyId，参与单位折扣计算）。
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 兼容老端字段（4.4 引入 delegateCompany，4.9 收敛到 companyId）；老版本小程序仍传，暂保留，观察后移除。
     */
    public void setDelegateCompany(final Long delegateCompany) {
        this.delegateCompany = delegateCompany;
    }

    /**
     * 是否直接单位报名（无需单位审核）。
     */
    public void setDirectCompanyRegister(final Boolean directCompanyRegister) {
        this.directCompanyRegister = directCompanyRegister;
    }

    /**
     * 当前人员使用的代金券，仅用于本次费用预览。
     */
    public void setVoucherId(final Long voucherId) {
        this.voucherId = voucherId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BatchUserSignFeeItemDto)) return false;
        final BatchUserSignFeeItemDto other = (BatchUserSignFeeItemDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$delegateCompany = this.getDelegateCompany();
        final Object other$delegateCompany = other.getDelegateCompany();
        if (this$delegateCompany == null ? other$delegateCompany != null : !this$delegateCompany.equals(other$delegateCompany)) return false;
        final Object this$directCompanyRegister = this.getDirectCompanyRegister();
        final Object other$directCompanyRegister = other.getDirectCompanyRegister();
        if (this$directCompanyRegister == null ? other$directCompanyRegister != null : !this$directCompanyRegister.equals(other$directCompanyRegister)) return false;
        final Object this$voucherId = this.getVoucherId();
        final Object other$voucherId = other.getVoucherId();
        if (this$voucherId == null ? other$voucherId != null : !this$voucherId.equals(other$voucherId)) return false;
        final Object this$userInfo = this.getUserInfo();
        final Object other$userInfo = other.getUserInfo();
        if (this$userInfo == null ? other$userInfo != null : !this$userInfo.equals(other$userInfo)) return false;
        final Object this$multiFees = this.getMultiFees();
        final Object other$multiFees = other.getMultiFees();
        if (this$multiFees == null ? other$multiFees != null : !this$multiFees.equals(other$multiFees)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BatchUserSignFeeItemDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $delegateCompany = this.getDelegateCompany();
        result = result * PRIME + ($delegateCompany == null ? 43 : $delegateCompany.hashCode());
        final Object $directCompanyRegister = this.getDirectCompanyRegister();
        result = result * PRIME + ($directCompanyRegister == null ? 43 : $directCompanyRegister.hashCode());
        final Object $voucherId = this.getVoucherId();
        result = result * PRIME + ($voucherId == null ? 43 : $voucherId.hashCode());
        final Object $userInfo = this.getUserInfo();
        result = result * PRIME + ($userInfo == null ? 43 : $userInfo.hashCode());
        final Object $multiFees = this.getMultiFees();
        result = result * PRIME + ($multiFees == null ? 43 : $multiFees.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BatchUserSignFeeItemDto(userInfo=" + this.getUserInfo() + ", multiFees=" + this.getMultiFees() + ", companyId=" + this.getCompanyId() + ", delegateCompany=" + this.getDelegateCompany() + ", directCompanyRegister=" + this.getDirectCompanyRegister() + ", voucherId=" + this.getVoucherId() + ")";
    }
}
