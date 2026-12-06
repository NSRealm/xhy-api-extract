package com.shy.db.dto;

import cn.hutool.core.date.DateUtil;
import javax.validation.constraints.NotNull;
import java.util.Date;

public class ScoreRuleDto {
    @NotNull(message = "ruleId不能为空!")
    private Integer ruleId;
    private Float inputScore;
    private Long memberId;
    private Long userId;
    private Integer year;
    private String ruleDesc;
    private Date eventTime;

    public Integer getYear() {
        if (year == null && eventTime != null) {
            year = DateUtil.year(eventTime);
        }
        return year;
    }

    public ScoreRuleDto() {
    }

    public Integer getRuleId() {
        return this.ruleId;
    }

    public Float getInputScore() {
        return this.inputScore;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getRuleDesc() {
        return this.ruleDesc;
    }

    public Date getEventTime() {
        return this.eventTime;
    }

    public void setRuleId(final Integer ruleId) {
        this.ruleId = ruleId;
    }

    public void setInputScore(final Float inputScore) {
        this.inputScore = inputScore;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setYear(final Integer year) {
        this.year = year;
    }

    public void setRuleDesc(final String ruleDesc) {
        this.ruleDesc = ruleDesc;
    }

    public void setEventTime(final Date eventTime) {
        this.eventTime = eventTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ScoreRuleDto)) return false;
        final ScoreRuleDto other = (ScoreRuleDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$ruleId = this.getRuleId();
        final Object other$ruleId = other.getRuleId();
        if (this$ruleId == null ? other$ruleId != null : !this$ruleId.equals(other$ruleId)) return false;
        final Object this$inputScore = this.getInputScore();
        final Object other$inputScore = other.getInputScore();
        if (this$inputScore == null ? other$inputScore != null : !this$inputScore.equals(other$inputScore)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$year = this.getYear();
        final Object other$year = other.getYear();
        if (this$year == null ? other$year != null : !this$year.equals(other$year)) return false;
        final Object this$ruleDesc = this.getRuleDesc();
        final Object other$ruleDesc = other.getRuleDesc();
        if (this$ruleDesc == null ? other$ruleDesc != null : !this$ruleDesc.equals(other$ruleDesc)) return false;
        final Object this$eventTime = this.getEventTime();
        final Object other$eventTime = other.getEventTime();
        if (this$eventTime == null ? other$eventTime != null : !this$eventTime.equals(other$eventTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ScoreRuleDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $ruleId = this.getRuleId();
        result = result * PRIME + ($ruleId == null ? 43 : $ruleId.hashCode());
        final Object $inputScore = this.getInputScore();
        result = result * PRIME + ($inputScore == null ? 43 : $inputScore.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $year = this.getYear();
        result = result * PRIME + ($year == null ? 43 : $year.hashCode());
        final Object $ruleDesc = this.getRuleDesc();
        result = result * PRIME + ($ruleDesc == null ? 43 : $ruleDesc.hashCode());
        final Object $eventTime = this.getEventTime();
        result = result * PRIME + ($eventTime == null ? 43 : $eventTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ScoreRuleDto(ruleId=" + this.getRuleId() + ", inputScore=" + this.getInputScore() + ", memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", year=" + this.getYear() + ", ruleDesc=" + this.getRuleDesc() + ", eventTime=" + this.getEventTime() + ")";
    }
}
