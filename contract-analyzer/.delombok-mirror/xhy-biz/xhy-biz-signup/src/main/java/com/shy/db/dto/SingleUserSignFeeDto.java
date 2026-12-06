package com.shy.db.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.db.entity.XhySignUpUser;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

/**
 * @author lxl
 * @Description 报名提交数据传输类
 * @createTime 2024年06月04日 09:56:00
 */
public class SingleUserSignFeeDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "suId不能为空")
    private Long suId;
    private UserFormDto userInfo;
    @NotNull(message = "multiFees不能为空")
    private List<MultiFeeDto> multiFees;
    private Long userId;
    private Long memberId;
    /**
     * 单位直报或单位预报名选中的单位 ID，用于计算单位报价。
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
     * 是否请求单位预报名试算，服务端结合报名配置确认。
     */
    private Boolean companyPre;
    /**
     * 仅由微信试算入口按客户端版本设置。
     */
    @JsonIgnore
    private boolean estimateLegacyPreCompany;
    /**
     * 优惠券id
     */
    private Long voucherId;
    /**
     * 当前一次报名人数，用于单人费用预估时判断团购折扣门槛
     */
    private Integer signUpCount = 1;
    /**
     * 是否处于多人报名流程；多人中仅服务端识别的登录本人可享受特惠单位减免。
     */
    private Boolean multiRegister;

    public SingleUserSignFeeDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getSuId() {
        return this.suId;
    }

    public UserFormDto getUserInfo() {
        return this.userInfo;
    }

    public List<MultiFeeDto> getMultiFees() {
        return this.multiFees;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 单位直报或单位预报名选中的单位 ID，用于计算单位报价。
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
     * 是否请求单位预报名试算，服务端结合报名配置确认。
     */
    public Boolean getCompanyPre() {
        return this.companyPre;
    }

    /**
     * 仅由微信试算入口按客户端版本设置。
     */
    public boolean isEstimateLegacyPreCompany() {
        return this.estimateLegacyPreCompany;
    }

    /**
     * 优惠券id
     */
    public Long getVoucherId() {
        return this.voucherId;
    }

    /**
     * 当前一次报名人数，用于单人费用预估时判断团购折扣门槛
     */
    public Integer getSignUpCount() {
        return this.signUpCount;
    }

    /**
     * 是否处于多人报名流程；多人中仅服务端识别的登录本人可享受特惠单位减免。
     */
    public Boolean getMultiRegister() {
        return this.multiRegister;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setUserInfo(final UserFormDto userInfo) {
        this.userInfo = userInfo;
    }

    public void setMultiFees(final List<MultiFeeDto> multiFees) {
        this.multiFees = multiFees;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 单位直报或单位预报名选中的单位 ID，用于计算单位报价。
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
     * 是否请求单位预报名试算，服务端结合报名配置确认。
     */
    public void setCompanyPre(final Boolean companyPre) {
        this.companyPre = companyPre;
    }

    /**
     * 仅由微信试算入口按客户端版本设置。
     */
    @JsonIgnore
    public void setEstimateLegacyPreCompany(final boolean estimateLegacyPreCompany) {
        this.estimateLegacyPreCompany = estimateLegacyPreCompany;
    }

    /**
     * 优惠券id
     */
    public void setVoucherId(final Long voucherId) {
        this.voucherId = voucherId;
    }

    /**
     * 当前一次报名人数，用于单人费用预估时判断团购折扣门槛
     */
    public void setSignUpCount(final Integer signUpCount) {
        this.signUpCount = signUpCount;
    }

    /**
     * 是否处于多人报名流程；多人中仅服务端识别的登录本人可享受特惠单位减免。
     */
    public void setMultiRegister(final Boolean multiRegister) {
        this.multiRegister = multiRegister;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SingleUserSignFeeDto)) return false;
        final SingleUserSignFeeDto other = (SingleUserSignFeeDto) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isEstimateLegacyPreCompany() != other.isEstimateLegacyPreCompany()) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$delegateCompany = this.getDelegateCompany();
        final Object other$delegateCompany = other.getDelegateCompany();
        if (this$delegateCompany == null ? other$delegateCompany != null : !this$delegateCompany.equals(other$delegateCompany)) return false;
        final Object this$directCompanyRegister = this.getDirectCompanyRegister();
        final Object other$directCompanyRegister = other.getDirectCompanyRegister();
        if (this$directCompanyRegister == null ? other$directCompanyRegister != null : !this$directCompanyRegister.equals(other$directCompanyRegister)) return false;
        final Object this$companyPre = this.getCompanyPre();
        final Object other$companyPre = other.getCompanyPre();
        if (this$companyPre == null ? other$companyPre != null : !this$companyPre.equals(other$companyPre)) return false;
        final Object this$voucherId = this.getVoucherId();
        final Object other$voucherId = other.getVoucherId();
        if (this$voucherId == null ? other$voucherId != null : !this$voucherId.equals(other$voucherId)) return false;
        final Object this$signUpCount = this.getSignUpCount();
        final Object other$signUpCount = other.getSignUpCount();
        if (this$signUpCount == null ? other$signUpCount != null : !this$signUpCount.equals(other$signUpCount)) return false;
        final Object this$multiRegister = this.getMultiRegister();
        final Object other$multiRegister = other.getMultiRegister();
        if (this$multiRegister == null ? other$multiRegister != null : !this$multiRegister.equals(other$multiRegister)) return false;
        final Object this$userInfo = this.getUserInfo();
        final Object other$userInfo = other.getUserInfo();
        if (this$userInfo == null ? other$userInfo != null : !this$userInfo.equals(other$userInfo)) return false;
        final Object this$multiFees = this.getMultiFees();
        final Object other$multiFees = other.getMultiFees();
        if (this$multiFees == null ? other$multiFees != null : !this$multiFees.equals(other$multiFees)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SingleUserSignFeeDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isEstimateLegacyPreCompany() ? 79 : 97);
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $delegateCompany = this.getDelegateCompany();
        result = result * PRIME + ($delegateCompany == null ? 43 : $delegateCompany.hashCode());
        final Object $directCompanyRegister = this.getDirectCompanyRegister();
        result = result * PRIME + ($directCompanyRegister == null ? 43 : $directCompanyRegister.hashCode());
        final Object $companyPre = this.getCompanyPre();
        result = result * PRIME + ($companyPre == null ? 43 : $companyPre.hashCode());
        final Object $voucherId = this.getVoucherId();
        result = result * PRIME + ($voucherId == null ? 43 : $voucherId.hashCode());
        final Object $signUpCount = this.getSignUpCount();
        result = result * PRIME + ($signUpCount == null ? 43 : $signUpCount.hashCode());
        final Object $multiRegister = this.getMultiRegister();
        result = result * PRIME + ($multiRegister == null ? 43 : $multiRegister.hashCode());
        final Object $userInfo = this.getUserInfo();
        result = result * PRIME + ($userInfo == null ? 43 : $userInfo.hashCode());
        final Object $multiFees = this.getMultiFees();
        result = result * PRIME + ($multiFees == null ? 43 : $multiFees.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SingleUserSignFeeDto(shId=" + this.getShId() + ", suId=" + this.getSuId() + ", userInfo=" + this.getUserInfo() + ", multiFees=" + this.getMultiFees() + ", userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", companyId=" + this.getCompanyId() + ", delegateCompany=" + this.getDelegateCompany() + ", directCompanyRegister=" + this.getDirectCompanyRegister() + ", companyPre=" + this.getCompanyPre() + ", estimateLegacyPreCompany=" + this.isEstimateLegacyPreCompany() + ", voucherId=" + this.getVoucherId() + ", signUpCount=" + this.getSignUpCount() + ", multiRegister=" + this.getMultiRegister() + ")";
    }
}
