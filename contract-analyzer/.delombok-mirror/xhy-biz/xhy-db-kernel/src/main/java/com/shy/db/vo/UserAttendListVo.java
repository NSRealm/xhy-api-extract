package com.shy.db.vo;

import java.util.Date;

/**
 * 会员动态列表展示字段。
 */
public class UserAttendListVo {
    private Long id;
    private Long companyId;
    private String title;
    private String participantNames;
    private Date createTime;
    private String subjectTypeShow;

    public UserAttendListVo() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public String getTitle() {
        return this.title;
    }

    public String getParticipantNames() {
        return this.participantNames;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public String getSubjectTypeShow() {
        return this.subjectTypeShow;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setParticipantNames(final String participantNames) {
        this.participantNames = participantNames;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setSubjectTypeShow(final String subjectTypeShow) {
        this.subjectTypeShow = subjectTypeShow;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserAttendListVo)) return false;
        final UserAttendListVo other = (UserAttendListVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$participantNames = this.getParticipantNames();
        final Object other$participantNames = other.getParticipantNames();
        if (this$participantNames == null ? other$participantNames != null : !this$participantNames.equals(other$participantNames)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$subjectTypeShow = this.getSubjectTypeShow();
        final Object other$subjectTypeShow = other.getSubjectTypeShow();
        if (this$subjectTypeShow == null ? other$subjectTypeShow != null : !this$subjectTypeShow.equals(other$subjectTypeShow)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserAttendListVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $participantNames = this.getParticipantNames();
        result = result * PRIME + ($participantNames == null ? 43 : $participantNames.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $subjectTypeShow = this.getSubjectTypeShow();
        result = result * PRIME + ($subjectTypeShow == null ? 43 : $subjectTypeShow.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserAttendListVo(id=" + this.getId() + ", companyId=" + this.getCompanyId() + ", title=" + this.getTitle() + ", participantNames=" + this.getParticipantNames() + ", createTime=" + this.getCreateTime() + ", subjectTypeShow=" + this.getSubjectTypeShow() + ")";
    }
}
