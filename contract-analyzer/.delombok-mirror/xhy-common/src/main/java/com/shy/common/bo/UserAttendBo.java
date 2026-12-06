package com.shy.common.bo;

import com.alibaba.excel.annotation.ExcelProperty;
import java.io.Serializable;
import java.util.Date;

public class UserAttendBo implements Serializable {
    @ExcelProperty("会员主体")
    private String memberName;
    @ExcelProperty("事项名称")
    private String title;
    @ExcelProperty("参与者")
    private String participantNames;
    @ExcelProperty("事项类型")
    private String type;
    @ExcelProperty("参与时间")
    private Date attendTime;

    public UserAttendBo() {
    }

    public String getMemberName() {
        return this.memberName;
    }

    public String getTitle() {
        return this.title;
    }

    public String getParticipantNames() {
        return this.participantNames;
    }

    public String getType() {
        return this.type;
    }

    public Date getAttendTime() {
        return this.attendTime;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setParticipantNames(final String participantNames) {
        this.participantNames = participantNames;
    }

    public void setType(final String type) {
        this.type = type;
    }

    public void setAttendTime(final Date attendTime) {
        this.attendTime = attendTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserAttendBo)) return false;
        final UserAttendBo other = (UserAttendBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$participantNames = this.getParticipantNames();
        final Object other$participantNames = other.getParticipantNames();
        if (this$participantNames == null ? other$participantNames != null : !this$participantNames.equals(other$participantNames)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$attendTime = this.getAttendTime();
        final Object other$attendTime = other.getAttendTime();
        if (this$attendTime == null ? other$attendTime != null : !this$attendTime.equals(other$attendTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserAttendBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $participantNames = this.getParticipantNames();
        result = result * PRIME + ($participantNames == null ? 43 : $participantNames.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $attendTime = this.getAttendTime();
        result = result * PRIME + ($attendTime == null ? 43 : $attendTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserAttendBo(memberName=" + this.getMemberName() + ", title=" + this.getTitle() + ", participantNames=" + this.getParticipantNames() + ", type=" + this.getType() + ", attendTime=" + this.getAttendTime() + ")";
    }
}
