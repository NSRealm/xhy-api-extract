package com.shy.admin.controller;

import com.shy.common.dto.export.BatchExamResultExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.annotation.DesensitizationData;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.WxCodeTypeEnum;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.bo.CorrectExamOperatorBo;
import com.shy.db.bo.CorrectExaminationBo;
import com.shy.db.dto.ExaminationSignUserSearchDto;
import com.shy.db.entity.TkActivityWxacode;
import com.shy.db.entity.TkQuestionnaireQuestions;
import com.shy.db.entity.ZpExamination;
import com.shy.db.entity.ZpExaminationSetting;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.ActivityWxacodeService;
import com.shy.db.service.ExaminationService;
import com.shy.db.service.ExportTaskService;
import com.shy.db.service.SignUpUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @date 2022/4/1
 * @desc
 */
@RestController
@RequestMapping("/admin/examination")
@Tag(name = "考试管理")
public class AdminExaminationController {

    @Autowired
    private ExaminationService examinationService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Resource
    private ExportTaskService exportTaskService;
    @Autowired
    private ActivityWxacodeService wxCodeService;

    @GetMapping("list")
    @Operation(summary="考试列表")
    public Object list(@RequestShId Integer shId, String title, Boolean publishStatus,
                       @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size,
                       @RequestParam(defaultValue = "1") Integer type, Long categoryId) {
        Map<String, Object> map = examinationService.getList(shId, title, type, publishStatus, page, size, categoryId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("detail")
    @Operation(summary="考试详情")
    public Object detail(@RequestShId Integer shId, @RequestParam Long id) {
        ZpExamination examination = examinationService.getDetail(id, shId);
        return ResponseUtil.ok(examination);
    }

    @PostMapping("create")
    @Idempotent
    @Operation(summary="创建考试")
    public Object createExamination(@RequestShId Integer shId, @RequestBody @Validated(Valid.Create.class) ZpExamination examination) {
        examination.setType(1);
        examination.setShId(shId);
        examinationService.createExamination(examination);
        return ResponseUtil.ok(examination.getId());
    }

    @PostMapping("copyExamination")
    @Operation(summary="复制考试")
    public Object copyExamination( @RequestShId Integer shId,
                                   @RequestParam Long examinationId,
                                   @RequestParam String newExaminationName) {
        Long newId = examinationService.copyExamination(shId, examinationId, newExaminationName, true);
        return ResponseUtil.ok(newId);
    }

    @PostMapping("update")
    @Idempotent
    @Operation(summary="更新考试")
    public Object updateExamination(@RequestShId Integer shId, @RequestBody @Validated(Valid.Update.class) ZpExamination examination) {
        // 先按当前租户校验考试归属，避免按 id 修改其它协会的考试。
        examinationService.getDetail(examination.getId(), shId);
        examination.setShId(shId);
        examinationService.updateExamination(examination);
        return ResponseUtil.ok();
    }

    @PostMapping("updatePublishStatus")
    @Operation(summary="上下线考试")
    public Object updatePublishStatus(@RequestShId Integer shId, @RequestParam Long examinationId,@RequestParam Boolean publishStatus) {
        examinationService.getDetail(examinationId, shId);
        examinationService.updatePublishStatus(examinationId, publishStatus);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteExamination")
    @Operation(summary="删除考试")
    public Object deleteExamination(@RequestShId Integer shId, @RequestParam Long examinationId) {
        examinationService.getDetail(examinationId, shId);
        examinationService.deleteExamination(examinationId);
        return ResponseUtil.ok();
    }

    @GetMapping("getExaminationSetting")
    @Operation(summary="获取考试分数题型设置")
    public Object getExaminationSetting(@RequestParam(required = false) Long examinationId,@RequestParam List<Integer> questionnaireIds,
                                        @RequestParam Integer examinationType) {
        Map<Integer, ZpExaminationSetting> map = examinationService.getExaminationSetting(examinationId, questionnaireIds, examinationType);
        return ResponseUtil.ok(map);
    }

    @GetMapping("getExaminationSettingByBank")
    @Operation(summary="获取考试题型设置（按题库分组，支持不限题库统一抽题/各题库分开抽题）")
    public Object getExaminationSettingByBank(@RequestParam(required = false) Long examinationId,
                                              @RequestParam List<Integer> questionnaireIds,
                                              @RequestParam Integer examinationType,
                                              @RequestParam(defaultValue = "0") Integer bankMode) {
        Map<Integer, Map<Integer, ZpExaminationSetting>> map = examinationService.getExaminationSettingByBank(
                examinationId, questionnaireIds, examinationType, bankMode);
        return ResponseUtil.ok(map);
    }

    @GetMapping("examinationResultList")
    @Operation(summary="考试结果列表",parameters = {
    })
    public Object examinationResultList(@RequestParam Long examinationId, Boolean pass, @RequestParam(defaultValue = "1") Integer examType,
                                        @RequestParam Integer page, @RequestParam Integer size, String keyword,
                                        String sortField, String sortType, Long userId,
                                        @RequestParam(required = false) Integer correctStatus,
                                        @LoginInfo XhyPrincipal principal) {
        // 成绩查询必须使用当前登录主体的协会，服务层还会校验报名事项归属。
        Map<String, Object> resultList = examinationService.getExaminationResultList(
                principal.getShId(), examinationId, pass, examType, page, size, keyword, sortField, sortType, userId, correctStatus);
        return ResponseUtil.ok(resultList);
    }

    @GetMapping("getUserAnswerList")
    @Operation(summary="考试题目列表")
    public Object questionList(@RequestShId Integer shId, @RequestParam Long examinationResultId) {
        List<TkQuestionnaireQuestions> list = examinationService.getExaminationQuestionsWithResult(shId, examinationResultId, true);
        return ResponseUtil.ok(list);
    }

    @PostMapping("correctExamination")
    @Operation(summary="改卷")
    public Object correctExamination(@RequestBody @Validated List<CorrectExaminationBo> list, @RequestParam Long examinationResultId,
                                     @LoginInfo XhyPrincipal principal) {
        examinationService.correctExamination(list, examinationResultId,
                new CorrectExamOperatorBo(principal.getUserId(), principal.getShId()));
        return ResponseUtil.ok();
    }

    @GetMapping("exportExamination")
    @Operation(summary="导出成绩列表记录", description = "subjectId 为成绩主体id，subType 为报名类型：考试3/培训2/继续教育5")
    public Object exportExamination(@RequestParam  Long subjectId,
                                    @RequestParam(required = false)  Integer subType,
                                    @LoginInfo XhyPrincipal principal,
                                    @RequestParam(required = false)  Integer examType,
                                    @RequestParam(required = false)  Boolean pass,
                                    @RequestParam(required = false) List<Long> columnIds,
                                    @RequestParam(required = false) Integer correctStatus) {
        String url = examinationService.exportExamination(subjectId, subType, principal.getShId(), examType, pass, columnIds, correctStatus);
        return ResponseUtil.ok(url);
    }

    @GetMapping("exportResultDetail")
    @Operation(summary = "导出考试结果明细")
    public Object exportResultDetail(@RequestShId Integer shId, @RequestParam Long resultId) {
        String url = examinationService.exportResultDetail(resultId, shId);
        return ResponseUtil.ok(url);
    }

    @GetMapping("batchExportResultDetail")
    @Operation(summary = "批量导出考试结果明细")
    public Object batchExportResultDetail(@RequestShId Integer shId, @Validated BatchExamResultExportDto exportDto, HttpServletRequest request) {
        exportDto.setShId(shId);
        exportTaskService.addTask(exportDto.getShId(), JsonUtils.objectToJson(exportDto), exportDto.getExportTitle(), TaskTypeEnum.BATCH_EXAM_RESULT_EXPORT, request);
        return ResponseUtil.ok();
    }

    @PostMapping("examinationUsers")
    @Operation(summary="考试报名人员列表")
    @DesensitizationData
    public Object examinationUsers(@Validated @RequestBody ExaminationSignUserSearchDto dto) {
        return ResponseUtil.ok(examinationService.getExaminationUsers(dto));
    }

    /**
     * 批量发证
     *
     * @param shId          商会id
     * @param examinationId 考试id
     * @return 发证结果
     */
    @PostMapping("batchCreateCert")
    @Operation(summary="批量发证")
    @Idempotent
    public Object batchCreateCert(@RequestShId Integer shId, @RequestParam Long examinationId) {
        Map<String, Object> map = signUpUserService.batchCreateCert(shId, examinationId, null, SignUpTypeEnum.EXAM.getType(), null);
        return ResponseUtil.ok(map);
    }

    @PostMapping("exportUsers")
    @Operation(summary="导出考试报名人员")
    public Object exportUsers(@Validated @RequestBody ExaminationSignUserSearchDto dto, HttpServletRequest request) {
        String exportTitle = StringUtils.defaultIfBlank(dto.getExportTitle(), TaskTypeEnum.EXAMINATION_SIGN_EXPORT.getTypeName());
        exportTaskService.addTask(dto.getShId(), JsonUtils.objectToJson(dto), exportTitle,
                TaskTypeEnum.EXAMINATION_SIGN_EXPORT, request);
        return ResponseUtil.ok();
    }

    @Operation(summary="根据考试结果表的id删除考试结果")
    @GetMapping("deleteExamResultById")
    public Object deleteExamResultById(@RequestParam  Long id,
                                       @RequestShId Integer shId) {
        examinationService.deleteExamResultById(id, shId);
        return ResponseUtil.ok();
    }

    /**
     * 获取二维码
     * @param shId
     * @param examinationId
     * @return
     */
    @GetMapping("/getSignUpCode")
    @Operation(summary = "获取报名二维码")
    public Object getSignUpCode(@RequestShId Integer shId, Long examinationId) {
        TkActivityWxacode code = wxCodeService.genCode(shId, WxCodeTypeEnum.WX_CODE_EXAMINATION.getKey(), examinationId);
        return ResponseUtil.ok(code.getRegisterCode());
    }

    @GetMapping("exerciseRecords")
    @Operation(summary = "刷题记录")
    public Object exerciseRecords(@RequestShId Integer shId, @RequestParam Long examinationId,@RequestParam Integer page, @RequestParam Integer size) {
        examinationService.getDetail(examinationId, shId);
        Map<String, Object> map = examinationService.getExerciseRecords(examinationId, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("exportExerciseRecords")
    @Operation(summary = "导出刷题记录")
    public Object exportExerciseRecords(@RequestShId Integer shId, @RequestParam Long examinationId) {
        examinationService.getDetail(examinationId, shId);
        String url = examinationService.exportExerciseRecords(examinationId);
        return ResponseUtil.ok(url);
    }

}
