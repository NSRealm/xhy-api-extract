package com.declare.controller;

import cn.hutool.core.collection.CollUtil;
import com.declare.entity.bo.XhyCommentHistoryBo;
import com.declare.entity.bo.XhyProjectDeclarationBo;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.entity.common.XhyPage;
import com.declare.entity.dto.RecordSearchDto;
import com.declare.entity.vo.DeclareResultMessageReqVo;
import com.declare.service.CommentHistoryService;
import com.declare.service.ExportTaskService;
import com.declare.service.ProjectDeclarationService;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.AuthContext;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.InquiryNodeDto;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.export.DeclareApplyExportDto;
import com.shy.common.dto.export.ExportMetaDto;
import com.shy.common.entity.ApiResult;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.process.ProcessLogBo;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.util.*;
import com.shy.common.vo.DeclareDataVo;
import com.shy.common.vo.FieldStatVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * <p>
 * 项目申报表 前端控制器
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@RestController
@RequestMapping("/admin/declaration")
public class AdminProjectDeclarationController {

    @Resource
    private ProjectDeclarationService projectDeclarationService;
    @Resource
    private TokenUtils tokenUtils;
    @Resource
    private ExportTaskService exportTaskService;
    @Resource
    private CommentHistoryService commentHistoryService;

    @GetMapping("data")
    @Operation(summary = "项目申报统计数据")
    public Object getDeclareData(@RequestShId Integer shId,@RequestParam Long declareId){
        DeclareDataVo declareData = projectDeclarationService.getDeclareData(shId, declareId);
        return ResponseUtil.ok(declareData);
    }

    @GetMapping("draftRecordList")
    @Operation(summary = "申报草稿列表")
    public Object draftRecordList(@RequestShId Integer shId, @RequestParam Long declareId,
                                  @RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer size) {
        // 仅返回草稿联系信息，不走正式记录列表（正式列表默认排除草稿）
        return ResponseUtil.ok(projectDeclarationService.getDraftRecordPage(shId, declareId, page, size));
    }

    @GetMapping("fields")
    @Operation(summary = "可统计的字段")
    public Object fields(@RequestShId Integer shId, @RequestParam Long declareId) {
        List<FormFieldBo> statFields = projectDeclarationService.getStatFields(shId, declareId);
        return ResponseUtil.ok(statFields);
    }

    @GetMapping("fieldStat")
    @Operation(summary = "字段统计结果")
    public Object fieldStat(@RequestShId Integer shId, @RequestParam Long declareId, @RequestParam Long fieldId) {
        List<FieldStatVo> statFields = projectDeclarationService.fieldStat(shId, declareId, fieldId);
        return ResponseUtil.ok(statFields);
    }

    @GetMapping("processLogs")
    @Operation(summary = "最新动态")
    public Object processLogs(@RequestShId Integer shId, @RequestParam Long declareId, @RequestParam Integer page, @RequestParam Integer size) {
        return ResponseUtil.ok(projectDeclarationService.declareProcessLogs(shId, declareId, page, size));
    }

    @GetMapping("list")
    @Operation(summary = "项目申报列表")
    public Object list(@RequestShId Integer shId, String title, Boolean publishStatus,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size, Integer branchId, HttpServletRequest request) {
        // publishStatus 为空时不过滤，管理后台列表默认由前端传已上线
        return ResponseUtil.ok(projectDeclarationService.getList(shId, title, publishStatus, page, size, true, true, branchId, request));
    }

    @GetMapping("getDeclareByTitle")
    @Operation(summary = "根据标题搜索项目申报列表")
    public Object getDeclareByTitle(@RequestShId Integer shId, @RequestParam String title) {
        return ResponseUtil.ok(projectDeclarationService.getDeclareByTitle(shId, title));
    }

    @GetMapping("detail")
    @Operation(summary = "项目申报详情")
    public Object detail(@RequestParam Long id, @LoginInfo XhyPrincipal principal) {
        projectDeclarationService.checkDeclarationBranch(id, principal);
        return ResponseUtil.ok(projectDeclarationService.getDetail(id));
    }

    @PostMapping("create")
    @Operation(summary = "创建项目申报")
    @Idempotent
    public Object create(@RequestBody @Validated(Valid.Create.class) XhyProjectDeclarationBo declaration, @RequestShId Integer shId) {
        declaration.setShId(shId);
        projectDeclarationService.create(declaration);
        return ResponseUtil.ok();
    }

    @PostMapping("update")
    @Operation(summary = "编辑/删除/上下线项目申报")
    public Object update(@RequestBody @Validated(Valid.Update.class) XhyProjectDeclarationBo declaration, @LoginInfo XhyPrincipal principal) {
        projectDeclarationService.checkDeclarationBranch(declaration.getId(), principal);
        projectDeclarationService.update(declaration);
        return ResponseUtil.ok();
    }

