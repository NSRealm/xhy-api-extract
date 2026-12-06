package com.shy.db.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;

/**
 * 按会员列表筛选条件导出会员动态。
 * attendStartTime / attendEndTime 是动态时间，与父类会员创建时间 startTime / endTime 区分。
 */
public class UserAttendExportSearchBo extends MemberSearchBo {
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date attendStartTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date attendEndTime;

    public UserAttendExportSearchBo() {
    }

    public Date getAttendStartTime() {
        return this.attendStartTime;
    }

    public Date getAttendEndTime() {
        return this.attendEndTime;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setAttendStartTime(final Date attendStartTime) {
        this.attendStartTime = attendStartTime;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setAttendEndTime(final Date attendEndTime) {
        this.attendEndTime = attendEndTime;
    }

    @Override
    public String toString() {
        return "UserAttendExportSearchBo(attendStartTime=" + this.getAttendStartTime() + ", attendEndTime=" + this.getAttendEndTime() + ")";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserAttendExportSearchBo)) return false;
        final UserAttendExportSearchBo other = (UserAttendExportSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$attendStartTime = this.getAttendStartTime();
        final Object other$attendStartTime = other.getAttendStartTime();
        if (this$attendStartTime == null ? other$attendStartTime != null : !this$attendStartTime.equals(other$attendStartTime)) return false;
        final Object this$attendEndTime = this.getAttendEndTime();
        final Object other$attendEndTime = other.getAttendEndTime();
        if (this$attendEndTime == null ? other$attendEndTime != null : !this$attendEndTime.equals(other$attendEndTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserAttendExportSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $attendStartTime = this.getAttendStartTime();
        result = result * PRIME + ($attendStartTime == null ? 43 : $attendStartTime.hashCode());
        final Object $attendEndTime = this.getAttendEndTime();
        result = result * PRIME + ($attendEndTime == null ? 43 : $attendEndTime.hashCode());
        return result;
    }
}
