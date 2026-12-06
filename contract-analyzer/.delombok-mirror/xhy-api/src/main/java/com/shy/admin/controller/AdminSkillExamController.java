package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.dto.SkillExamScoreModifyDto;
import com.shy.db.entity.XhySkillExam;
import com.shy.db.entity.XhySkillExamPaper;
import com.shy.db.service.SkillExamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;

/**
 * 职业技能认定-管理端
 */
@RestController
@RequestMapping("/admin/skillExam")
@Tag(name = "职业技能认定api")
public class AdminSkillExamController {

    @Resource
    private SkillExamService skillExamService;

    @GetMapping("/list")
    @Operation(summary = "考试批次列表")
    public Object list(@RequestShId Integer shId,
                       @RequestParam Integer page,
                       @RequestParam Integer size,
                       @RequestParam(required = false) String title) {
        return ResponseUtil.ok(skillExamService.getExamList(shId, page, size, title));
    }

    @GetMapping("/detail")
    @Operation(summary = "考试批次详情")
    public Object detail(@RequestParam Long id, @RequestShId Integer shId) {
        return ResponseUtil.ok(skillExamService.getExamDetail(id, shId));
    }

    @PostMapping("/add")
    @Operation(summary = "新增考试批次")
    public Object add(@Validated(Valid.Create.class) @RequestBody XhySkillExam exam,
                      @RequestShId Integer shId) {
        exam.setShId(shId);
        return ResponseUtil.ok(skillExamService.addExam(exam));
    }

    @PostMapping("/update")
    @Operation(summary = "更新考试批次")
    public Object update(@Validated(Valid.Update.class) @RequestBody XhySkillExam exam,
                         @RequestShId Integer shId) {
        exam.setShId(shId);
        skillExamService.updateExam(exam);
        return ResponseUtil.ok();
    }

    @PostMapping("/delete")
    @Operation(summary = "删除考试批次")
    public Object delete(@RequestShId Integer shId, @RequestParam Long id) {
        skillExamService.deleteExam(shId, id);
        return ResponseUtil.ok();
    }

    @PostMapping("/online")
    @Operation(summary = "上下线")
    public Object online(@RequestShId Integer shId,
                         @RequestParam Long id,
                         @RequestParam Boolean publishStatus) {
        skillExamService.online(shId, id, publishStatus);
        return ResponseUtil.ok();
    }

    @PostMapping("/copy")
    @Operation(summary = "复制考试批次（含考卷打分表单与报名配置，不含考评员/报名考生）")
    public Object copy(@RequestShId Integer shId, @RequestParam Long id) {
        return ResponseUtil.ok(skillExamService.copyExam(id, shId));
    }

    @GetMapping("/paper/list")
    @Operation(summary = "考卷列表")
    public Object paperList(@RequestParam Long examId, @RequestShId Integer shId) {
        return ResponseUtil.ok(skillExamService.getPaperList(examId, shId));
    }

    @GetMapping("/paper/detail")
    @Operation(summary = "考卷详情")
    public Object paperDetail(@RequestParam Long paperId, @RequestShId Integer shId) {
        return ResponseUtil.ok(skillExamService.getPaperDetail(paperId, shId));
    }

    @PostMapping("/paper/add")
    @Operation(summary = "新增考卷")
    public Object paperAdd(@Validated(Valid.Create.class) @RequestBody XhySkillExamPaper paper,
                           @RequestShId Integer shId) {
        paper.setShId(shId);
        return ResponseUtil.ok(skillExamService.addPaper(paper));
    }

    @PostMapping("/paper/update")
    @Operation(summary = "更新考卷")
    public Object paperUpdate(@Validated(Valid.Update.class) @RequestBody XhySkillExamPaper paper,
                              @RequestShId Integer shId) {
        paper.setShId(shId);
        skillExamService.updatePaper(paper);
        return ResponseUtil.ok();
    }

    @PostMapping("/paper/delete")
    @Operation(summary = "删除考卷")
    public Object paperDelete(@RequestShId Integer shId, @RequestParam Long paperId) {
        skillExamService.deletePaper(shId, paperId);
        return ResponseUtil.ok();
    }

    @GetMapping("/examiner/list")
    @Operation(summary = "批次考评员列表")
    public Object examinerList(@RequestShId Integer shId,
                               @RequestParam Long examId,
                               @RequestParam Integer page,
                               @RequestParam Integer size) {
        return ResponseUtil.ok(skillExamService.getExaminerList(shId, examId, page, size));
    }

    @PostMapping("/examiner/add")
    @Operation(summary = "添加批次考评员（系统用户，不要求专家身份）")
    public Object examinerAdd(@RequestShId Integer shId, @RequestParam Long examId,
                              @RequestParam List<Long> userIds) {
        skillExamService.addExaminers(shId, examId, userIds);
        return ResponseUtil.ok();
    }

    @GetMapping("/examiner/importTemplate")
    @Operation(summary = "考评员导入模板（姓名、手机号）")
    public Object examinerImportTemplate(@RequestShId Integer shId) {
        return ResponseUtil.ok(skillExamService.getExaminerImportTemplate(shId));
    }