    @PostMapping("copy")
    @Operation(summary = "复制项目申报")
    public Object copy(@RequestShId Integer shId, @RequestParam Long declarationId, String title, @LoginInfo XhyPrincipal principal) {
        projectDeclarationService.checkDeclarationBranch(declarationId, principal);
        projectDeclarationService.copy(shId, declarationId, title);
        return ResponseUtil.ok();
    }

    @PostMapping("commit")
    @Operation(summary = "秘书处修改申报信息")
    @Idempotent
    public Object commit(@RequestBody @Validated XhyProjectDeclareRecordBo record, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(projectDeclarationService.commitRecord(record, principal));
    }

    @PostMapping("commitDraft")
    @Operation(summary = "保存申报草稿")
    @Idempotent
    public Object commitDraft(@RequestShId Integer shId, @RequestBody @Validated XhyProjectDeclareRecordBo record) {
        // 草稿的协会以登录上下文为准，请求体 shId 不作为租户来源
        record.setShId(shId);
        return ResponseUtil.ok(projectDeclarationService.commitDraft(shId, record));
    }

    @PostMapping("updateSingleFieldAns")
    @Operation(summary="秘书处修改单个表单字段答案")
    @Idempotent
    public Object updateSingleFieldAns(@RequestShId Integer shId, @RequestBody @Validated SingleFieldAnswer fieldAnswer) {
        // 记录归属由服务层按登录协会校验
        projectDeclarationService.updateSingleFieldAns(shId, fieldAnswer);
        return ResponseUtil.ok();
    }


    @PostMapping("recordList")
    @Operation(summary = "申报记录")
    public Object recordList(@RequestShId Integer shId, @RequestBody RecordSearchDto recordSearchDto) {
        // 查询条件里的协会必须用登录上下文覆盖，防止前端传别家 shId
        recordSearchDto.setShId(shId);
        return ResponseUtil.ok(projectDeclarationService.getRecordPage(recordSearchDto));
    }

    @PostMapping("simpleRecordList")
    @Operation(summary = "获取简易的申报记录 不包含表单流程等")
    public Object simpleRecordList(@RequestShId Integer shId, @RequestBody RecordSearchDto recordSearchDto) {
        recordSearchDto.setShId(shId);
        recordSearchDto.setStatusExcludeList(Collections.singletonList(-4));
        return ResponseUtil.ok(projectDeclarationService.getRecordList(recordSearchDto));
    }

    @GetMapping("recordDetail")
    @Operation(summary = "申报详情")
    public Object recordDetail(@RequestShId Integer shId, @RequestParam Long recordId) {
        return ResponseUtil.ok(projectDeclarationService.getRecordDetail(shId, recordId));
    }

    @PostMapping("genRecordNo")
    @Operation(summary = "按规则生成申报编号")
    @Idempotent(uniqSufIdx = {0})
    public Object genRecordNo(@RequestParam Long recordId, @LoginInfo XhyPrincipal principal) {
        // 详情页空号补号：未配规则必须报错；shId 取登录态，不信前端
        return ResponseUtil.ok(projectDeclarationService.updateRecordNoIfAbsent(principal.getShId(), recordId, true));
    }

    @GetMapping("certFillInfo")
    @Operation(summary = "项目申报发证预填信息")
    public Object certFillInfo(@RequestShId Integer shId, @RequestParam Long recordId) {
        return ResponseUtil.ok(projectDeclarationService.getCertFillDto(shId, recordId));
    }

    @PostMapping("deleteRecord")
    @Operation(summary = "删除申报记录")
    public Object deleteRecord(@RequestParam Long recordId) {
        // 租户取登录态，不信前端传参；记录归属在 Service 内按记录自身的 sh_id 校验
        projectDeclarationService.deleteRecord(AuthContext.current().requireShId(), recordId);
        return ResponseUtil.ok();
    }

    @PostMapping("setRefRecord")
    @Operation(summary = "设置关联申报记录")
    public Object setRefRecord(@RequestParam Long recordId, @RequestParam Long refRecordId) {
        // 租户取登录态，记录归属在 Service 内校验，避免凭 recordId 操作别家申报
        projectDeclarationService.setRefDeclareRecord(AuthContext.current().requireShId(), recordId, refRecordId);
        return ResponseUtil.ok();
    }

    @PostMapping("clearRefRecord")
    @Operation(summary = "取消关联申报记录")
    public Object clearRefRecord(@RequestParam Long recordId) {
        projectDeclarationService.clearRefDeclareRecord(AuthContext.current().requireShId(), recordId);
        return ResponseUtil.ok();
    }

