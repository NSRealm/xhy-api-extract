package com.shy.open.thirdPlatform.dto;

import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @Description 报名信息实体类
 * @createTime 2023年01月10日 17:21:00
 */
public class RegisterInfo {
    private Date registerTime;
    private Date startTime;
    private Date endTime;
    private String match;
    /**
     * 团体名称
     */
    private String teamName;
    private Integer level;
    private List<FormInfo> formInfo;

    public RegisterInfo() {
    }

    public Date getRegisterTime() {
        return this.registerTime;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public String getMatch() {
        return this.match;
    }

    /**
     * 团体名称
     */
    public String getTeamName() {
        return this.teamName;
    }

    public Integer getLevel() {
        return this.level;
    }

    public List<FormInfo> getFormInfo() {
        return this.formInfo;
    }

    public void setRegisterTime(final Date registerTime) {
        this.registerTime = registerTime;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setMatch(final String match) {
        this.match = match;
    }

    /**
     * 团体名称
     */
    public void setTeamName(final String teamName) {
        this.teamName = teamName;
    }

    public void setLevel(final Integer level) {
        this.level = level;
    }

    public void setFormInfo(final List<FormInfo> formInfo) {
        this.formInfo = formInfo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof RegisterInfo)) return false;
        final RegisterInfo other = (RegisterInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$level = this.getLevel();
        final Object other$level = other.getLevel();
        if (this$level == null ? other$level != null : !this$level.equals(other$level)) return false;
        final Object this$registerTime = this.getRegisterTime();
        final Object other$registerTime = other.getRegisterTime();
        if (this$registerTime == null ? other$registerTime != null : !this$registerTime.equals(other$registerTime)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$match = this.getMatch();
        final Object other$match = other.getMatch();
        if (this$match == null ? other$match != null : !this$match.equals(other$match)) return false;
        final Object this$teamName = this.getTeamName();
        final Object other$teamName = other.getTeamName();
        if (this$teamName == null ? other$teamName != null : !this$teamName.equals(other$teamName)) return false;
        final Object this$formInfo = this.getFormInfo();
        final Object other$formInfo = other.getFormInfo();
        if (this$formInfo == null ? other$formInfo != null : !this$formInfo.equals(other$formInfo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof RegisterInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $level = this.getLevel();
        result = result * PRIME + ($level == null ? 43 : $level.hashCode());
        final Object $registerTime = this.getRegisterTime();
        result = result * PRIME + ($registerTime == null ? 43 : $registerTime.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $match = this.getMatch();
        result = result * PRIME + ($match == null ? 43 : $match.hashCode());
        final Object $teamName = this.getTeamName();
        result = result * PRIME + ($teamName == null ? 43 : $teamName.hashCode());
        final Object $formInfo = this.getFormInfo();
        result = result * PRIME + ($formInfo == null ? 43 : $formInfo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "RegisterInfo(registerTime=" + this.getRegisterTime() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", match=" + this.getMatch() + ", teamName=" + this.getTeamName() + ", level=" + this.getLevel() + ", formInfo=" + this.getFormInfo() + ")";
    }
}