    @PostMapping("/examiner/import")
    @Operation(summary = "导入考评员（Excel，按手机号匹配系统用户）")
    public Object examinerImport(@RequestShId Integer shId,
                                 @RequestParam Long examId,
                                 @RequestPart("file") MultipartFile file) throws IOException {
        return ResponseUtil.ok(skillExamService.importExaminers(shId, examId, file));
    }

    @PostMapping("/examiner/delete")
    @Operation(summary = "删除考评员")
    public Object examinerDelete(@RequestShId Integer shId, @RequestParam Long id) {
        skillExamService.deleteExaminer(shId, id);
        return ResponseUtil.ok();
    }

    @GetMapping("/candidate/list")
    @Operation(summary = "报名考生列表")
    public Object candidateList(@RequestShId Integer shId,
                                @RequestParam Long examId,
                                @RequestParam(required = false) String keyword,
                                @RequestParam Integer page,
                                @RequestParam Integer size) {
        return ResponseUtil.ok(skillExamService.getCandidateList(shId, examId, keyword, page, size));
    }

    @PostMapping("/candidate/import")
    @Operation(summary = "导入考生（创建用户 + 报名关联 + 表单答案）")
    public Object candidateImport(@RequestShId Integer shId,
                                  @RequestParam Long examId,
                                  @RequestPart("file") MultipartFile file) throws IOException {
        return ResponseUtil.ok(skillExamService.importCandidates(shId, examId, file));
    }

    @PostMapping("/candidate/delete")
    @Operation(summary = "删除报名考生")
    public Object candidateDelete(@RequestShId Integer shId,
                                  @RequestParam Long examId,
                                  @RequestParam Long signUserId,
                                  @RequestUser Long userId) {
        skillExamService.deleteCandidate(shId, examId, signUserId, userId);
        return ResponseUtil.ok();
    }

    @GetMapping("/paper/pages")
    @Operation(summary = "考卷试题（只读：页+字段+答案）")
    public Object paperPages(@RequestShId Integer shId,
                             @RequestParam Long paperId,
                             @RequestParam Long examUserId) {
        return ResponseUtil.ok(skillExamService.getPaperPagesForView(shId, paperId, examUserId));
    }

    @GetMapping("/scoreResult/list")
    @Operation(summary = "考试成绩列表")
    public Object scoreResultList(@RequestShId Integer shId,
                                  @RequestParam Long examId,
                                  @RequestParam(required = false) Long paperId,
                                  @RequestParam(required = false) String keyword,
                                  @RequestParam(required = false) Integer scoreStatus,
                                  @RequestParam(required = false) Integer passStatus,
                                  @RequestParam Integer page,
                                  @RequestParam Integer size) {
        return ResponseUtil.ok(skillExamService.getScoreResultList(shId, examId, paperId, keyword, scoreStatus, passStatus, page, size));
    }

    @GetMapping("/scoreResult/export")
    @Operation(summary = "导出考试成绩（按筛选条件，含通过/未通过）")
    public Object scoreResultExport(@RequestShId Integer shId,
                                    @RequestParam Long examId,
                                    @RequestParam(required = false) Long paperId,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) Integer scoreStatus,
                                    @RequestParam(required = false) Integer passStatus) {
        return ResponseUtil.ok(skillExamService.exportScoreResult(shId, examId, paperId, keyword, scoreStatus, passStatus));
    }

    @GetMapping("/score/list")
    @Operation(summary = "考生大题评分明细")
    public Object scoreList(@RequestParam Long examUserId,
                            @RequestShId Integer shId,
                            @RequestParam(required = false) Long paperId) {
        return ResponseUtil.ok(skillExamService.getScoresByExamUser(examUserId, shId, paperId));
    }

    @GetMapping("/score/detail")
    @Operation(summary = "评分详情")
    public Object scoreDetail(@RequestParam Long scoreId, @RequestShId Integer shId) {
        return ResponseUtil.ok(skillExamService.getScoreDetail(scoreId, shId));
    }

    @PostMapping("/score/modify")
    @Operation(summary = "秘书处修改大题页评分")
    public Object scoreModify(@RequestBody SkillExamScoreModifyDto dto,
                              @RequestUser Long userId,
                              @RequestShId Integer shId) {
        dto.setShId(shId);
        Long id = skillExamService.submitScoreModify(dto.getShId(), dto.getPaperId(), dto.getExamUserId(),
                dto.getPageId(), userId, dto.getAnswers());
        return ResponseUtil.ok(id);
    }

    @GetMapping("/score/log/list")
    @Operation(summary = "考评记录（评分提交/修改日志）")
    public Object scoreLogList(@RequestShId Integer shId,
                               @RequestParam Long examId,
                               @RequestParam(required = false) Long paperId,
                               @RequestParam(required = false) String keyword,
                               @RequestParam Integer page,
                               @RequestParam Integer size) {
        return ResponseUtil.ok(skillExamService.getScoreLogList(shId, examId, paperId, keyword, page, size));
    }

    @GetMapping("/score/log/detail")
    @Operation(summary = "考评记录详情（修改前/后对比）")
    public Object scoreLogDetail(@RequestShId Integer shId, @RequestParam Long id) {
        return ResponseUtil.ok(skillExamService.getScoreLogDetail(shId, id));
    }
}
