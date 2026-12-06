package com.declare.dao;

import com.declare.entity.common.XhyPage;
import com.declare.entity.po.XhyExpertReviewSubmission;
import com.declare.entity.bo.XhyExpertReviewSubmissionBo;
import com.declare.entity.common.XhyBaseDao;

import java.util.List;

/**
 * @author 
 * @since 2026-06-22
 */
public interface XhyExpertReviewSubmissionDao extends XhyBaseDao<XhyExpertReviewSubmission, XhyExpertReviewSubmissionBo> {

    List<XhyExpertReviewSubmissionBo> getActiveSubmissionsByRoundId(Long roundId);

    List<XhyExpertReviewSubmissionBo> getActiveSubmissionsByRoundIds(Integer shId, List<Long> roundIds);

    XhyPage<XhyExpertReviewSubmissionBo> getByRoundIdWithPage(Integer shId, Long roundId, Integer page, Integer size);
}
