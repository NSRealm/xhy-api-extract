package com.shy.db.dto;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;

public class AdminMembershipPaymentAddDto {
    // 表单绑定接口由 controller 从登录令牌覆盖，前端传值不生效。
    private Integer shId;
    @NotNull(message = "会员ID不能为空")
    private Long memberId;
    @NotNull(message = "支付人不能为空")
    private Long userId;
    @NotNull(message = "会费计价版本不能为空")
    private Integer memberFeePricingVersion;
    @NotBlank(message = "请选择会费套餐")
    @Size(max = 64, message = "会费套餐标识长度不能超过64个字符")
    private String memberFeeOptionKey;
    @DecimalMin(value = "0.00", message = "实缴会费不能小于0元")
    @Digits(integer = 8, fraction = 2, message = "实缴会费不能超过99999999.99元且最多保留两位小数")
    private BigDecimal payment;
    private Date startTime;
    private Date endTime;
    @NotNull(message = "支付方式不能为空")
    private Integer payType;
    private Date createTime;
    @Size(max = 255, message = "缴费备注长度不能超过255个字符")
    private String note;

    public AdminMembershipPaymentAddDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getMemberFeePricingVersion() {
        return this.memberFeePricingVersion;
    }

    public String getMemberFeeOptionKey() {
        return this.memberFeeOptionKey;
    }

    public BigDecimal getPayment() {
        return this.payment;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public Integer getPayType() {
        return this.payType;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public String getNote() {
        return this.note;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberFeePricingVersion(final Integer memberFeePricingVersion) {
        this.memberFeePricingVersion = memberFeePricingVersion;
    }

    public void setMemberFeeOptionKey(final String memberFeeOptionKey) {
        this.memberFeeOptionKey = memberFeeOptionKey;
    }

    public void setPayment(final BigDecimal payment) {
        this.payment = payment;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AdminMembershipPaymentAddDto)) return false;
        final AdminMembershipPaymentAddDto other = (AdminMembershipPaymentAddDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberFeePricingVersion = this.getMemberFeePricingVersion();
        final Object other$memberFeePricingVersion = other.getMemberFeePricingVersion();
        if (this$memberFeePricingVersion == null ? other$memberFeePricingVersion != null : !this$memberFeePricingVersion.equals(other$memberFeePricingVersion)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$memberFeeOptionKey = this.getMemberFeeOptionKey();
        final Object other$memberFeeOptionKey = other.getMemberFeeOptionKey();
        if (this$memberFeeOptionKey == null ? other$memberFeeOptionKey != null : !this$memberFeeOptionKey.equals(other$memberFeeOptionKey)) return false;
        final Object this$payment = this.getPayment();
        final Object other$payment = other.getPayment();
        if (this$payment == null ? other$payment != null : !this$payment.equals(other$payment)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AdminMembershipPaymentAddDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberFeePricingVersion = this.getMemberFeePricingVersion();
        result = result * PRIME + ($memberFeePricingVersion == null ? 43 : $memberFeePricingVersion.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $memberFeeOptionKey = this.getMemberFeeOptionKey();
        result = result * PRIME + ($memberFeeOptionKey == null ? 43 : $memberFeeOptionKey.hashCode());
        final Object $payment = this.getPayment();
        result = result * PRIME + ($payment == null ? 43 : $payment.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AdminMembershipPaymentAddDto(shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", memberFeePricingVersion=" + this.getMemberFeePricingVersion() + ", memberFeeOptionKey=" + this.getMemberFeeOptionKey() + ", payment=" + this.getPayment() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", payType=" + this.getPayType() + ", createTime=" + this.getCreateTime() + ", note=" + this.getNote() + ")";
    }
}
