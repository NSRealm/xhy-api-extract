package com.shy.admin.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.TkQuestionnaireQuestions;
import com.shy.db.entity.ZpExamPaper;
import com.shy.db.service.ExamPaperService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 考试试卷管理（考试 → 试卷 → 题库 中间层）。
 *
 * @author backend
 */
@RestController
@RequestMapping("/admin/examPaper")
@Tag(name = "考试试卷管理")
public class AdminExamPaperController {

    @Resource
    private ExamPaperService examPaperService;

    @GetMapping("list")
    @Operation(summary = "试卷列表")
    public Object list(@RequestShId Integer shId,
                       @RequestParam(required = false) Integer composeType,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> map = examPaperService.getList(shId, composeType, page, limit);
        return ResponseUtil.ok(map);
    }

    @GetMapping("detail")
    @Operation(summary = "试卷详情")
    public Object detail(@RequestParam Long id, @RequestShId Integer shId) {
        ZpExamPaper paper = examPaperService.getDetail(id, shId);
        return ResponseUtil.ok(paper);
    }

    @PostMapping("create")
    @Idempotent
    @Operation(summary = "创建试卷")
    public Object create(@RequestBody @Validated(Valid.Create.class) ZpExamPaper paper,
                         @RequestShId Integer shId) {
        paper.setShId(shId);
        Long id = examPaperService.createPaper(paper);
        return ResponseUtil.ok(id);
    }

    @PostMapping("update")
    @Idempotent
    @Operation(summary = "编辑试卷")
    public Object update(@RequestBody @Validated(Valid.Update.class) ZpExamPaper paper,
                         @RequestShId Integer shId) {
        paper.setShId(shId);
        examPaperService.updatePaper(paper);
        return ResponseUtil.ok();
    }

    @PostMapping("/{id}/delete")
    @Operation(summary = "删除试卷")
    public Object delete(@PathVariable Long id, @RequestShId Integer shId) {
        examPaperService.deletePaper(id, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("questionList")
    @Operation(summary = "试卷固定题目列表（只读）")
    public Object questionList(@RequestParam Long paperId, @RequestShId Integer shId) {
        List<TkQuestionnaireQuestions> list = examPaperService.getPaperQuestionList(paperId, shId);
        return ResponseUtil.ok(list);
    }
}
