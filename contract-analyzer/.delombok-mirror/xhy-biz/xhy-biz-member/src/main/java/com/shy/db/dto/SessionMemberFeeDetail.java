package com.shy.db.dto;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author lxl
 * @Description 按届统计会费缴纳数据传输类
 * @createTime 2023年04月04日 14:50:00
 */
public class SessionMemberFeeDetail {
    private Date createTime;
    private BigDecimal payed;
    private Long memberId;

    public SessionMemberFeeDetail() {
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public BigDecimal getPayed() {
        return this.payed;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setPayed(final BigDecimal payed) {
        this.payed = payed;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SessionMemberFeeDetail)) return false;
        final SessionMemberFeeDetail other = (SessionMemberFeeDetail) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$payed = this.getPayed();
        final Object other$payed = other.getPayed();
        if (this$payed == null ? other$payed != null : !this$payed.equals(other$payed)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SessionMemberFeeDetail;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $payed = this.getPayed();
        result = result * PRIME + ($payed == null ? 43 : $payed.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SessionMemberFeeDetail(createTime=" + this.getCreateTime() + ", payed=" + this.getPayed() + ", memberId=" + this.getMemberId() + ")";
    }
}
