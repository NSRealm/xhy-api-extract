package com.shy.db.vo;

import java.util.List;

public class UserAttendYearReportVo {
    private Long memberId;
    private String memberName;
    private String jobName;
    private Integer memberType;
    private String avatar;
    private Integer year;
    private List<UserAttendTypeCountVo> items;

    public UserAttendYearReportVo() {
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public String getJobName() {
        return this.jobName;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public String getAvatar() {
        return this.avatar;
    }

    public Integer getYear() {
        return this.year;
    }

    public List<UserAttendTypeCountVo> getItems() {
        return this.items;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setAvatar(final String avatar) {
        this.avatar = avatar;
    }

    public void setYear(final Integer year) {
        this.year = year;
    }

    public void setItems(final List<UserAttendTypeCountVo> items) {
        this.items = items;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserAttendYearReportVo)) return false;
        final UserAttendYearReportVo other = (UserAttendYearReportVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$year = this.getYear();
        final Object other$year = other.getYear();
        if (this$year == null ? other$year != null : !this$year.equals(other$year)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$avatar = this.getAvatar();
        final Object other$avatar = other.getAvatar();
        if (this$avatar == null ? other$avatar != null : !this$avatar.equals(other$avatar)) return false;
        final Object this$items = this.getItems();
        final Object other$items = other.getItems();
        if (this$items == null ? other$items != null : !this$items.equals(other$items)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserAttendYearReportVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $year = this.getYear();
        result = result * PRIME + ($year == null ? 43 : $year.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $avatar = this.getAvatar();
        result = result * PRIME + ($avatar == null ? 43 : $avatar.hashCode());
        final Object $items = this.getItems();
        result = result * PRIME + ($items == null ? 43 : $items.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserAttendYearReportVo(memberId=" + this.getMemberId() + ", memberName=" + this.getMemberName() + ", jobName=" + this.getJobName() + ", memberType=" + this.getMemberType() + ", avatar=" + this.getAvatar() + ", year=" + this.getYear() + ", items=" + this.getItems() + ")";
    }
}
