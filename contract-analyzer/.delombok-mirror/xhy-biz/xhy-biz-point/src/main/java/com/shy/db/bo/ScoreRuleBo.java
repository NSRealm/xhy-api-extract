package com.shy.db.bo;

import com.shy.db.entity.XhyPointRule;
import java.util.Date;

public class ScoreRuleBo {
    private Integer shId;
    //用于积分规则为积分范围时，用户输入的积分
    private Float inputScore;
    private XhyPointRule xhyPointRule;
    //事项ID：譬如活动ID等
    private Long subjectId;
    private Long memberId;
    private Long userId;
    private Integer year;
    private String ruleDesc;
    //会费缴纳开始时间
    private Date payStartTime;
    //支付时间
    private Date payTime;

    public ScoreRuleBo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Float getInputScore() {
        return this.inputScore;
    }

    public XhyPointRule getXhyPointRule() {
        return this.xhyPointRule;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getYear() {
        return this.year;
    }

    public String getRuleDesc() {
        return this.ruleDesc;
    }

    public Date getPayStartTime() {
        return this.payStartTime;
    }

    public Date getPayTime() {
        return this.payTime;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setInputScore(final Float inputScore) {
        this.inputScore = inputScore;
    }

    public void setXhyPointRule(final XhyPointRule xhyPointRule) {
        this.xhyPointRule = xhyPointRule;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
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

    public void setPayStartTime(final Date payStartTime) {
        this.payStartTime = payStartTime;
    }

    public void setPayTime(final Date payTime) {
        this.payTime = payTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ScoreRuleBo)) return false;
        final ScoreRuleBo other = (ScoreRuleBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$inputScore = this.getInputScore();
        final Object other$inputScore = other.getInputScore();
        if (this$inputScore == null ? other$inputScore != null : !this$inputScore.equals(other$inputScore)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$year = this.getYear();
        final Object other$year = other.getYear();
        if (this$year == null ? other$year != null : !this$year.equals(other$year)) return false;
        final Object this$xhyPointRule = this.getXhyPointRule();
        final Object other$xhyPointRule = other.getXhyPointRule();
        if (this$xhyPointRule == null ? other$xhyPointRule != null : !this$xhyPointRule.equals(other$xhyPointRule)) return false;
        final Object this$ruleDesc = this.getRuleDesc();
        final Object other$ruleDesc = other.getRuleDesc();
        if (this$ruleDesc == null ? other$ruleDesc != null : !this$ruleDesc.equals(other$ruleDesc)) return false;
        final Object this$payStartTime = this.getPayStartTime();
        final Object other$payStartTime = other.getPayStartTime();
        if (this$payStartTime == null ? other$payStartTime != null : !this$payStartTime.equals(other$payStartTime)) return false;
        final Object this$payTime = this.getPayTime();
        final Object other$payTime = other.getPayTime();
        if (this$payTime == null ? other$payTime != null : !this$payTime.equals(other$payTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ScoreRuleBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $inputScore = this.getInputScore();
        result = result * PRIME + ($inputScore == null ? 43 : $inputScore.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $year = this.getYear();
        result = result * PRIME + ($year == null ? 43 : $year.hashCode());
        final Object $xhyPointRule = this.getXhyPointRule();
        result = result * PRIME + ($xhyPointRule == null ? 43 : $xhyPointRule.hashCode());
        final Object $ruleDesc = this.getRuleDesc();
        result = result * PRIME + ($ruleDesc == null ? 43 : $ruleDesc.hashCode());
        final Object $payStartTime = this.getPayStartTime();
        result = result * PRIME + ($payStartTime == null ? 43 : $payStartTime.hashCode());
        final Object $payTime = this.getPayTime();
        result = result * PRIME + ($payTime == null ? 43 : $payTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ScoreRuleBo(shId=" + this.getShId() + ", inputScore=" + this.getInputScore() + ", xhyPointRule=" + this.getXhyPointRule() + ", subjectId=" + this.getSubjectId() + ", memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", year=" + this.getYear() + ", ruleDesc=" + this.getRuleDesc() + ", payStartTime=" + this.getPayStartTime() + ", payTime=" + this.getPayTime() + ")";
    }
}