    @PostMapping("materialVerify")
    @Operation(summary = "申报材料审核")
    @Idempotent
    public Object materialVerify(@RequestBody @Validated ProcessAuditDto processAuditDto, @LoginInfo XhyPrincipal principal) {
        // 有无附件均使用真实登录身份，避免通过省略附件或伪造操作人绕过审核权限。
        processAuditDto.setShId(principal.getShId());
        processAuditDto.setUserId(principal.getUserId());
        projectDeclarationService.materialVerify(processAuditDto);
        return ResponseUtil.ok();
    }

    @GetMapping("getApplyDocByDeclarationRecordId")
    @Operation(summary = "通过申报记录id生成申报表")
    @Idempotent(uniqSufIdx = {1}, ttlSeconds = 600)
    public Object getApplyDocByDeclarationRecordId(@RequestShId Integer shId, @RequestParam Long recordId,
                                                   @RequestParam(required = false) Long templateId) {
        return ResponseUtil.ok(projectDeclarationService.getApplyDoc(shId, recordId, templateId));
    }

    @GetMapping("getExpertReviewApplyDoc")
    @Operation(summary = "导出专家评审申报表")
    @Idempotent(uniqSufIdx = {1}, ttlSeconds = 600)
    public Object getExpertReviewApplyDoc(@RequestShId Integer shId, @RequestParam Long recordId,
                                          @RequestParam Long templateId) {
        return ResponseUtil.ok(projectDeclarationService.getExpertReviewApplyDoc(shId, recordId, templateId));
    }

    @PostMapping("batchGetExpertReviewApplyDoc")
    @Operation(summary = "批量导出专家评审申报表")
    public Object batchGetExpertReviewApplyDoc(@RequestShId Integer shId, @RequestBody DeclareApplyExportDto dto, HttpServletRequest request) {
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        dto.setNeedAttachments(true);
        // 导出任务落库的协会必须是登录协会
        dto.setShId(shId);
        exportTaskService.addExportTask(dto.getShId(), TaskTypeEnum.DECLARE_EXPERT_REVIEW_APPLY_EXPORT, TaskTypeEnum.DECLARE_EXPERT_REVIEW_APPLY_EXPORT.getTypeName(),
                JsonUtils.objectToJson(dto), principal);
        return ResponseUtil.ok();
    }

    @PostMapping("exportRecordFormAnswer")
    @Operation(summary = "导出申报表单答案")
    public Object exportRecordFormAnswer(@RequestShId Integer shId, @RequestBody RecordSearchDto recordSearchDto, HttpServletRequest request) {
        recordSearchDto.setShId(shId);
        String url = projectDeclarationService.exportRecordFormAnswer(recordSearchDto);
        return ResponseUtil.ok(url);
    }


    @GetMapping("expertAcceptanceList")
    @Operation(summary = "专家评审需知提交记录")
    public Object expertAcceptanceList(@RequestShId Integer shId, @RequestParam Long declarationId,
                                       @RequestParam(required = false) Long groupId) {
        return ResponseUtil.ok(projectDeclarationService.expertAcceptanceList(shId, declarationId, groupId));
    }

    @PostMapping("expertCommentExport")
    @Operation(summary = "导出申报记录")
    public Object expertCommentExport(@RequestShId Integer shId, @RequestBody RecordSearchDto recordSearchDto, HttpServletRequest request) {
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        // 导出任务协会以登录上下文为准
        recordSearchDto.setShId(shId);
        exportTaskService.addExportTask(recordSearchDto.getShId(), TaskTypeEnum.DECLARE_EXPERT_COMMENT, recordSearchDto.getExportTitle(),
                JsonUtils.objectToJson(recordSearchDto), principal);

        return ResponseUtil.ok();
    }

    @GetMapping("attachmentFields")
    @Operation(summary = "项目申报附件字段")
    public Object attachmentFields(@RequestShId Integer shId, @RequestParam Long declareId) {
        return ResponseUtil.ok(projectDeclarationService.attachmentFields(shId, declareId));
    }

    @PostMapping("attachmentExport")
    @Operation(summary = "导出项目申报附件")
    public Object attachmentExport(@RequestShId Integer shId, @RequestBody RecordSearchDto recordSearchDto, HttpServletRequest request) {
        if (CollUtil.isEmpty(recordSearchDto.getAttachmentFieldIds())) {
            return ResponseUtil.fail(-1, "请选择需要导出附件的字段");
        }
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        // 导出任务协会以登录上下文为准
        recordSearchDto.setShId(shId);
        exportTaskService.addExportTask(recordSearchDto.getShId(), TaskTypeEnum.DECLARE_ATTACHMENT, recordSearchDto.getExportTitle(),
                JsonUtils.objectToJson(recordSearchDto), principal);

        return ResponseUtil.ok();
    }

