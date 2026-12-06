package com.declare.service;

import com.declare.entity.bo.XhyExpertReviewSubmissionBo;
import com.declare.entity.dto.BatchExpertSubmitResult;
import com.declare.entity.dto.ExpertSubmitDto;
import com.declare.entity.po.XhyExpertReviewSubmission;
import com.shy.common.dto.ExpertReviewSubmitRequest;
import com.shy.common.dto.ExpertReviewSubmitResult;
import com.shy.common.vo.ExpertReviewSubmissionVo;

import java.util.List;
import java.util.Map;

public interface ExpertReviewSubmissionService {

    ExpertReviewSubmissionVo getById(Integer shId, Long submissionId);

    boolean hasSubmitted(Integer shId, Long processId, Long nodeId, Long expertUserId);

    void rollback(Integer shId, Long submissionId);

    List<XhyExpertReviewSubmissionBo> getByRoundIds(Integer shId, List<Long> roundIds);

    List<XhyExpertReviewSubmissionBo> getUserSubmissionByRoundIds(Integer shId, List<Long> roundIds, Long userId);

    XhyExpertReviewSubmissionBo getUserSubmissionByRoundId(Integer shId, Long roundId, Long userId);

    Map<String, Object> getScoreAnswerList(Integer shId, Long roundId, Integer page, Integer size);

    ExpertReviewSubmitResult submitExpertReview(ExpertSubmitDto dto);

    /**
     * 逐条提交。某一条失败则停掉后续，已成功的不撤回。
     */
    BatchExpertSubmitResult batchSubmitExpertReview(List<ExpertSubmitDto> items);
}
