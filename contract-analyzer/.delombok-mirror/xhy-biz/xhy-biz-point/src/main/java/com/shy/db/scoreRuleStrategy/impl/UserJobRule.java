package com.shy.db.scoreRuleStrategy.impl;

import com.shy.db.bo.ScoreRuleBo;
import com.shy.db.entity.XhyPointRule;
import com.shy.db.scoreRuleStrategy.PointTypeEnum;
import com.shy.db.scoreRuleStrategy.ScoreRuleHandler;
import com.shy.db.scoreRuleStrategy.ScoreRuleStrategy;
import com.shy.db.scoreRuleStrategy.ScoreRuleTypeEnum;
import com.shy.db.service.UserPointService;
import com.shy.db.spi.point.PointScoreMemberSpi;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@ScoreRuleHandler(type = ScoreRuleTypeEnum.USER_JOB)
public class UserJobRule implements ScoreRuleStrategy {

    @Resource
    private UserPointService userPointService;
    @Resource
    private PointScoreMemberSpi pointScoreMemberSpi;

    @Override
    public void checkRule(ScoreRuleBo scoreRuleBo) {
    }

    @Override
    public Float calScore(ScoreRuleBo scoreRuleBo) {
        XhyPointRule pointRule = scoreRuleBo.getXhyPointRule();
        float inputScore = 0f;
        if (pointRule.getPointType() == PointTypeEnum.MEMBER_POINT.getType() && pointRule.getScoreRuleConfig() != null) {
            if (scoreRuleBo.getMemberId() > 0) {
                Integer jobId = pointScoreMemberSpi.getMemberJobId(scoreRuleBo.getMemberId());
                if (jobId != null) {
                    inputScore = Float.parseFloat(pointRule.getScoreRuleConfig().getOrDefault(jobId.toString(), "0"));
                }
            } else {
                Long memberId = pointScoreMemberSpi.resolveCompanyEmployeeMemberId(scoreRuleBo.getShId(), scoreRuleBo.getUserId());
                if (memberId != null) {
                    scoreRuleBo.setMemberId(memberId);
                    inputScore = Float.parseFloat(pointRule.getScoreRuleConfig().getOrDefault("employee", "0"));
                }
            }
        }
        return calScore(scoreRuleBo, userPointService, inputScore);
    }
}
