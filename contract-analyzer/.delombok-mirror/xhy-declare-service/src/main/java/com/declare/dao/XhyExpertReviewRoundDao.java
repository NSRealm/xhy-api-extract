package com.declare.dao;

import com.declare.entity.common.XhyPage;
import com.declare.entity.po.XhyExpertReviewRound;
import com.declare.entity.bo.XhyExpertReviewRoundBo;
import com.declare.entity.common.XhyBaseDao;

import java.util.List;

/**
 * @author 
 * @since 2026-06-22
 */
public interface XhyExpertReviewRoundDao extends XhyBaseDao<XhyExpertReviewRound, XhyExpertReviewRoundBo> {

    Integer getExpertUserTodoNum(Integer shId, List<Long> groupIds, Long userId, Integer publishStatus);

    XhyPage<XhyExpertReviewRoundBo> getExpertUserReviewRound(XhyPage<XhyExpertReviewRoundBo> page, Integer shId,
                                                             List<Long> groupIds, Long declarationId,
                                                             String auditResult, Integer reviewStatus, Long userId, String title,
                                                             String sortField, String sortOrder, Integer history, Integer publishStatus);

    Integer getExpertUserReviewRoundCount(Integer shId, List<Long> groupIds, Long declarationId, String auditResult, int reviewStatus, Long userId, String title, Integer history, Integer publishStatus);

    int recalcSummaryScore(Integer shId, Long roundId, Integer trimMean);
}
