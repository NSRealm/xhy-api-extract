package com.shy.common.dto;

/**
 * @author lxl
 * @Description 微信模板消息
 * @createTime 2023年03月30日 10:35:00
 */
public class TmpMsgUserInfo {
    private String username;
    private String jobName;
    private String openId;

    public TmpMsgUserInfo() {
    }

    public String getUsername() {
        return this.username;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getOpenId() {
        return this.openId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setOpenId(final String openId) {
        this.openId = openId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TmpMsgUserInfo)) return false;
        final TmpMsgUserInfo other = (TmpMsgUserInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$openId = this.getOpenId();
        final Object other$openId = other.getOpenId();
        if (this$openId == null ? other$openId != null : !this$openId.equals(other$openId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TmpMsgUserInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $openId = this.getOpenId();
        result = result * PRIME + ($openId == null ? 43 : $openId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TmpMsgUserInfo(username=" + this.getUsername() + ", jobName=" + this.getJobName() + ", openId=" + this.getOpenId() + ")";
    }
}
