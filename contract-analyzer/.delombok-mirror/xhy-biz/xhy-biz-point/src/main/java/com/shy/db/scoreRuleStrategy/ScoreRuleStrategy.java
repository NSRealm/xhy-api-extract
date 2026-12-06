package com.shy.db.scoreRuleStrategy;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.db.bo.ScoreRuleBo;
import com.shy.db.dto.MemberFeePointSpecialRule;
import com.shy.db.entity.XhyPoint;
import com.shy.db.entity.XhyPointRule;
import com.shy.db.service.UserPointService;

import java.util.List;

public interface ScoreRuleStrategy {

    /**
     * 计算已经加过的总分
     */
    default Float calTotalScore(ScoreRuleBo scoreRuleBo, UserPointService userPointService) {
        XhyPointRule pointRule = scoreRuleBo.getXhyPointRule();
        Float totalScore = 0f;

        Long uId = pointRule.getPointType() == PointTypeEnum.MEMBER_POINT.getType() ? scoreRuleBo.getMemberId() : scoreRuleBo.getUserId();

        //校验事项是否已经添加过
        XhyPoint point = null;
        if (scoreRuleBo.getSubjectId() != null) {
            point = userPointService.findPointByUniqueKey(scoreRuleBo.getShId(), uId, scoreRuleBo.getSubjectId(), pointRule.getPointType(), pointRule.getId());
        }
        AssertUtils.error(point != null, "积分已添加");

        //未设置积分上限
        if (pointRule.getScoreLimit() == null || pointRule.getDeleted()) {
            return null;
        }

        if (pointRule.getLimitType() == 1) {
            //每次
            if (scoreRuleBo.getSubjectId() != null) {
                totalScore = userPointService.sumPointByUniqueKey(scoreRuleBo.getShId(), uId, scoreRuleBo.getSubjectId(), pointRule.getPointType(), pointRule.getId());
            } else {
                totalScore = userPointService.sumPointByContent(scoreRuleBo.getShId(), uId, scoreRuleBo.getRuleDesc(), pointRule.getPointType(), pointRule.getId());
            }
        } else if (pointRule.getLimitType() == 2) {
            //每年
            totalScore = userPointService.sumPointByYear(scoreRuleBo.getShId(), uId, scoreRuleBo.getYear(), pointRule.getPointType(), pointRule.getId());
        }

        return totalScore;
    }

    void checkRule(ScoreRuleBo scoreRuleBo);

    Float calScore(ScoreRuleBo scoreRuleBo);

    /**
     * 计算应加分数
     */
    default Float calScore(ScoreRuleBo scoreRuleBo, UserPointService userPointService, Float inputScore) {

        //计算权重值
        Float weight = calWeight(scoreRuleBo);
        inputScore = inputScore * weight;

        //规则校验
        checkRule(scoreRuleBo);

        Float totalScore = calTotalScore(scoreRuleBo, userPointService);

        XhyPointRule pointRule = scoreRuleBo.getXhyPointRule();
        if (pointRule.getScoreLimit() != null) {
            if (totalScore >= pointRule.getScoreLimit()) {
                return 0f;
            } else if (totalScore + inputScore >= pointRule.getScoreLimit()) {
                return pointRule.getScoreLimit() - totalScore;
            }
        }
        return inputScore;
    }

    /**
     * 计算权重值
     */
    default Float calWeight(ScoreRuleBo scoreRuleBo) {
        if (scoreRuleBo.getXhyPointRule().getSpecialRule() != null && scoreRuleBo.getPayTime() != null && scoreRuleBo.getPayStartTime() != null) {
            List<MemberFeePointSpecialRule> memberFeePointSpecialRules = JsonUtils.jsonToList(scoreRuleBo.getXhyPointRule().getSpecialRule().toJSONString(), MemberFeePointSpecialRule.class);
            if (CollUtil.isNotEmpty(memberFeePointSpecialRules)) {
                int thisYear = DateUtil.thisYear();
                int startYear = DateUtil.year(scoreRuleBo.getPayStartTime());
                //补缴不加积分
                if (startYear < thisYear) {
                    return 0F;
                }
                //缴纳的当年的会费
                if (startYear == thisYear) {
                    //找到第一个大于等于支付时间的区间，拿到权重值
                    DateTime payDate = DateUtil.parse(DateUtil.format(scoreRuleBo.getPayTime(), "MM-dd"), "MM-dd");

                    MemberFeePointSpecialRule specialRule = memberFeePointSpecialRules.stream().filter(e -> e.getDeadline()
                            .after(payDate) || e.getDeadline().equals(payDate))
                            .findFirst().orElse(null);
                    if (specialRule == null) {
                        return 1F;
                    }
                    return specialRule.getWeight();
                } else {
                    //预交会费按第一个区间 权重处理
                    MemberFeePointSpecialRule specialRule = memberFeePointSpecialRules.get(0);
                    return specialRule.getWeight();
                }
            }
        }
        return 1F;
    }

}
