package com.shy.common.bo;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

/**
 * @author lxl
 * @Description 会员等级折扣/项目提交次数限制配置
 * @createTime 2025年08月18日 11:20:00
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class JobItemSetting {
    private String jobName;
    private Integer id;
    private BigDecimal discount;
    private Integer decCommitLimit;

    public JobItemSetting() {
    }

    public String getJobName() {
        return this.jobName;
    }

    public Integer getId() {
        return this.id;
    }

    public BigDecimal getDiscount() {
        return this.discount;
    }

    public Integer getDecCommitLimit() {
        return this.decCommitLimit;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setDiscount(final BigDecimal discount) {
        this.discount = discount;
    }

    public void setDecCommitLimit(final Integer decCommitLimit) {
        this.decCommitLimit = decCommitLimit;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof JobItemSetting)) return false;
        final JobItemSetting other = (JobItemSetting) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$decCommitLimit = this.getDecCommitLimit();
        final Object other$decCommitLimit = other.getDecCommitLimit();
        if (this$decCommitLimit == null ? other$decCommitLimit != null : !this$decCommitLimit.equals(other$decCommitLimit)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$discount = this.getDiscount();
        final Object other$discount = other.getDiscount();
        if (this$discount == null ? other$discount != null : !this$discount.equals(other$discount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof JobItemSetting;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $decCommitLimit = this.getDecCommitLimit();
        result = result * PRIME + ($decCommitLimit == null ? 43 : $decCommitLimit.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $discount = this.getDiscount();
        result = result * PRIME + ($discount == null ? 43 : $discount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "JobItemSetting(jobName=" + this.getJobName() + ", id=" + this.getId() + ", discount=" + this.getDiscount() + ", decCommitLimit=" + this.getDecCommitLimit() + ")";
    }
}
