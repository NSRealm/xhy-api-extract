package com.shy.db.dto;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;

public class AdminMembershipPaymentUpdateDto {
    // 表单绑定接口由 controller 从登录令牌覆盖，前端传值不生效。
    private Integer shId;
    @NotNull(message = "缴费记录ID不能为空")
    private Integer id;
    // 编辑采用增量提交，省略缴费时间时保留锁后当前值。
    private Date createTime;
    @DecimalMin(value = "0.00", message = "实缴会费不能小于0")
    @DecimalMax(value = "99999999.99", message = "实缴会费不能超过99999999.99")
    private BigDecimal payment;
    private Date startTime;
    private Date endTime;
    @NotBlank(message = "修改原因不能为空")
    @Size(max = 50, message = "修改原因长度不能超过50个字符")
    private String reason;

    // 入参阶段先规范空白，使注解与业务校验均按去首尾空白后的长度判断。
    public void setReason(String reason) {
        this.reason = reason == null ? null : reason.trim();
    }

    @Size(max = 255, message = "缴费备注长度不能超过255个字符")
    private String note;

    public AdminMembershipPaymentUpdateDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getId() {
        return this.id;
    }

    public Date getCreateTime() {
        return this.createTime;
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

    public String getReason() {
        return this.reason;
    }

    public String getNote() {
        return this.note;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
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

    public void setNote(final String note) {
        this.note = note;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AdminMembershipPaymentUpdateDto)) return false;
        final AdminMembershipPaymentUpdateDto other = (AdminMembershipPaymentUpdateDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$payment = this.getPayment();
        final Object other$payment = other.getPayment();
        if (this$payment == null ? other$payment != null : !this$payment.equals(other$payment)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$reason = this.getReason();
        final Object other$reason = other.getReason();
        if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AdminMembershipPaymentUpdateDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $payment = this.getPayment();
        result = result * PRIME + ($payment == null ? 43 : $payment.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $reason = this.getReason();
        result = result * PRIME + ($reason == null ? 43 : $reason.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AdminMembershipPaymentUpdateDto(shId=" + this.getShId() + ", id=" + this.getId() + ", createTime=" + this.getCreateTime() + ", payment=" + this.getPayment() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", reason=" + this.getReason() + ", note=" + this.getNote() + ")";
    }
}
