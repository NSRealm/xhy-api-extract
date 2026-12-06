package com.shy.mms.controller;

import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.*;
import com.shy.db.enums.QuestionnaireTypeEnum;
import com.shy.db.service.ExaminationService;
import com.shy.db.service.QuestionnaireService;
import com.shy.db.service.WorksCommissionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * @author XQKJ_006
 */
@RestController
@RequestMapping("/mms/questionnaire")
@Tag(name = "问卷调查mms端api")
public class MmsQuestionnaireController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MmsQuestionnaireController.class);
    @Resource
    private QuestionnaireService questionnaireService;
    @Autowired
    private ExaminationService examinationService;
    @Autowired
    private WorksCommissionService worksCommissionService;

    @GetMapping("/list")
    @Operation(summary = "问卷列表", parameters = {@Parameter(name = "type", description = "问卷类型 0普通问卷 1考试 2投票 3 会员走访 4 信息收集 5 服务窗口 6 投稿"), @Parameter(name = "isForImport", description = "是否为选择导入的列表，导入时需要过滤掉有无法导入字段的问卷")})
    public Object getList(@RequestParam Integer shId, String title, @RequestParam Integer page, @RequestParam Integer limit, @RequestParam(defaultValue = "0") Integer type, @RequestParam(defaultValue = "false") Boolean isForImport) {
        List<TkQuestionnaire> list = questionnaireService.selectQuestionnaireList(shId, 1, title, new Date(), type, page, limit, true, isForImport);
        HashMap<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("total", (int) PageInfo.of(list).getTotal());
        return ResponseUtil.ok(map);
    }

    /**
     * @param
     * @param sortType 选项排序类型  1按序号 2按投票数
     * @return
     * @desc 根据id查看
     */
    @GetMapping("/questions_list_v2")
    @Operation(summary = "题目列表带选项", parameters = {@Parameter(name = "sortType", description = "选项排序方式 1按序号 2按投票数")})
    public Object getQuestionsListV2(@RequestParam Integer questionnaireId, @RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer sortType) {
        List<TkQuestionnaireQuestions> questionList = questionnaireService.getQuestionList(shId, questionnaireId, true, sortType);
        return ResponseUtil.ok(questionList);
    }

    @PostMapping("questionnaireCommit")
    @Operation(summary = "提交问卷")
    @Idempotent
    public Object questionnaireCommit(@RequestBody @Validated ZpQuestionnaireCommitRecord record, @RequestParam Long memberId) {
        questionnaireService.questionnaireCommit(record, record.getUserId(), null, memberId);
        return ResponseUtil.ok();
    }

    @GetMapping("getImportTemplate")
    @Operation(summary = "获取导入模板")
    public Object getImportTemplate(@RequestParam Integer questionnaireId) {
        String importTemplate = questionnaireService.getImportTemplate(questionnaireId);
        return ResponseUtil.ok(importTemplate);
    }

    @PostMapping("importAnswer")
    @Operation(summary = "导入答案")
    public Object importAnswer(@RequestPart MultipartFile file, @RequestParam Long userId, @RequestParam(defaultValue = "0") Long memberId, @RequestParam Integer questionnaireId) throws IOException {
        questionnaireService.importAnswer(questionnaireId, userId, memberId, file, false);
        return ResponseUtil.ok();
    }

    @GetMapping("/detail")
    @Operation(summary = "问卷详情")
    public Object getDetail(@RequestParam Integer id) {
        TkQuestionnaire questionnaire = questionnaireService.getQuestionnaireDetail(id);
        return ResponseUtil.ok(questionnaire);
    }

    @GetMapping("/getUserAnswerList")
    @Operation(summary = "用户考试答案列表", parameters = {@Parameter(name = "resultId", description = "答卷记录id", required = true)})
    public Object getUserAnswerList(@RequestParam Long resultId, @RequestUser Long userId) {
        List<TkQuestionnaireQuestions> list = examinationService.getMmsExaminationQuestionsWithResult(userId, resultId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("records")
    @Operation(summary = "问卷/投稿记录")
    public Object methodName(@RequestParam Long userId, @RequestParam Integer shId, @RequestParam Integer questionnaireId) {
        TkQuestionnaire questionnaire = questionnaireService.getQuestionnaireDetail(questionnaireId);
        AssertUtils.error(questionnaire == null, "未找到信息");
        if (questionnaire.getType().equals(QuestionnaireTypeEnum.SUBMISSION_WORKS.getType())) {
            List<XhyWorksCommission> commissionList = worksCommissionService.getCommissionListByUserId(userId, questionnaireId.longValue());
            return ResponseUtil.ok(commissionList);
        }
        List<ZpQuestionnaireCommitRecord> recordList = questionnaireService.getCommitRecordByQuestionnaireId(shId, questionnaireId, userId, null);
        return ResponseUtil.ok(recordList);
    }

    @PostMapping("deleteRecord")
    public Object deleteRecord(@RequestParam Long recordId, @RequestParam Long userId, @RequestParam Integer questionnaireId) {
        worksCommissionService.deleteRecord(recordId, userId, questionnaireId);
        return ResponseUtil.ok();
    }
}
