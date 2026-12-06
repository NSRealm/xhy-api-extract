package com.declare.service;

import com.declare.entity.bo.XhyExpertReviewRoundBo;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.entity.bo.XhyProjectExpertScoreCategoryBo;
import com.declare.entity.common.XhyPage;
import com.declare.entity.po.XhyExpertReviewRound;
import com.shy.common.dto.*;

import com.declare.entity.dto.CategoryScoreFormulaDto;

import java.math.BigDecimal;
import java.util.List;

public interface ExpertReviewRoundService {

    ExpertReviewOpenRoundResult openRound(ExpertReviewOpenRoundRequest request);

    void closeRound(ExpertReviewCloseRoundRequest request);

    BigDecimal recalcSummaryScore(Integer shId, Long roundId);

    XhyExpertReviewRound getById(Integer shId, Long roundId);

    XhyExpertReviewRoundBo getByRecordIdAndNodeId(Integer shId, Long recordId, Long nodeId);

    List<XhyExpertReviewRoundBo> getByRecordId(Integer shId, Long recordId);

    /**
     * 获取申报记录的所有轮次（含专家提交详情、组员信息、节点名称）
     */
    List<XhyExpertReviewRoundBo> getByRecordIdWithDetail(Integer shId, Long recordId);

    List<XhyExpertReviewRoundBo> getByRecordIdsWithDetail(Integer shId, List<Long> recordIds);

    List<Long> getRecordIdsByGroupIds(Integer shId, List<Long> groupIds);

    List<XhyExpertReviewRoundBo> getRoundWithSubmissionByProcessIds(Integer shId, List<Long> processIds);

    List<XhyExpertReviewRoundBo> getRoundUserByProcessIds(Integer shId, List<Long> processIds);

    List<XhyExpertReviewRoundBo> getByDeclareIdAndGroupIds(Integer shId, Long declareId, List<Long> groupIds);

    Integer getExpertUserTodoNum(Integer shId, Long userId, Integer publishStatus);

    List<XhyExpertReviewRoundBo> getByRecordIds(Integer shId, List<Long> recordIds);

    XhyPage<XhyExpertReviewRoundBo> getExpertUserReviewRound(Integer shId, Long userId, Long declarationId, String auditResult, Integer reviewStatus, Integer pageNum, Integer pageSize, String title, Long workGroupId, String sortField, String sortOrder, Integer history, Integer publishStatus);

    XhyExpertReviewRoundBo getLastCommentRound(Integer shId, Long nodeId, Long recordId, Integer processTemplateId);

    XhyExpertReviewRound getExpertReviewRoundByProcessIdAndNodeId(Integer shId, Long processId, Long nodeId);

    void assignRoundGroup(AssignExpertDto dto, List<XhyProjectDeclareRecordBo> recordBoList);

    void deleteRound(List<XhyExpertReviewRoundBo> reviewRoundBos);

    List<Long> getUnCommitExpertUserIds(Integer shId, Long roundId);

    void closeAllRound(Long recordId);

    /**
     * 更新专家会审轮次的评审结果类型（不关闭轮次，仅修改 resultTypeId）
     */
    void updateRoundResultType(Integer shId, List<Long> roundIds, Long resultTypeId);

    /**
     * 批量调整专家会审修正分
     *
     * @param shId             商会id
     * @param roundIds         轮次id列表
     * @param adjustType       调整类型：total 按总分 / category 按模块分
     * @param formula          总分公式（adjustType=total 时使用）
     * @param categoryFormulas 模块调分公式列表（adjustType=category 时使用）
     */
    void batchAdjustScore(Integer shId, List<Long> roundIds, String adjustType,
                          String formula, List<CategoryScoreFormulaDto> categoryFormulas);

    List<XhyExpertReviewRoundBo> getByNodeIdAndRecordIds(Integer shId, List<Long> recordIds, Long nodeId);

    void deleteRoundByDeclareId(Integer shId, Long declarationId);

    List<XhyProjectExpertScoreCategoryBo> getScoreCategories(Integer shId, Long roundId);

    XhyExpertReviewRoundBo getLastCommentRound(Integer shId, Long recordId, Long roundId);

    void update(XhyExpertReviewRound reviewRound);
}
