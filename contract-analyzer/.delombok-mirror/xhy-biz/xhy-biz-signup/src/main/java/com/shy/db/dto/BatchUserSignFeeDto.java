package com.shy.db.dto;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 会员端多人报名批量费用预览请求。
 *
 * @author lxl
 */
public class BatchUserSignFeeDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "suId不能为空")
    private Long suId;
    /**
     * 按小程序多人报名列表顺序提交，服务端按同一顺序返回费用结果。
     */
    @NotEmpty(message = "报名人员不能为空")
    @Size(max = 50, message = "一次最多预览50名报名人员")
    @Valid
    private List<BatchUserSignFeeItemDto> userFeeList;
    /**
     * 当前多人报名列表人数，用于团购门槛计算；userFeeList 仅包含有票种的人员时可以小于该数量。
     */
    @NotNull(message = "报名人数不能为空")
    @Min(value = 1, message = "报名人数必须大于0")
    private Integer signUpCount;
    /**
     * 是否处于多人报名流程；多人中仅服务端识别的登录本人可享受特惠单位减免。
     */
    private Boolean multiRegister;

    public BatchUserSignFeeDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getSuId() {
        return this.suId;
    }

    /**
     * 按小程序多人报名列表顺序提交，服务端按同一顺序返回费用结果。
     */
    public List<BatchUserSignFeeItemDto> getUserFeeList() {
        return this.userFeeList;
    }

    /**
     * 当前多人报名列表人数，用于团购门槛计算；userFeeList 仅包含有票种的人员时可以小于该数量。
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

    /**
     * 按小程序多人报名列表顺序提交，服务端按同一顺序返回费用结果。
     */
    public void setUserFeeList(final List<BatchUserSignFeeItemDto> userFeeList) {
        this.userFeeList = userFeeList;
    }

    /**
     * 当前多人报名列表人数，用于团购门槛计算；userFeeList 仅包含有票种的人员时可以小于该数量。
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
        if (!(o instanceof BatchUserSignFeeDto)) return false;
        final BatchUserSignFeeDto other = (BatchUserSignFeeDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$signUpCount = this.getSignUpCount();
        final Object other$signUpCount = other.getSignUpCount();
        if (this$signUpCount == null ? other$signUpCount != null : !this$signUpCount.equals(other$signUpCount)) return false;
        final Object this$multiRegister = this.getMultiRegister();
        final Object other$multiRegister = other.getMultiRegister();
        if (this$multiRegister == null ? other$multiRegister != null : !this$multiRegister.equals(other$multiRegister)) return false;
        final Object this$userFeeList = this.getUserFeeList();
        final Object other$userFeeList = other.getUserFeeList();
        if (this$userFeeList == null ? other$userFeeList != null : !this$userFeeList.equals(other$userFeeList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BatchUserSignFeeDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $signUpCount = this.getSignUpCount();
        result = result * PRIME + ($signUpCount == null ? 43 : $signUpCount.hashCode());
        final Object $multiRegister = this.getMultiRegister();
        result = result * PRIME + ($multiRegister == null ? 43 : $multiRegister.hashCode());
        final Object $userFeeList = this.getUserFeeList();
        result = result * PRIME + ($userFeeList == null ? 43 : $userFeeList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BatchUserSignFeeDto(shId=" + this.getShId() + ", suId=" + this.getSuId() + ", userFeeList=" + this.getUserFeeList() + ", signUpCount=" + this.getSignUpCount() + ", multiRegister=" + this.getMultiRegister() + ")";
    }
}
