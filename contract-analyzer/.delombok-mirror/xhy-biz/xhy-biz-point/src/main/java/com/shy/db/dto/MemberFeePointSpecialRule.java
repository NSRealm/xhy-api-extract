package com.shy.db.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;

/**
 * @author lxl
 * @Description 会费缴纳特殊缴费规则
 * @createTime 2023年11月15日 17:06:00
 */
public class MemberFeePointSpecialRule {
    @JsonFormat(pattern = "MM-dd")
    private Date deadline;
    private float weight;

    public MemberFeePointSpecialRule() {
    }

    public Date getDeadline() {
        return this.deadline;
    }

    public float getWeight() {
        return this.weight;
    }

    @JsonFormat(pattern = "MM-dd")
    public void setDeadline(final Date deadline) {
        this.deadline = deadline;
    }

    public void setWeight(final float weight) {
        this.weight = weight;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberFeePointSpecialRule)) return false;
        final MemberFeePointSpecialRule other = (MemberFeePointSpecialRule) o;
        if (!other.canEqual((Object) this)) return false;
        if (Float.compare(this.getWeight(), other.getWeight()) != 0) return false;
        final Object this$deadline = this.getDeadline();
        final Object other$deadline = other.getDeadline();
        if (this$deadline == null ? other$deadline != null : !this$deadline.equals(other$deadline)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberFeePointSpecialRule;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + Float.floatToIntBits(this.getWeight());
        final Object $deadline = this.getDeadline();
        result = result * PRIME + ($deadline == null ? 43 : $deadline.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberFeePointSpecialRule(deadline=" + this.getDeadline() + ", weight=" + this.getWeight() + ")";
    }
}
