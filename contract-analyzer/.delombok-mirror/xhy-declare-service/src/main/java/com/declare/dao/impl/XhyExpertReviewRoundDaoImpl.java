package com.declare.dao.impl;

import com.declare.entity.common.XhyPage;
import com.declare.entity.po.XhyExpertReviewRound;
import com.declare.entity.bo.XhyExpertReviewRoundBo;
import com.declare.mapper.XhyExpertReviewRoundMapper;
import com.declare.dao.XhyExpertReviewRoundDao;
import org.springframework.stereotype.Service;
import com.declare.entity.common.XhyBaseDaoImpl;

import java.util.List;


/**
 * @author 
 * @since 2026-06-22
 */
@Service
public class XhyExpertReviewRoundDaoImpl extends XhyBaseDaoImpl<XhyExpertReviewRoundMapper, XhyExpertReviewRound, XhyExpertReviewRoundBo> implements XhyExpertReviewRoundDao {

    @Override
    public Integer getExpertUserTodoNum(Integer shId, List<Long> groupIds, Long userId, Integer publishStatus) {
        return getBaseMapper().getExpertUserTodoNum(shId, groupIds, userId, publishStatus);
    }

    @Override
    public XhyPage<XhyExpertReviewRoundBo> getExpertUserReviewRound(XhyPage<XhyExpertReviewRoundBo> page, Integer shId, List<Long> groupIds,
                                                                    Long declarationId, String auditResult, Integer reviewStatus, Long userId, String title,
                                                                    String sortField, String sortOrder, Integer history, Integer publishStatus) {
        return getBaseMapper().getExpertUserReviewRound(page, shId, groupIds, declarationId, auditResult, reviewStatus, userId, title, sortField, sortOrder, history, publishStatus);
    }

    @Override
    public Integer getExpertUserReviewRoundCount(Integer shId, List<Long> groupIds, Long declarationId, String auditResult, int reviewStatus, Long userId, String title, Integer history, Integer publishStatus) {
        return getBaseMapper().getExpertUserReviewRoundCount(shId, groupIds, declarationId, auditResult, reviewStatus, userId, title, history, publishStatus);
    }

    @Override
    public int recalcSummaryScore(Integer shId, Long roundId, Integer trimMean) {
        return getBaseMapper().recalcSummaryScore(shId, roundId, trimMean);
    }
}
