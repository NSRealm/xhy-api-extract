package com.declare.controller;

import com.declare.entity.bo.XhyExpertReviewRoundBo;
import com.declare.entity.bo.XhyProjectExpertScoreCategoryBo;
import com.declare.entity.dto.BatchAdjustScoreRequest;
import com.declare.entity.dto.BatchExpertSubmitRequest;
import com.declare.entity.dto.ExpertSubmitDto;
import com.declare.service.ExpertReviewRoundService;
import com.declare.service.ExpertReviewSubmissionService;
import com.declare.service.ProjectDeclarationService;
import com.declare.service.ProjectExpertScoreCategoryService;
import com.shy.common.annotation.Idempotent;
import com.shy.common.entity.ApiResult;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * MMS 专家评审接口（列表、详情、评审记录、提交、导出、评分模块）。
 *
 * @author
 * @since 2026-06-25
 */
@RestController
@RequestMapping("/mms/declaration/expert")
public class MmsExpertReviewController {

    @Resource
    private ProjectDeclarationService projectDeclarationService;
    @Resource
    private ExpertReviewRoundService reviewRoundService;
    @Resource
    private ExpertReviewSubmissionService expertReviewSubmissionService;

    // ==================== 列表 ====================

    @GetMapping("/records")
    @Operation(summary = "专家评审列表", parameters = {
            @Parameter(name = "auditResult", description = "根据评审结果筛选"),
            @Parameter(name = "history", description = "1=历史记录（已离开当前节点的已评审），不传=当前节点")
    })
    public Object getExpertRecords(@RequestParam Integer shId, @RequestParam Long userId,
                                   Long declarationId, String keyword,
                                   Integer reviewStatus,
                                   @RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   String auditResult, Long groupId, String sortField, String sortOrder,
                                   Integer history) {
        // MMS 一律显式给口径：0=只看当前节点，1=历史记录；老前端不传 history 时按当前节点
        // publishStatus=1：只显示上线主题的评审记录（已下线主题连历史记录一起不显示）
        Integer historyMode = (history != null && history == 1) ? 1 : 0;
        return ResponseUtil.ok(projectDeclarationService.getExpertRecords(
                shId, userId, pageNum, pageSize, keyword, declarationId, reviewStatus, auditResult, groupId, sortField, sortOrder,
                historyMode, 1));
    }

    @GetMapping("/exportRecords")
    @Operation(summary = "导出专家评审列表", parameters = {
            @Parameter(name = "keyword", description = "申报名称关键词，与列表搜索一致"),
            @Parameter(name = "auditResult", description = "评审结果关键词，与列表搜索一致"),
            @Parameter(name = "groupId", description = "专家工作组，与列表标签筛选一致"),
            @Parameter(name = "history", description = "1=导出历史记录，不传=导出当前节点的已评审")
    })
    public Object exportExpertRecords(@RequestParam Integer shId, @RequestParam Long userId,
                                      Long declarationId, Integer reviewStatus,
                                      String keyword, String auditResult, Long groupId,
                                      Integer history) {
        // 导出跟随列表口径：0=当前节点的已评审，1=历史记录；publishStatus=1 只导上线主题
        Integer historyMode = (history != null && history == 1) ? 1 : 0;
        return ResponseUtil.ok(projectDeclarationService.exportExpertRecords(
                shId, userId, declarationId, reviewStatus, keyword, auditResult, groupId, historyMode, 1));
    }

    // ==================== 详情 ====================

    @GetMapping("/detail")
    @Operation(summary = "专家评审详情（含申报记录、轮次状态、评审表单）")
    public Object expertCommentDetail(@RequestParam Long recordId, @RequestParam Long userId,
                                      @RequestParam Long roundId) {
        return ResponseUtil.ok(projectDeclarationService.expertCommentDetailWithRound(
                recordId, roundId, userId));
    }

    // ==================== 提交 ====================

    @PostMapping("/submit")
    @Operation(summary = "提交专家评审")
    @Idempotent
    public Object submitExpertReview(@RequestBody @Validated ExpertSubmitDto dto) {
        return ResponseUtil.ok(expertReviewSubmissionService.submitExpertReview(dto));
    }

    @PostMapping("/batchSubmit")
    @Operation(summary = "批量提交专家评审")
    @Idempotent
    public Object batchSubmitExpertReview(@RequestBody BatchExpertSubmitRequest request) {
        return ResponseUtil.ok(expertReviewSubmissionService.batchSubmitExpertReview(
                request == null ? null : request.getItems()));
    }

    @PostMapping("/rollbackSubmission")
    @Operation(summary = "退回专家重新评审")
    public Object rollbackExpertReviewSubmission(@RequestParam Integer shId,
                                                 @RequestParam Long submissionId) {
        expertReviewSubmissionService.rollback(shId, submissionId);
        return ResponseUtil.ok();
    }

    // ==================== 导出 ====================

    @GetMapping("/exportApplyDoc")
    @Operation(summary = "导出专家评审申报表")
    @Idempotent(uniqSufIdx = {1}, ttlSeconds = 600)
    public Object getExpertReviewApplyDoc(@RequestParam Integer shId, @RequestParam Long recordId,
                                          @RequestParam Long templateId) {
        return ResponseUtil.ok(projectDeclarationService.getExpertReviewApplyDoc(
                shId, recordId, templateId));
    }

    // ==================== 会审得分 ====================

    @GetMapping("/getLastCommentRound")
    @Operation(summary = "获取上轮专家评审轮次")
    public Object getRoundScore(@RequestParam Integer shId, @RequestParam Long recordId,
                                @RequestParam Long roundId) {
        XhyExpertReviewRoundBo round = reviewRoundService.getLastCommentRound(shId, recordId, roundId);
        return ResponseUtil.ok(round);
    }

    // ==================== 会审调分 ====================

    @PostMapping("/batchAdjustScore")
    @Operation(summary = "批量调整专家会审修正分")
    public Object batchAdjustScore(@RequestBody BatchAdjustScoreRequest request) {
        reviewRoundService.batchAdjustScore(request.getShId(), request.getRoundIds(),
                request.getAdjustType(), request.getFormula(), request.getCategoryFormulas());
        return ResponseUtil.ok();
    }

    @PostMapping("/expertReview/updateRoundResult")
    @Operation(summary = "更新专家会审轮次评审结果（不关闭轮次）")
    public Object updateRoundResult(@RequestParam Integer shId,
                                    @RequestParam List<Long> roundIds,
                                    @RequestParam Long resultTypeId) {
        reviewRoundService.updateRoundResultType(shId, roundIds, resultTypeId);
        return ResponseUtil.ok();
    }

    // ==================== 评分模块 ====================

    @GetMapping("/scoreCategories")
    @Operation(summary = "获取专家评审评分模块列表")
    public ApiResult<List<XhyProjectExpertScoreCategoryBo>> getScoreCategories(@RequestParam Integer shId, @RequestParam Long roundId) {
        return ApiResult.ok(reviewRoundService.getScoreCategories(shId, roundId));
    }
}
