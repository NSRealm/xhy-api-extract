package com.shy.db.vo;

import java.util.Date;

/**
 * @author lxl
 * @Description
 * @createTime 2023年12月14日 17:15:00
 */
public class MemberModifyLogVo {
    private Long logId;
    private Long memberId;
    private String memberName;
    private String username;
    private Date modifyTime;
    private Integer hasDetail;
    private String modifyUser;
    private String jobName;
    private String content;

    public MemberModifyLogVo() {
    }

    public Long getLogId() {
        return this.logId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public String getUsername() {
        return this.username;
    }

    public Date getModifyTime() {
        return this.modifyTime;
    }

    public Integer getHasDetail() {
        return this.hasDetail;
    }

    public String getModifyUser() {
        return this.modifyUser;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getContent() {
        return this.content;
    }

    public void setLogId(final Long logId) {
        this.logId = logId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setModifyTime(final Date modifyTime) {
        this.modifyTime = modifyTime;
    }

    public void setHasDetail(final Integer hasDetail) {
        this.hasDetail = hasDetail;
    }

    public void setModifyUser(final String modifyUser) {
        this.modifyUser = modifyUser;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberModifyLogVo)) return false;
        final MemberModifyLogVo other = (MemberModifyLogVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$logId = this.getLogId();
        final Object other$logId = other.getLogId();
        if (this$logId == null ? other$logId != null : !this$logId.equals(other$logId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$hasDetail = this.getHasDetail();
        final Object other$hasDetail = other.getHasDetail();
        if (this$hasDetail == null ? other$hasDetail != null : !this$hasDetail.equals(other$hasDetail)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$modifyTime = this.getModifyTime();
        final Object other$modifyTime = other.getModifyTime();
        if (this$modifyTime == null ? other$modifyTime != null : !this$modifyTime.equals(other$modifyTime)) return false;
        final Object this$modifyUser = this.getModifyUser();
        final Object other$modifyUser = other.getModifyUser();
        if (this$modifyUser == null ? other$modifyUser != null : !this$modifyUser.equals(other$modifyUser)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberModifyLogVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $logId = this.getLogId();
        result = result * PRIME + ($logId == null ? 43 : $logId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $hasDetail = this.getHasDetail();
        result = result * PRIME + ($hasDetail == null ? 43 : $hasDetail.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $modifyTime = this.getModifyTime();
        result = result * PRIME + ($modifyTime == null ? 43 : $modifyTime.hashCode());
        final Object $modifyUser = this.getModifyUser();
        result = result * PRIME + ($modifyUser == null ? 43 : $modifyUser.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberModifyLogVo(logId=" + this.getLogId() + ", memberId=" + this.getMemberId() + ", memberName=" + this.getMemberName() + ", username=" + this.getUsername() + ", modifyTime=" + this.getModifyTime() + ", hasDetail=" + this.getHasDetail() + ", modifyUser=" + this.getModifyUser() + ", jobName=" + this.getJobName() + ", content=" + this.getContent() + ")";
    }
}
