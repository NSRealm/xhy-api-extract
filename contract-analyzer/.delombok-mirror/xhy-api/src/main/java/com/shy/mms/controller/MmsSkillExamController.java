package com.shy.mms.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.SkillExamAbandonDto;
import com.shy.db.dto.SkillExamScoreSubmitDto;
import com.shy.db.service.SkillExamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 职业技能认定-MMS考评员端
 */
@RestController
@RequestMapping("/mms/skillExam")
@Tag(name = "职业技能认定-考评员")
public class MmsSkillExamController {

    @Resource
    private SkillExamService skillExamService;

    @GetMapping("/exam/list")
    @Operation(summary = "可选考试批次（仅上线）")
    public Object examList(@RequestParam Integer shId,
                           @RequestParam Integer page,
                           @RequestParam Integer size,
                           @RequestParam(required = false) String title,
                           @RequestUser Long userId) {
        if (!skillExamService.isExaminer(shId, userId)) {
            return ResponseUtil.fail(403, "无考评权限");
        }
        return ResponseUtil.ok(skillExamService.getExamList(shId, page, size, title, true, userId));
    }

    @GetMapping("/exam/detail")
    @Operation(summary = "考试批次详情")
    public Object examDetail(@RequestParam Long id, @RequestParam Integer shId, @RequestUser Long userId) {
        if (!skillExamService.isExamExaminer(shId, id, userId)) {
            return ResponseUtil.fail(403, "无考评权限");
        }
        return ResponseUtil.ok(skillExamService.getExamDetail(id, shId));
    }

    @GetMapping("/paper/list")
    @Operation(summary = "考卷列表")
    public Object paperList(@RequestParam Long examId, @RequestParam Integer shId, @RequestUser Long userId) {
        if (!skillExamService.isExamExaminer(shId, examId, userId)) {
            return ResponseUtil.fail(403, "无考评权限");
        }
        return ResponseUtil.ok(skillExamService.getPaperList(examId, shId));
    }

    @GetMapping("/candidate/list")
    @Operation(summary = "考评考生列表（含评分状态）")
    public Object candidateList(@RequestParam Integer shId,
                                @RequestParam Long examId,
                                @RequestParam(required = false) Long paperId,
                                @RequestParam(required = false) String keyword,
                                @RequestParam(required = false) Integer evaluateStatus,
                                @RequestParam Integer page,
                                @RequestParam Integer size,
                                @RequestUser Long userId) {
        if (!skillExamService.isExamExaminer(shId, examId, userId)) {
            return ResponseUtil.fail(403, "无考评权限");
        }
        return ResponseUtil.ok(skillExamService.getExamUserCandidateList(shId, examId, paperId, keyword,
                evaluateStatus, page, size));
    }

    @GetMapping("/paper/pages")
    @Operation(summary = "考卷试题（大题页+字段）")
    public Object paperPages(@RequestParam Integer shId,
                             @RequestParam Long paperId,
                             @RequestParam Long signUserId,
                             @RequestUser Long userId) {
        if (!skillExamService.isPaperExaminer(shId, paperId, userId)) {
            return ResponseUtil.fail(403, "无考评权限");
        }
        return ResponseUtil.ok(skillExamService.getPaperPagesForScore(shId, paperId, signUserId, userId));
    }

    @GetMapping("/paper/fields")
    @Operation(summary = "某大题字段（含答案；已评字段只读）")
    public Object paperFields(@RequestParam Integer shId,
                              @RequestParam Long paperId,
                              @RequestParam Long pageId,
                              @RequestParam Long signUserId,
                              @RequestUser Long userId) {
        if (!skillExamService.isPaperExaminer(shId, paperId, userId)) {
            return ResponseUtil.fail(403, "无考评权限");
        }
        return ResponseUtil.ok(skillExamService.getPaperPageFieldsForScore(shId, paperId, signUserId, pageId, userId));
    }

    @GetMapping("/score/list")
    @Operation(summary = "考生已评字段明细")
    public Object scoreList(@RequestParam Integer shId,
                            @RequestParam Long paperId,
                            @RequestParam Long signUserId,
                            @RequestUser Long userId) {
        if (!skillExamService.isPaperExaminer(shId, paperId, userId)) {
            return ResponseUtil.fail(403, "无考评权限");
        }
        return ResponseUtil.ok(skillExamService.getScoresByExamUser(
                skillExamService.getOrCreateExamUser(shId, paperId, signUserId, userId).getId(), shId, paperId));
    }

    @PostMapping("/score/submit")
    @Operation(summary = "提交大题页评分（整页占坑；未选题按基础分计分）")
    public Object scoreSubmit(@RequestBody SkillExamScoreSubmitDto dto, @RequestUser Long userId) {
        Long id = skillExamService.submitPageScore(dto.getShId(), dto.getPaperId(), dto.getSignUserId(),
                dto.getPageId(), userId, dto.getAnswers());
        return ResponseUtil.ok(id);
    }

    @PostMapping("/score/abandon")
    @Operation(summary = "弃考：本卷全部试题记 0 分")
    public Object scoreAbandon(@RequestBody SkillExamAbandonDto dto, @RequestUser Long userId) {
        if (dto == null || !skillExamService.isPaperExaminer(dto.getShId(), dto.getPaperId(), userId)) {
            return ResponseUtil.fail(403, "无考评权限");
        }
        Long id = skillExamService.abandonScore(dto.getShId(), dto.getPaperId(), dto.getSignUserId(),
                userId, dto.getSignUrl());
        return ResponseUtil.ok(id);
    }
}
