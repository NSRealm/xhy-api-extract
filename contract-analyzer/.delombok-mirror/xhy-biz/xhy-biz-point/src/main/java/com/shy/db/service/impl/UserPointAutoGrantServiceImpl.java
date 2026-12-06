package com.shy.db.service.impl;

import com.shy.common.enums.UserPointEnum;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.db.bo.ScoreRuleBo;
import com.shy.db.dao.XhyPointMapper;
import com.shy.db.entity.XhyGlobalScoreConfig;
import com.shy.db.entity.XhyPoint;
import com.shy.db.entity.XhyPointRelation;
import com.shy.db.entity.XhyPointRule;
import com.shy.db.scoreRuleStrategy.PointTypeEnum;
import com.shy.db.service.UserPointAutoGrantService;
import com.shy.db.service.UserPointService;
import com.shy.db.spi.point.PointScoreMemberSpi;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class UserPointAutoGrantServiceImpl implements UserPointAutoGrantService {

    @Autowired
    private UserPointService userPointService;
    @Autowired
    private PointScoreMemberSpi pointScoreMemberSpi;
    @Autowired
    private XhyPointMapper pointMapper;

    @Override
    public Integer getPointRuleId(Integer shId, Long subjectId, UserPointEnum pointEnum) {
        if (!pointEnum.isDefault()) {
            XhyPointRelation relation = userPointService.findBySubjectId(subjectId, pointEnum.getAutoType());
            return relation == null ? null : relation.getPointRuleId();
        }
        XhyGlobalScoreConfig scoreConfig = userPointService.getScoreConfig(shId);
        if (scoreConfig == null) {
            return null;
        }
        switch (pointEnum) {
            case LOGIN:
                return scoreConfig.getLogin();
            case VIEW:
                return scoreConfig.getArticleView();
            case REPLY:
                return scoreConfig.getComment();
            case SEND_MESSAGE:
                return scoreConfig.getMemberCardConcat();
            case ARTICLE_LIKES:
                return scoreConfig.getArticleLikes();
            case SHEEP_FEE:
                return scoreConfig.getMemberPay();
            case DONATE:
                return scoreConfig.getDonate();
            case ARTICLE_COMMIT:
                return scoreConfig.getArticleCommit();
            case SUPPLY_DEMAND:
                return scoreConfig.getSupplyDemand();
            default:
                return null;
        }
    }

    @Override
    @Async
    public void addUserPoint(Integer shId, Long memberId, Long userId, Long subjectId, UserPointEnum pointEnum) {
        addUserPoint(shId, memberId, userId, subjectId, pointEnum, null);
    }

    @Override
    @Async
    @DataSource(DataSourceType.WRITE)
    public void addUserPoint(Integer shId, Long memberId, Long userId, Long subjectId, UserPointEnum pointEnum,
                             Long companyMemberId) {
        if (userId == null || userId == 0) {
            return;
        }
        if (memberId == null) {
            memberId = 0L;
        }
        Integer pointRuleId = getPointRuleId(shId, subjectId, pointEnum);
        if (pointRuleId == null) {
            return;
        }
        XhyPointRule pointRule = userPointService.getRuleDetail(pointRuleId);
        if (pointRule == null) {
            return;
        }
        Integer pointType = pointRule.getPointType();
        if (pointType == PointTypeEnum.MEMBER_POINT.getType()) {
            // 本场已记录无单位会籍时，不能回溯用户当前所属单位获得会员积分。
            if (companyMemberId != null) {
                memberId = companyMemberId;
            } else if (memberId == 0) {
                memberId = pointScoreMemberSpi.resolveMemberIdForAutoPoint(shId, userId, memberId);
            }
            // 会员积分必须落到真实会员，非会员不加分
            if (memberId == null || memberId == 0) {
                return;
            }
            if (companyMemberId != null) {
                // 更换本场单位不转移历史积分，也不能绕过原来按会员判重的规则向另一单位再次记分。
                ZPExample example = new ZPExample(XhyPoint.class);
                example.and().andEqualTo("shId", shId).andEqualTo("userId", userId)
                        .andEqualTo("uniqueKey", subjectId).andEqualTo("autoType", pointEnum.getAutoType())
                        .andEqualTo("pointType", pointType).andEqualTo("ruleId", pointRuleId)
                        .andEqualTo("deleted", false).andNotEqualTo("memberId", memberId);
                if (pointMapper.selectCountByExample(example) > 0) {
                    return;
                }
            }
        } else if (pointType == PointTypeEnum.EXPERT_POINT.getType()) {
            // 专家积分仅本会正常状态专家可获得
            if (!pointScoreMemberSpi.isValidExpert(shId, userId)) {
                return;
            }
        }
        XhyPoint point = new XhyPoint();
        point.setShId(shId);
        point.setPointType(pointType);
        point.setContent(pointRule.getTitle());
        point.setRuleId(pointRuleId);
        point.setPoint(pointRule.getScore());
        point.setMemberId(memberId);
        point.setUserId(userId);
        point.setUniqueKey(subjectId);
        point.setAutoType(pointEnum.getAutoType());
        point.setEventTime(new Date());
        userPointService.addPoint(point, true);
    }

    @Override
    @Async
    public void addMemberFeePoint(Integer shId, Long memberId, Long userId, Long paymentId, Date payStartTime, Date payTime) {
        XhyGlobalScoreConfig scoreConfig = userPointService.getScoreConfig(shId);
        if (scoreConfig == null || scoreConfig.getMemberPay() == null) {
            return;
        }
        XhyPointRule pointRule = userPointService.getRuleDetail(scoreConfig.getMemberPay());
        if (pointRule == null) {
            return;
        }
        XhyPoint point = new XhyPoint();
        point.setShId(shId);
        point.setPointType(pointRule.getPointType());
        point.setContent(pointRule.getTitle());
        point.setUniqueKey(paymentId);
        point.setRuleId(pointRule.getId());
        point.setMemberId(memberId);
        point.setUserId(userId);
        point.setAutoType(UserPointEnum.SHEEP_FEE.getAutoType());
        point.setEventTime(new Date());

        ScoreRuleBo scoreRuleBo = new ScoreRuleBo();
        scoreRuleBo.setPayStartTime(payStartTime);
        scoreRuleBo.setPayTime(payTime == null ? new Date() : payTime);
        point.setScoreRuleBo(scoreRuleBo);
        userPointService.addPoint(point, true);
    }
}
