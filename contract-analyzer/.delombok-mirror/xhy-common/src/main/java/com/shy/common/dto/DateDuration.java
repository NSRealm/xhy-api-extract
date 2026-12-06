package com.shy.common.dto;

import cn.hutool.core.date.DateUtil;
import java.util.Date;

/**
 * @author lxl
 * @Description 表述日期区间
 * @createTime 2025年03月03日 09:39:00
 */
public class DateDuration {
    private Date startTime;
    private Date endTime;

    public Date getEndTime() {
        return endTime == null ? null : DateUtil.endOfDay(endTime);
    }

    public DateDuration() {
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DateDuration)) return false;
        final DateDuration other = (DateDuration) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DateDuration;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DateDuration(startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ")";
    }
}
