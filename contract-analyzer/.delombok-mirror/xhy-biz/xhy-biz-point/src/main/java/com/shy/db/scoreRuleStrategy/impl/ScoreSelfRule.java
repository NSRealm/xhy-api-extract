package com.shy.db.scoreRuleStrategy.impl;

import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.db.bo.ScoreRuleBo;
import com.shy.db.entity.XhyPointRule;
import com.shy.db.scoreRuleStrategy.ScoreRuleHandler;
import com.shy.db.scoreRuleStrategy.ScoreRuleStrategy;
import com.shy.db.scoreRuleStrategy.ScoreRuleTypeEnum;
import com.shy.db.service.UserPointService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@ScoreRuleHandler(type = ScoreRuleTypeEnum.SELF)
public class ScoreSelfRule implements ScoreRuleStrategy {

    @Resource
    private UserPointService userPointService;

    @Override
    public void checkRule(ScoreRuleBo scoreRuleBo) {
        AssertUtils.error(CommonUtil.isBlank(scoreRuleBo.getRuleDesc()), "输入规则不能为空");
    }

    @Override
    public Float calScore(ScoreRuleBo scoreRuleBo) {
        XhyPointRule pointRule = scoreRuleBo.getXhyPointRule();
        Float inputScore = Float.valueOf(pointRule.getScoreRuleConfig().getOrDefault(scoreRuleBo.getRuleDesc().trim(), "0"));
        return calScore(scoreRuleBo, userPointService, inputScore);
    }
}
