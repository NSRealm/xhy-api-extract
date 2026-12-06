package com.declare.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.entity.common.XhyPage;
import com.declare.entity.po.XhyExpertReviewSubmission;
import com.declare.entity.bo.XhyExpertReviewSubmissionBo;
import com.declare.mapper.XhyExpertReviewSubmissionMapper;
import com.declare.dao.XhyExpertReviewSubmissionDao;
import com.shy.common.enums.ExpertReviewSubmitStatus;
import org.springframework.stereotype.Service;
import com.declare.entity.common.XhyBaseDaoImpl;

import java.util.Collections;
import java.util.List;


/**
 * @author 
 * @since 2026-06-22
 */
@Service
public class XhyExpertReviewSubmissionDaoImpl extends XhyBaseDaoImpl<XhyExpertReviewSubmissionMapper, XhyExpertReviewSubmission, XhyExpertReviewSubmissionBo> implements XhyExpertReviewSubmissionDao {

    @Override
    public List<XhyExpertReviewSubmissionBo> getActiveSubmissionsByRoundId(Long roundId) {
        LambdaQueryWrapper<XhyExpertReviewSubmission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyExpertReviewSubmission::getRoundId, roundId)
                .eq(XhyExpertReviewSubmission::getSubmitStatus, ExpertReviewSubmitStatus.SUBMITTED)
                .eq(XhyExpertReviewSubmission::getDeleted, false);
        return selectList(wrapper);
    }

    @Override
    public List<XhyExpertReviewSubmissionBo> getActiveSubmissionsByRoundIds(Integer shId, List<Long> roundIds) {
        LambdaQueryWrapper<XhyExpertReviewSubmission> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyExpertReviewSubmission::getRoundId, roundIds)
                .eq(XhyExpertReviewSubmission::getSubmitStatus, ExpertReviewSubmitStatus.SUBMITTED)
                .eq(XhyExpertReviewSubmission::getShId, shId);
        return selectList(wrapper);
    }

    @Override
    public XhyPage<XhyExpertReviewSubmissionBo> getByRoundIdWithPage(Integer shId, Long roundId, Integer page, Integer size) {
        LambdaQueryWrapper<XhyExpertReviewSubmission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyExpertReviewSubmission::getRoundId, roundId)
                .eq(XhyExpertReviewSubmission::getSubmitStatus, ExpertReviewSubmitStatus.SUBMITTED)
                .eq(XhyExpertReviewSubmission::getShId, shId);
        return selectPage(page, size, wrapper);
    }
}
