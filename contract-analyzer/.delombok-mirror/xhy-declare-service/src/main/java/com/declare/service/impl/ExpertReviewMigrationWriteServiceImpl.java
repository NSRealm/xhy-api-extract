package com.declare.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.declare.dao.XhyExpertReviewRoundDao;
import com.declare.dao.XhyExpertReviewSubmissionDao;
import com.declare.entity.bo.XhyExpertReviewRoundBo;
import com.declare.entity.bo.XhyExpertReviewSubmissionBo;
import com.declare.entity.po.XhyExpertReviewMigrationCheckpoint;
import com.declare.entity.po.XhyExpertReviewRound;
import com.declare.entity.po.XhyExpertReviewSubmission;
import com.declare.mapper.XhyExpertReviewMigrationCheckpointMapper;
import com.declare.service.ExpertReviewMigrationWriteService;
import com.shy.common.dto.ExpertReviewMigrationApplyRoundRequest;
import com.shy.common.dto.ExpertReviewMigrationRoundDto;
import com.shy.common.dto.ExpertReviewMigrationSubmissionDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExpertReviewMigrationWriteServiceImpl implements ExpertReviewMigrationWriteService {

    @Resource
    private XhyExpertReviewRoundDao reviewRoundDao;
    @Resource
    private XhyExpertReviewSubmissionDao submissionDao;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyRound(List<ExpertReviewMigrationApplyRoundRequest> requests) {
        if (CollUtil.isEmpty(requests)) {
            return;
        }
        List<Long> roundIds = requests.stream().map(e -> e.getRound().getId()).collect(Collectors.toList());
        List<Long> submissionIds = requests.stream().flatMap(e -> e.getSubmissions().stream())
                .map(ExpertReviewMigrationSubmissionDto::getId)
                .collect(Collectors.toList());
        List<XhyExpertReviewRoundBo> existRounds = reviewRoundDao.findByIds(roundIds);
        List<Long> existRoundIds = existRounds.stream().map(XhyExpertReviewRound::getId).collect(Collectors.toList());
        List<XhyExpertReviewSubmissionBo> existSubmissions = submissionDao.findByIds(submissionIds);
        List<Long> existSubmissionIds = existSubmissions.stream().map(XhyExpertReviewSubmissionBo::getId).collect(Collectors.toList());

        List<XhyExpertReviewRoundBo> addRounds = new ArrayList<>();
        List<XhyExpertReviewSubmissionBo> addSubmissions = new ArrayList<>();
        Date now = new Date();
        for (ExpertReviewMigrationApplyRoundRequest request : requests) {
            ExpertReviewMigrationRoundDto round = request.getRound();
            List<ExpertReviewMigrationSubmissionDto> submissions = request.getSubmissions();
            if (!existRoundIds.contains(round.getId())) {
                addRounds.add(insertRound(round, request.getSummaryScore()));
            }
            for (ExpertReviewMigrationSubmissionDto submission : submissions) {
                if (!existSubmissionIds.contains(submission.getId())) {
                    addSubmissions.add(insertSubmission(submission, now));
                }
            }
        }

        if (!addRounds.isEmpty()) {
            reviewRoundDao.batchInsert(addRounds);
        }
        if (!addSubmissions.isEmpty()) {
            submissionDao.batchInsert(addSubmissions);
        }
    }

    private XhyExpertReviewRoundBo insertRound(ExpertReviewMigrationRoundDto dto, BigDecimal summaryScore) {
        Date now = new Date();
        XhyExpertReviewRoundBo round = new XhyExpertReviewRoundBo();
        round.setId(dto.getId());
        round.setShId(dto.getShId());
        round.setDeclareId(dto.getDeclareId());
        round.setRecordId(dto.getRecordId());
        round.setProcessId(dto.getProcessId());
        round.setNodeId(dto.getNodeId());
        round.setNodeType(dto.getNodeType());
        round.setSummaryScore(summaryScore);
        round.setGroupId(dto.getGroupId());
        round.setFormId(dto.getFormId());
        round.setStatus(dto.getStatus());
        round.setResultLabel(dto.getResultLabel());
        round.setAssignedAt(dto.getAssignedAt());
        round.setOpenedAt(dto.getOpenedAt());
        round.setClosedAt(dto.getClosedAt());
        round.setClosedBy(dto.getClosedBy());
        round.setCloseRemark(dto.getCloseRemark());
        round.setCreateTime(now);
        round.setUpdateTime(now);
        round.setDeleted(false);
        return round;
    }

    private XhyExpertReviewSubmissionBo insertSubmission(ExpertReviewMigrationSubmissionDto dto, Date now) {
        XhyExpertReviewSubmissionBo submission = new XhyExpertReviewSubmissionBo();
        submission.setId(dto.getId());
        submission.setShId(dto.getShId());
        submission.setRoundId(dto.getRoundId());
        submission.setExpertUserId(dto.getExpertUserId());
        submission.setRawScore(dto.getRawScore());
        submission.setCorrectedScore(dto.getCorrectedScore());
        submission.setFinalScore(dto.getFinalScore());
        submission.setAuditResultType(dto.getAuditResultType());
        submission.setRemark(dto.getRemark());
        submission.setSignUrl(dto.getSignUrl());
        submission.setIsChecker(Boolean.TRUE.equals(dto.getIsChecker()));
        submission.setSubmitStatus(dto.getSubmitStatus());
        submission.setSubmittedAt(dto.getSubmittedAt() != null ? dto.getSubmittedAt() : now);
        submission.setCreateTime(now);
        submission.setUpdateTime(now);
        submission.setDeleted(false);
        return submission;
    }
}
