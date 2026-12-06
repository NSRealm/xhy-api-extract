package com.shy.db.scoreRuleStrategy.impl;

import com.shy.db.bo.ScoreRuleBo;
import com.shy.db.scoreRuleStrategy.ScoreRuleHandler;
import com.shy.db.scoreRuleStrategy.ScoreRuleStrategy;
import com.shy.db.scoreRuleStrategy.ScoreRuleTypeEnum;
import com.shy.db.service.UserPointService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@ScoreRuleHandler(type = ScoreRuleTypeEnum.FIX)
public class FixRule implements ScoreRuleStrategy {

    @Resource
    private UserPointService userPointService;

    @Override
    public void checkRule(ScoreRuleBo scoreRuleBo) {

    }

    @Override
    public Float calScore(ScoreRuleBo scoreRuleBo) {
        return calScore(scoreRuleBo, userPointService, scoreRuleBo.getXhyPointRule().getScore());
    }
}
