package com.shy.db.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Schema(description = "代金券职务集合dto")
public class VoucherGivenJobDto implements Serializable {
    /**
     * 职务id
     */
    @NotNull(message = "职务id不能为空！")
    @Schema(description = "职务id")
    private Integer jobId;
    /**
     * 代金券发放数量
     */
    @NotNull(message = "代金券发放数量不能为空！")
    @Schema(description = "代金券发放数量")
    private Integer givenNum;
    /**
     * 抵扣金额
     */
    @NotNull(message = "抵扣金额不能为空！")
    @Schema(description = "抵扣金额")
    private BigDecimal amount;

    public VoucherGivenJobDto() {
    }

    /**
     * 职务id
     */
    public Integer getJobId() {
        return this.jobId;
    }

    /**
     * 代金券发放数量
     */
    public Integer getGivenNum() {
        return this.givenNum;
    }

    /**
     * 抵扣金额
     */
    public BigDecimal getAmount() {
        return this.amount;
    }

    /**
     * 职务id
     */
    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    /**
     * 代金券发放数量
     */
    public void setGivenNum(final Integer givenNum) {
        this.givenNum = givenNum;
    }

    /**
     * 抵扣金额
     */
    public void setAmount(final BigDecimal amount) {
        this.amount = amount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoucherGivenJobDto)) return false;
        final VoucherGivenJobDto other = (VoucherGivenJobDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$givenNum = this.getGivenNum();
        final Object other$givenNum = other.getGivenNum();
        if (this$givenNum == null ? other$givenNum != null : !this$givenNum.equals(other$givenNum)) return false;
        final Object this$amount = this.getAmount();
        final Object other$amount = other.getAmount();
        if (this$amount == null ? other$amount != null : !this$amount.equals(other$amount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoucherGivenJobDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $givenNum = this.getGivenNum();
        result = result * PRIME + ($givenNum == null ? 43 : $givenNum.hashCode());
        final Object $amount = this.getAmount();
        result = result * PRIME + ($amount == null ? 43 : $amount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoucherGivenJobDto(jobId=" + this.getJobId() + ", givenNum=" + this.getGivenNum() + ", amount=" + this.getAmount() + ")";
    }
}
