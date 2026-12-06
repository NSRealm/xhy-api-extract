package com.shy.db.scoreRuleStrategy.impl;

import com.shy.common.util.AssertUtils;
import com.shy.db.bo.ScoreRuleBo;
import com.shy.db.entity.XhyPointRule;
import com.shy.db.scoreRuleStrategy.ScoreRuleHandler;
import com.shy.db.scoreRuleStrategy.ScoreRuleStrategy;
import com.shy.db.scoreRuleStrategy.ScoreRuleTypeEnum;
import com.shy.db.service.UserPointService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@ScoreRuleHandler(type = ScoreRuleTypeEnum.RANGE)
public class RangeRule implements ScoreRuleStrategy {

    @Resource
    private UserPointService userPointService;

    @Override
    public void checkRule(ScoreRuleBo scoreRuleBo) {
        AssertUtils.error(scoreRuleBo.getInputScore() == null, "必须输入所得积分");

        XhyPointRule pointRule = scoreRuleBo.getXhyPointRule();
        AssertUtils.error(pointRule.getMaxScore() != null && scoreRuleBo.getInputScore() > pointRule.getMaxScore(), "输入积分不能大于最大积分设置");
        AssertUtils.error(pointRule.getMinScore() != null && scoreRuleBo.getInputScore() < pointRule.getMinScore(), "输入积分不能小于最小积分设置");
    }

    @Override
    public Float calScore(ScoreRuleBo scoreRuleBo) {
        return calScore(scoreRuleBo, userPointService, scoreRuleBo.getInputScore());
    }
}
