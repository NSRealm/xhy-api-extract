package com.shy.admin.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestShId;
import com.shy.common.dto.export.QuestionListExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.*;
import com.shy.db.bo.QuestionnaireSearchBo;
import com.shy.db.entity.TkQuestionnaire;
import com.shy.db.entity.TkQuestionnaireOptions;
import com.shy.db.entity.TkQuestionnaireQuestions;
import com.shy.db.entity.ZpQuestionnaireCommitRecord;
import com.shy.db.enums.QuestionnaireTypeEnum;
import com.shy.db.service.ExportTaskService;
import com.shy.db.service.QuestionnaireService;
import com.shy.db.vo.BatchAddQuestionVo;
import com.shy.db.vo.QuestionnaireQuestionsVo;
import com.shy.db.vo.ZpQuestionnaireQuestionsDeatil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.apache.commons.lang3.StringUtils;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @author XQKJ_006
 */
@RestController
@RequestMapping("/admin/questionnaire")
@Tag(name = "问卷调查/信息收集/投票/题库api")
public class AdminQuestionnaireController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminQuestionnaireController.class);
    @Resource
    private QuestionnaireService questionnaireService;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private ExportTaskService exportTaskService;

    @GetMapping("/questionnaireList")
    @Operation(summary = "问卷列表", description = "分页获取问卷调查/信息收集/投票等列表，支持按发布状态、类型、标题筛选")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功，返回 { list, count }")})
    public Object getList(@Parameter(description = "协会ID") @RequestShId Integer shId, @Parameter(description = "发布状态：0下线 1上线 2私密") Integer publishStatus, @Parameter(description = "问卷标题，模糊搜索") String title, @Parameter(description = "类型：0普通问卷 1考试题库 2投票 3会员走访 4信息收集 5服务窗口表单 6作品投稿 7数据上报", example = "0") @RequestParam(defaultValue = "0") Integer type, @Parameter(description = "页码", required = true) @RequestParam Integer page, @Parameter(description = "每页条数", required = true) @RequestParam Integer limit, @Parameter(description = "是否与小程序联动（过滤到期问卷）", example = "false") @RequestParam(defaultValue = "false") Boolean isForWx) {
        Map<String, Object> map = questionnaireService.getList(shId, publishStatus, title, type, isForWx, page, limit);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/{id}/questionnaireDelete")
    @Operation(summary = "删除问卷", description = "逻辑删除指定问卷，需传入问卷ID和商会ID进行校验")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功，返回删除条数"), @ApiResponse(responseCode = "400", description = "参数错误或问卷不存在")})
    public Object delete(@Parameter(description = "问卷ID", required = true) @PathVariable("id") Integer id, @RequestShId Integer shId) {
        questionnaireService.assertQuestionnaireTenant(id, shId);
        int result = questionnaireService.deleteLogic(id, shId);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/preBatchAdd")
    @Operation(summary = "批量插入题目预检")
    public Object preBatchAdd(@RequestShId Integer shId, @RequestBody @Validated BatchAddQuestionVo batchAddQuestionVo) {
        // 批量预检不落库，但租户仍只认登录态
        batchAddQuestionVo.setShId(shId);
        return ResponseUtil.ok(batchAddQuestionVo.checkQuestion(true));
    }

    @PostMapping("/batchAdd")
    @Operation(summary = "批量插入题目")
    public Object batchAdd(@RequestShId Integer shId, @RequestBody @Validated BatchAddQuestionVo batchAddQuestionVo) {
        String result = "";
        // 幂等锁按登录租户隔离，防止跨租户互相阻塞
        batchAddQuestionVo.setShId(shId);
        String key = "batchAdd_" + shId;
        if (redisUtil.tryLock(key, 300000)) {
            questionnaireService.batchAdd(batchAddQuestionVo);
            result = "系统正在处理，请稍后刷新页面查询";
        } else {
            result = "系统正在处理，请不要重复操作";
        }
        return ResponseUtil.ok(result);
    }

    @GetMapping("/questionnaireDetail")
    @Operation(summary = "问卷详情", description = "根据问卷ID获取问卷完整信息，包含积分规则等")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功，返回 TkQuestionnaire 问卷实体")})
    public Object getDetail(@RequestShId Integer shId, @Parameter(description = "问卷ID", required = true) @RequestParam Integer id) {
        questionnaireService.assertQuestionnaireTenant(id, shId);
        TkQuestionnaire detail = questionnaireService.getQuestionnaireDetailWithPointRule(id);
        return ResponseUtil.ok(detail);
    }

    @PostMapping("/updateQuestionnaire")
    @Operation(summary = "编辑问卷", description = "更新问卷信息。必填：id；可修改标题、时间、参与规则、发布状态等")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功，返回更新条数"), @ApiResponse(responseCode = "400", description = "参数错误（id 为空）")})
    @Idempotent
    public Object updateQuestionnaire(@RequestShId Integer shId, TkQuestionnaire record) {
        if (record.getId() == null) {
            return ResponseUtil.badArgument();
        }
        // 先按登录租户确认问卷归属，再写回；shId 不允许由请求体指定
        questionnaireService.assertQuestionnaireTenant(record.getId(), shId);
        record.setShId(shId);
        int result = questionnaireService.updateQuestionnaireWithPointRuleId(record);
        questionnaireService.updateQuestionnaireEndTime(record);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/addQuestionnaire")
    @Operation(summary = "添加问卷", description = "创建新的问卷调查/信息收集/投票/题库等。必填：shId、title；type 参考 QuestionnaireTypeEnum：0普通问卷 1考试题库 2投票 4信息收集 6作品投稿 7数据上报")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功，返回插入条数（通常为 1）"), @ApiResponse(responseCode = "400", description = "参数校验失败（如 shId、title 为空）")})
    @Idempotent
    public Object addQuestionnaire(@RequestShId Integer shId, @Validated TkQuestionnaire record) {
        record.setShId(shId);
        int result = questionnaireService.addQuestionnaire(record);
        return ResponseUtil.ok(result);
    }

    @GetMapping("/questionnaireUserList")
    @Operation(summary = "指定人员列表")
    public Object questionnaireUserList(@RequestShId Integer shId, @RequestParam Integer questionnaireId, @RequestParam Integer page, @RequestParam Integer size) {
        questionnaireService.assertQuestionnaireTenant(questionnaireId, shId);
        Map<String, Object> map = questionnaireService.questionnaireUserList(shId, questionnaireId, page, size);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/addQuestionnaireUser")
    @Operation(summary = "添加指定人员")
    public Object addQuestionnaireUser(@RequestShId Integer shId, @RequestParam Integer questionnaireId, @RequestParam Long userId) {
        questionnaireService.assertQuestionnaireTenant(questionnaireId, shId);
        questionnaireService.addQuestionnaireUser(shId, questionnaireId, userId);
        return ResponseUtil.ok();
    }

    @GetMapping("/updateQuestionnaireUser")
    @Operation(summary = "更新指定人员状态（启用/禁用、备注）")
    public Object updateQuestionnaireUser(@RequestShId Integer shId, @RequestParam Integer questionnaireId, @RequestParam Long userId, @RequestParam Boolean enable, @RequestParam String remark) {
        questionnaireService.assertQuestionnaireTenant(questionnaireId, shId);
        questionnaireService.updateQuestionnaireUser(shId, questionnaireId, userId, enable, remark);
        return ResponseUtil.ok();
    }

    @PostMapping("/removeQuestionnaireUser")
    @Operation(summary = "删除指定人员")
    public Object removeQuestionnaireUser(@RequestShId Integer shId, @RequestParam Long id) {
        questionnaireService.assertQuestionnaireUserTenant(id, shId);
        questionnaireService.removeQuestionnaireUser(id);
        return ResponseUtil.ok();
    }

    @GetMapping("/questionsList")
    @Operation(summary = "题目列表", description = "分页获取问卷题目列表（不含选项），支持按标题模糊搜索")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功，返回 { list, count }")})
    public Object getQuestionsList(@Parameter(description = "协会ID") @RequestShId Integer shId, @Parameter(description = "问卷ID", required = true) @RequestParam Integer questionnaireId, @Parameter(description = "题目标题，模糊搜索") String title, @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer page, @Parameter(description = "每页条数", example = "1000") @RequestParam(defaultValue = "1000") Integer size) {
        questionnaireService.assertQuestionnaireTenant(questionnaireId, shId);
        Map<String, Object> map = questionnaireService.getQuestionsList(questionnaireId, shId, title, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/exportQuestions")
    @Operation(summary = "导出题目列表（异步）")
    @Idempotent(uniqSufIdx = {1})
    public Object exportQuestions(@RequestShId Integer shId, @Validated QuestionListExportDto exportDto, HttpServletRequest request) {
        // 导出任务按登录租户落库，忽略 DTO 内可能传入的 shId
        exportDto.setShId(shId);
        String exportTitle = StringUtils.isBlank(exportDto.getExportTitle()) ? TaskTypeEnum.QUESTION_LIST_EXPORT.getTypeName() : exportDto.getExportTitle();
        exportTaskService.addTask(exportDto.getShId(), JsonUtils.objectToJson(exportDto), exportTitle, TaskTypeEnum.QUESTION_LIST_EXPORT, request);
        return ResponseUtil.ok();
    }

    @PostMapping("/deleteQuestion")
    @Operation(summary = "删除题目", description = "逻辑删除指定问卷题目")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功"), @ApiResponse(responseCode = "400", description = "参数错误或题目不存在")})
    public Object deleteQuestion(@Parameter(description = "题目ID", required = true) @RequestParam Integer id, @RequestShId Integer shId) {
        // 删除前先确认题目属于当前登录协会
        questionnaireService.assertQuestionTenant(id, shId);
        questionnaireService.deleteQuestion(shId, id);
        return ResponseUtil.ok();
    }

    @PostMapping("/batchDeleteQuestion")
    @Operation(summary = "批量删除题目")
    public Object batchDeleteQuestion(@RequestParam List<Integer> ids, @RequestShId Integer shId, @RequestParam Integer questionnaireId) {
        questionnaireService.assertQuestionnaireTenant(questionnaireId, shId);
        questionnaireService.batchDeleteQuestion(shId, ids, questionnaireId);
        return ResponseUtil.ok();
    }

    @GetMapping("/questionDetail")
    @Operation(summary = "题目详情及选项列表", description = "获取指定题目的详情及选项列表，支持分页")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功，返回题目详情及选项列表")})
    public Object getQuestionDetail(@Parameter(description = "题目ID", required = true) @RequestParam Integer id, @Parameter(description = "协会ID") @RequestShId Integer shId, @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer page, @Parameter(description = "每页条数", example = "1000") @RequestParam(defaultValue = "1000") Integer size) {
        questionnaireService.assertQuestionTenant(id, shId);
        Map<String, Object> detail = questionnaireService.getQuestionDetail(id, shId, page, size);
        return ResponseUtil.ok(detail);
    }

    @PostMapping("/addQuestionOption")
    @Operation(summary = "添加题目及选项", description = "新增问卷题目及其选项，必填：shId、questionnaireId、questionTitle")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功，返回新增题目ID"), @ApiResponse(responseCode = "400", description = "参数校验失败")})
    public Object addQuestionOption(@RequestShId Integer shId, @RequestBody @Validated(Valid.Create.class) TkQuestionnaireQuestions record) {
        // 新增题目必须挂在本协会的问卷下
        questionnaireService.assertQuestionnaireTenant(record.getQuestionnaireId(), shId);
        record.setShId(shId);
        Integer result = questionnaireService.addQuestionsAndOptionsList(record);
        return ResponseUtil.ok(result);
    }

    /**
     * 根据投票问题的id和移动参数 修改sortOrder
     *
     * @param id 投票问题的id
     * @param sortOrder        移动参数
     */
    @Operation(summary = "投票问题列表问题sortOrder排序移动")
    @PostMapping("question/move")
    public Object moveQuestion(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam Integer sortOrder) {
        questionnaireService.assertQuestionTenant(id, shId);
        questionnaireService.moveQuestion(id, sortOrder);
        return ResponseUtil.ok();
    }

    @PostMapping("/updateQuestionOption")
    @Operation(summary = "修改题目及选项", description = "更新问卷题目及其选项，必填：id")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功，返回更新条数"), @ApiResponse(responseCode = "400", description = "参数校验失败（id 为空）")})
    public Object updateApplyConfigAndOptions(@RequestShId Integer shId, @RequestBody @Validated(Valid.Update.class) TkQuestionnaireQuestions record) {
        questionnaireService.assertQuestionTenant(record.getId(), shId);
        record.setShId(shId);
        Integer result = questionnaireService.updateQuestionsAndOptions(record);
        return ResponseUtil.ok(result);
    }

    @GetMapping("optionDetail")
    @Operation(summary = "获取投票项详情")
    public Object optionDetail(@RequestShId Integer shId, @RequestParam Integer optionId) {
        questionnaireService.assertOptionTenant(optionId, shId);
        TkQuestionnaireOptions optionDetail = questionnaireService.getOptionDetail(optionId, false);
        return ResponseUtil.ok(optionDetail);
    }

    @PostMapping("updateOptionSort")
    @Operation(summary = "修改投票项排序号")
    public Object updateOptionSort(@RequestShId Integer shId, @RequestParam Integer optionId, @RequestParam Integer sortOrder) {
        questionnaireService.assertOptionTenant(optionId, shId);
        questionnaireService.updateOptionSort(optionId, sortOrder);
        return ResponseUtil.ok();
    }

    @PostMapping("saveOptionSingle")
    @Operation(summary = "新增/修改投票选项", description = "新增或修改单个投票选项的图文介绍，有 id 为修改，无 id 为新增")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功"), @ApiResponse(responseCode = "400", description = "参数校验失败")})
    public Object saveOptionSingle(@RequestShId Integer shId, @RequestBody TkQuestionnaireOptions options) {
        // 修改时必须先确认选项归属；新增时确认所属题目归属
        if (options.getId() != null) {
            questionnaireService.assertOptionTenant(options.getId(), shId);
        }
        questionnaireService.assertQuestionTenant(options.getQuestionId(), shId);
        options.setShId(shId);
        questionnaireService.saveOptionSingle(options);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteOption")
    @Operation(summary = "删除投票选项", description = "删除指定的投票选项")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功"), @ApiResponse(responseCode = "400", description = "参数错误或选项不存在")})
    public Object deleteOption(@RequestShId Integer shId, @Parameter(description = "选项ID", required = true) @RequestParam Integer optionId) {
        questionnaireService.assertOptionTenant(optionId, shId);
        questionnaireService.deleteOption(optionId);
        return ResponseUtil.ok();
    }

    @PostMapping("/publish")
    @Operation(summary = "问卷上下线", description = "修改问卷发布状态。必填：id、shId、publishStatus（0下线 1上线 2私密）")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功，返回更新条数"), @ApiResponse(responseCode = "400", description = "参数缺失（id、shId、publishStatus 任一为空）")})
    public Object publish(@RequestShId Integer shId, TkQuestionnaire questionnaire) {
        if (questionnaire.getId() == null || questionnaire.getPublishStatus() == null) {
            return ResponseUtil.badArgument();
        }
        questionnaireService.assertQuestionnaireTenant(questionnaire.getId(), shId);
        questionnaire.setShId(shId);
        int num = questionnaireService.publish(questionnaire);
        return ResponseUtil.ok(num);
    }

    @GetMapping("/preview")
    @Operation(summary = "获取题目预览列表")
    public Object getApplyConfigPreviewList(@RequestShId Integer shId, @RequestParam Integer id) {
        questionnaireService.assertQuestionnaireTenant(id, shId);
        List<ZpQuestionnaireQuestionsDeatil> list = questionnaireService.getListForPreview(id, shId);
        return ResponseUtil.ok(list);
    }

    @Operation(summary = "获得参与人员列表")
    @PostMapping("/getUserListByQuestionnaireId")
    public Object getUserListByQuestionnaireId(@RequestShId Integer shId, @RequestBody QuestionnaireSearchBo searchBo) {
        searchBo.setShId(shId);
        if (searchBo.getQuestionnaireId() != null) {
            questionnaireService.assertQuestionnaireTenant(searchBo.getQuestionnaireId(), shId);
        }
        Map<String, Object> map = questionnaireService.getAnswerUserListV2(searchBo);
        return ResponseUtil.ok(map);
    }

    @Operation(summary = "获得未参与人员列表")
    @PostMapping("/getNotCommit")
    public Object getNotCommit(@RequestShId Integer shId, @RequestBody QuestionnaireSearchBo searchBo) {
        searchBo.setShId(shId);
        if (searchBo.getQuestionnaireId() != null) {
            questionnaireService.assertQuestionnaireTenant(searchBo.getQuestionnaireId(), shId);
        }
        return ResponseUtil.ok(questionnaireService.getNotCommit(searchBo));
    }

    @Operation(summary = "获取最新一条提交记录")
    @PostMapping("/getLatestCommit")
    public Object getLatestCommit(@RequestShId Integer shId, @RequestBody QuestionnaireSearchBo searchBo) {
        searchBo.setShId(shId);
        if (searchBo.getQuestionnaireId() != null) {
            questionnaireService.assertQuestionnaireTenant(searchBo.getQuestionnaireId(), shId);
        }
        return ResponseUtil.ok(questionnaireService.getLatestCommit(searchBo));
    }

    @Operation(summary = "导出未参与人员列表")
    @PostMapping("/exportNotCommit")
    public Object exportNotCommit(@RequestShId Integer shId, @RequestBody QuestionnaireSearchBo searchBo) {
        searchBo.setShId(shId);
        if (searchBo.getQuestionnaireId() != null) {
            questionnaireService.assertQuestionnaireTenant(searchBo.getQuestionnaireId(), shId);
        }
        return ResponseUtil.ok(questionnaireService.exportNotCommit(searchBo));
    }

    @PostMapping("deleteAnswer")
    @Operation(summary = "删除提交答案")
    public Object deleteAnswer(@RequestShId Integer shId, @RequestParam Long recordId) {
        questionnaireService.assertCommitRecordTenant(recordId, shId);
        questionnaireService.deleteAnswer(recordId, null);
        return ResponseUtil.ok();
    }

    @GetMapping("statisticalData")
    @Operation(summary = "投票数据统计")
    public Object statisticalData(@RequestShId Integer shId, @RequestParam Integer questionnaireId) {
        questionnaireService.assertQuestionnaireTenant(questionnaireId, shId);
        Map<String, Object> result = questionnaireService.getStatisticalData(questionnaireId, shId);
        return ResponseUtil.ok(result);
    }

    @GetMapping("/questionsWithOptions")
    @Operation(summary = "获取投票题目以及投票项得票数", description = "根据问卷ID获取题目列表及选项得票数，支持按序号或得票数排序")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功，返回题目列表 List<TkQuestionnaireQuestions>")})
    public Object getQuestionsWithOptions(@Parameter(description = "问卷ID", required = true) @RequestParam Integer questionnaireId, @Parameter(description = "协会ID") @RequestShId Integer shId, @Parameter(description = "选项排序方式：1按序号 2按投票数", example = "1") @RequestParam(defaultValue = "1") Integer sortType) {
        questionnaireService.assertQuestionnaireTenant(questionnaireId, shId);
        List<TkQuestionnaireQuestions> questionList = questionnaireService.getQuestionList(shId, questionnaireId, true, sortType);
        return ResponseUtil.ok(questionList);
    }

    @PostMapping("/updateVoteCount")
    @Operation(summary = "修改投票次数", description = "修改问卷的投票次数限制。请求体需包含 shId、questionnaireId、voteCount")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "成功")})
    public Object updateVoteCount(@RequestShId Integer shId, @RequestBody QuestionnaireQuestionsVo questionsVo) {
        questionnaireService.assertQuestionnaireTenant(questionsVo.getQuestionnaireId(), shId);
        questionsVo.setShId(shId);
        questionnaireService.updateVoteCount(questionsVo);
        return ResponseUtil.ok();
    }

    @PostMapping("changeRequireState")
    @Operation(summary = "切换必/选填状态")
    public Object changeRequireState(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam Integer isRequired) {
        questionnaireService.assertQuestionTenant(id, shId);
        questionnaireService.changeRequireState(id, isRequired);
        return ResponseUtil.ok();
    }

    @PostMapping("importQuestionnaire")
    @Operation(summary = "导入题目及选项", parameters = {@Parameter(name = "file", description = "excel文件"), @Parameter(name = "questionnaireId", description = "问卷id")})
    public Object importQuestionnaire(@RequestShId Integer shId, @RequestParam MultipartFile file, @RequestParam Integer questionnaireId) throws IOException {
        questionnaireService.assertQuestionnaireTenant(questionnaireId, shId);
        questionnaireService.importQuestionnaire(file, shId, questionnaireId);
        return ResponseUtil.ok();
    }

    @PostMapping("copyQuestionnaire")
    @Operation(summary = "复制问卷")
    public Object copyQuestionnaire(@RequestShId Integer shId, @RequestParam Integer questionnaireId, @RequestParam Integer type, @RequestParam String newQuestionnaireName) {
        questionnaireService.assertQuestionnaireTenant(questionnaireId, shId);
        questionnaireService.copyQuestionnaire(shId, questionnaireId, type, newQuestionnaireName);
        return ResponseUtil.ok();
    }

    @PostMapping("questionnaireCommit")
    @Operation(summary = "秘书处添加/编辑答案")
    public Object questionnaireCommit(@RequestShId Integer shId, @RequestBody @Validated ZpQuestionnaireCommitRecord record) {
        // 秘书处代填同样只能写本协会的问卷
        questionnaireService.assertQuestionnaireTenant(record.getQuestionnaireId(), shId);
        record.setShId(shId);
        questionnaireService.questionnaireCommit(record, record.getUserId(), null, null);
        return ResponseUtil.ok();
    }

    @GetMapping("/markProblem")
    @Operation(summary = "标识题目是否有问题")
    public Object markProblem(@RequestShId Integer shId, @Parameter(description = "题目id") @RequestParam Integer id, @Parameter(description = "是否有问题") @RequestParam Boolean isProblem) {
        questionnaireService.assertQuestionTenant(id, shId);
        questionnaireService.markProblem(id, isProblem);
        return ResponseUtil.ok();
    }

    @Operation(summary = "导出参与记录（带条件）")
    @PostMapping("/exportCommitRecordWithSearch")
    public Object exportCommitRecordWithSearch(@RequestShId Integer shId, @RequestBody QuestionnaireSearchBo searchBo, HttpServletRequest request) {
        searchBo.setShId(shId);
        //获取问卷对象，同时按登录租户校验归属
        TkQuestionnaire questionnaire = questionnaireService.getQuestionnaireDetail(searchBo.getQuestionnaireId(), shId);
        AssertUtils.error(questionnaire == null, "问卷不存在，请检查提交信息！");
        //根据问卷类型划分
        TaskTypeEnum taskTypeEnum = TaskTypeEnum.DATA_REPORT_SEARCH_EXPORT;
        if (questionnaire.getType() == QuestionnaireTypeEnum.INFO_COLLECT.getType()) {
            taskTypeEnum = TaskTypeEnum.COLLECT_INFO_SEARCH_EXPORT;
        } else if (questionnaire.getType() == QuestionnaireTypeEnum.QUESTIONNAIRE.getType()) {
            taskTypeEnum = TaskTypeEnum.QUESTION_SEARCH_EXPORT;
        }
        exportTaskService.addTask(searchBo.getShId(), JsonUtils.objectToJson(searchBo), searchBo.getExportTitle(), taskTypeEnum, request);
        return ResponseUtil.ok();
    }

    @GetMapping("getImportTemplate")
    @Operation(summary = "获取导入模板")
    public Object getImportTemplate(@RequestShId Integer shId, @RequestParam Integer questionnaireId) {
        questionnaireService.assertQuestionnaireTenant(questionnaireId, shId);
        String importTemplate = questionnaireService.getImportTemplate(questionnaireId);
        return ResponseUtil.ok(importTemplate);
    }

    @PostMapping("importAnswer")
    @Operation(summary = "导入答案")
    public Object importAnswer(@RequestShId Integer shId, @RequestPart MultipartFile file, @RequestParam Long userId, @RequestParam(defaultValue = "0") Long memberId, @RequestParam Integer questionnaireId) throws IOException {
        questionnaireService.assertQuestionnaireTenant(questionnaireId, shId);
        questionnaireService.importAnswer(questionnaireId, userId, memberId, file, true);
        return ResponseUtil.ok();
    }
}