    @PostMapping("/exportDeclareProcessRecords")
    @Operation(summary = "导出项目申报审批记录")
    public Object exportDeclareProcessRecords(@RequestShId Integer shId, @RequestBody @Validated ExportMetaDto exportMetaDto, HttpServletRequest request) {
        AssertUtils.error(CollectionUtils.isEmpty(exportMetaDto.getRecordId()), "未选择导出记录！");
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        // 导出任务协会以登录上下文为准
        exportMetaDto.setShId(shId);
        exportTaskService.addExportTask(exportMetaDto.getShId(), TaskTypeEnum.DECLARE_PROCESS_RECORD_EXPORT, exportMetaDto.getExportTitle(),
                JsonUtils.objectToJson(exportMetaDto), principal);

        return ResponseUtil.ok();
    }

    @GetMapping("/getDeclareId")
    @Operation(summary = "根据recordId查询declareId")
    public Object getDeclareId(@RequestShId Integer shId, @RequestParam Long recordId) {
        return ResponseUtil.ok(projectDeclarationService.getDeclareId(shId, recordId));
    }

    @PostMapping("/noticeExpertComment")
    @Operation(summary = "通知专家评审")
    public Object noticeExpertComment(@RequestShId Integer shId,  @RequestParam Long roundId) {
        projectDeclarationService.noticeExpertComment(shId, roundId);
        return ResponseUtil.ok();
    }

    @PostMapping("/setDeclareResult")
    @Operation(summary = "设置评审结果", parameters = {
            @Parameter(name = "recordIds", description = "评审记录id集合"),
            @Parameter(name = "typeId", description = "评审结果类型id"),
            @Parameter(name = "nodeId", description = "关联的节点id 为空则设置全局的评审结果")
    })
    public ApiResult<Boolean> setDeclareResult(@RequestShId Integer shId, @RequestParam List<Long> recordIds, @RequestParam Long typeId,
                                               @RequestParam(required = false) Long nodeId) {
        return ApiResult.ok(projectDeclarationService.setDeclareResult(shId, recordIds, typeId, nodeId));
    }

    @GetMapping("/getUploadApplyProcess")
    @Operation(summary = "获取流程中的申报表数据", parameters = {
            @Parameter(name = "recordId", description = "申报记录id")
    })
    public ApiResult<List<ProcessLogBo>> getUploadApplyProcess(@RequestShId Integer shId, @RequestParam Long recordId) {
        return ApiResult.ok(projectDeclarationService.getUploadApplyProcess(shId, recordId));
    }

    @GetMapping("/getInquiryProcess")
    @Operation(summary = "获取流程中的问询节点数据", parameters = {
            @Parameter(name = "recordId", description = "申报记录id")
    })
    public ApiResult<List<InquiryNodeDto>> getInquiryProcess(@RequestShId Integer shId, @RequestParam Long recordId) {
        return ApiResult.ok(projectDeclarationService.getInquiryProcess(shId, recordId));
    }

    @GetMapping("/getCommentHistoryList")
    @Operation(summary = "获取评审历史记录列表")
    public ApiResult<XhyPage<XhyCommentHistoryBo>> getCommentHistoryList(@RequestShId Integer shId, @RequestParam Long declareId, @RequestParam Long nodeId,
                                                                         @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return ApiResult.ok(commentHistoryService.getCommentHistoryList(shId, declareId, nodeId, page, size));
    }

    @PostMapping("/getHistoryRelationList")
    @Operation(summary = "获取评审历史关联的申报记录")
    public ApiResult<XhyPage<XhyProjectDeclareRecordBo>> getHistoryRelationList(@RequestShId Integer shId, @RequestBody RecordSearchDto recordSearchDto) {
        // 历史关联查询条件里的协会以登录上下文为准
        recordSearchDto.setShId(shId);
        return ApiResult.ok(commentHistoryService.getHistoryRelationList(recordSearchDto));
    }

    @PostMapping("/updateCommentHistory")
    @Operation(summary = "更新评审历史记录")
    public ApiResult<Boolean> updateCommentHistory(@RequestShId Integer shId, @RequestBody XhyCommentHistoryBo bo) {
        // 历史记录的协会以登录上下文为准
        bo.setShId(shId);
        commentHistoryService.updateCommentHistory(bo);
        return ApiResult.ok();
    }

    @PostMapping("/sendResultMessage")
    @Operation(summary = "发送申报记录结果通知给申请人")
    public ApiResult<Boolean> sendResultMessage(@RequestShId Integer shId, @RequestBody @Validated DeclareResultMessageReqVo reqVo) {
        projectDeclarationService.sendResultMessage(shId, reqVo);
        return ApiResult.ok();
    }

}
