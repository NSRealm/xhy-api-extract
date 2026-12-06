package com.declare.controller;

import cn.hutool.core.util.StrUtil;
import com.declare.entity.dto.CompanyAuditExportDto;
import com.declare.entity.bo.XhyProjectDeclarationBo;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.entity.bo.XhyProjectExpertAcceptanceBo;
import com.declare.entity.bo.XhyProjectDeclareAuditRoleBo;
import com.declare.entity.dto.MmsDeclareRecordSearchDto;
import com.declare.entity.dto.MmsDeclareRecordExportDto;
import com.declare.service.ExportTaskService;
import com.declare.service.FinalCommentVoteService;
import com.declare.service.ProjectDeclareAuditRoleService;
import com.declare.service.ProjectDeclarationService;
import com.declare.service.DeclarationNodeDocumentService;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.InquiryNodeDto;
import com.shy.common.entity.ApiResult;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.process.ProcessLogBo;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.TokenUtils;
import com.shy.common.vo.ProjectDeclarationDashboard;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description mms端api
 * @createTime 2023年03月24日 10:40:00
 */
@RestController
@RequestMapping("/mms/declaration")
public class MmsProjectDecController {

    @Autowired
    private ProjectDeclarationService projectDeclarationService;
    @Resource
    private DeclarationNodeDocumentService nodeDocumentService;
    @Autowired
    private ProjectDeclareAuditRoleService projectDeclareAuditRoleService;
    @Resource
    private ExportTaskService exportTaskService;
    @Resource
    private TokenUtils tokenUtils;
    @Resource
    private FinalCommentVoteService finalCommentVoteService;

    @GetMapping("dashboard")
    @Operation(summary = "首页待办")
    public Object dashboard(HttpServletRequest request) {
        ProjectDeclarationDashboard dashboardData = projectDeclarationService.getDashboardData(request);
        return ResponseUtil.ok(dashboardData);
    }

    @GetMapping("list")
    @Operation(summary = "项目申报列表")
    public Object declarationList(Integer shId, String title, @RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "true") Boolean isMember,
                                  HttpServletRequest request, @LoginInfo XhyPrincipal principal) {
        // 兼容旧 shId 参数但以登录态协会为准，避免统计跨租户读取。
        return ResponseUtil.ok(projectDeclarationService.getList(principal.getShId(), title, true, page, size, false, isMember, null, request));
    }

    @GetMapping("/detail")
    @Operation(summary = "项目申报详情")
    public Object declarationDetail(@RequestParam Long id) {
        XhyProjectDeclarationBo declaration = projectDeclarationService.getDetail(id);
        Map<String, Object> map = new HashMap<>();
        map.put("declaration", declaration);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/auditRole/list")
    @Operation(summary = "评审角色权限列表")
    public ApiResult<List<XhyProjectDeclareAuditRoleBo>> auditRoleList(@RequestParam Integer shId, @RequestParam Long declarationId) {
        return ApiResult.ok(projectDeclareAuditRoleService.listByDeclarationId(shId, declarationId));
    }

    @GetMapping("/recordList")
    @Operation(summary = "mms查看用户的某个项目申报的申报记录")
    public Object getUserCommitList(MmsDeclareRecordSearchDto searchDto,
                                    @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size,
                                    @LoginInfo XhyPrincipal principal) {
        // 协会和用户取登录态，筛选条件的兼容与默认值在服务内处理。
        return ResponseUtil.ok(projectDeclarationService.getMmsUserCommitList(principal.getShId(), principal.getUserId(), searchDto, page, size));
    }

    @PostMapping("/exportDeclareRecords")
    @Operation(summary = "MMS 申报记录异步导出")
    public Object exportDeclareRecords(@RequestBody MmsDeclareRecordExportDto dto, @LoginInfo XhyPrincipal principal) {
        if (dto.getDeclarationId() == null) {
            return ResponseUtil.fail(445, "请先选择项目申报后再导出");
        }
        // 项目归属和任务名称由业务服务统一处理，Controller 只校验参数并转发。
        String exportTitle = projectDeclarationService.getMmsRecordExportTitle(principal.getShId(), dto);
        exportTaskService.addExportTask(principal.getShId(), TaskTypeEnum.DECLARE_MMS_RECORD_EXPORT,
                exportTitle, JsonUtils.objectToJson(dto), principal);
        return ResponseUtil.ok();
    }

    @GetMapping("/recordDetail")
    @Operation(summary = "mms用户查看申报记录")
    public Object declareRecordDetail( @RequestParam Long recordId) {
        return ResponseUtil.ok(projectDeclarationService.declareRecordDetail(recordId));
    }

    @PostMapping("/revoke")
    @Operation(summary = "撤回申报信息")
    public Object revoke(@RequestParam Integer shId, @RequestParam Long recordId,@RequestUser Long userId) {
        projectDeclarationService.revoke(shId, recordId, userId);
        return ResponseUtil.ok();
    }

    @GetMapping("/getApplyDocByRecordId")
    @Operation(summary = "获取申请表")
    // 生成申请表是分钟级操作（取数 → 模板渲染 → 可选 PDF 转换 → 上传 COS），TTL 必须覆盖整个执行过程；
    // 否则 30 秒后锁过期、用户重试会真的再起一份（2026-09-28 线上该接口 Read timed out 即此链路）
    @Idempotent(uniqSufIdx = {1}, ttlSeconds = 600)
    public Object getApplyDocByRecordId(@RequestParam Integer shId, @RequestParam Long recordId,
                                        @RequestParam(required = false) Long templateId) {
        return ResponseUtil.ok(projectDeclarationService.getApplyDoc(shId, recordId, templateId));
    }

    @GetMapping("/getVoteRecordDetailInfo")
    @Operation(summary = "按表决事项获取对应申报记录详情信息（终评议事表决）")
    @Idempotent(uniqSufIdx = {1})
    public Object getVoteRecordDetailInfo(@RequestParam Integer shId, @RequestParam Long voteId, @RequestParam Long groupId) {
        return ResponseUtil.ok(finalCommentVoteService.getVoteRecordDetailInfo(shId, voteId, groupId));
    }

    @GetMapping("/finalVote/pageByGroup")
    @Operation(summary = "议事表决：按表决分组获取申报记录评审结果")
    public Object finalVotePageByGroup(@RequestParam Integer shId, @RequestParam Long groupId) {
        return ResponseUtil.ok(finalCommentVoteService.finalVotePageByGroup(shId, groupId));
    }

    @PostMapping("/getApplyDoc")
    @Operation(summary = "获取填充后的申请表")
    // 同上：填充并生成申请表同样是分钟级操作，锁 TTL 需覆盖执行过程
    @Idempotent(ttlSeconds = 600)
    public Object getApplyDoc(@RequestUser Long userId, @RequestBody List<FormPageBo> formPages, @RequestParam Long declareId,
                              @RequestParam Long templateId, Long projectTypeId) {
        return ResponseUtil.ok(projectDeclarationService.getApplyDoc(declareId, formPages, templateId, projectTypeId));
    }

    @PostMapping("/checkRepeatSubmit")
    @Operation(summary = "校验能否多次提交")
    @Idempotent
    public Object checkRepeatSubmit(@RequestParam Long declareId, @RequestUser Long userId,@RequestParam(defaultValue = "0") Long memberId,Long recordId) {
        projectDeclarationService.checkRepeatSubmit(declareId, userId, memberId, recordId);
        return ResponseUtil.ok();
    }

    @PostMapping("/copyRecord")
    @Operation(summary = "复制提交记录")
    @Idempotent
    public Object copyRecord(@RequestParam Long recordId) {
        return ResponseUtil.ok(projectDeclarationService.copyRecord(recordId));
    }

    @PostMapping("/commit")
    @Operation(summary = "提交申报信息")
    @Idempotent
    public Object commitDeclaration(@RequestBody @Validated XhyProjectDeclareRecordBo record, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(projectDeclarationService.commitRecord(record, principal));
    }

    @PostMapping("/commitDraft")
    @Operation(summary = "提交申报信息草稿")
    @Idempotent
    public Object commitDraft(@RequestBody @Validated XhyProjectDeclareRecordBo record) {
        return ResponseUtil.ok(projectDeclarationService.commitDraft(record));
    }

    @GetMapping("/getDeclareId")
    @Operation(summary = "根据recordId查询declareId")
    public Object getDeclareId( @RequestParam Long recordId) {
        return ResponseUtil.ok(projectDeclarationService.getDeclareId(recordId));
    }

    /**
     * 单位审核列表
     */
    @GetMapping("companyAuditDeclares")
    @Operation(summary = "单位审核列表，reviewStatus 不传表示待审+已审全部")
    public Object companyAuditDeclares(@RequestParam Integer shId,
                                       @RequestParam Long companyId,
                                       String keyword,
                                       Long declarationId,
                                       @RequestParam(required = false) Integer reviewStatus,
                                       @RequestParam(required = false) Integer auditedStatus,
                                       @RequestParam(defaultValue = "1") Integer pageNum,
                                       @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseUtil.ok(projectDeclarationService.companyAuditDeclares(shId, companyId, keyword, declarationId, reviewStatus, auditedStatus, pageNum, pageSize));
    }

    @PostMapping("exportCompanyAuditDeclares")
    @Operation(summary = "导出单位审核列表表单信息，含申报表附件（异步任务）")
    public Object exportCompanyAuditDeclares(@RequestBody CompanyAuditExportDto dto, HttpServletRequest request) {
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        String exportTitle = dto.getExportTitle();
        if (StrUtil.isBlank(exportTitle) && dto.getDeclarationId() != null) {
            XhyProjectDeclarationBo declaration = projectDeclarationService.getDetail(dto.getDeclarationId());
            if (declaration != null) {
                exportTitle = declaration.getTitle() + "-单位审核导出";
            }
        }
        if (StrUtil.isBlank(exportTitle)) {
            exportTitle = TaskTypeEnum.DECLARE_COMPANY_AUDIT_EXPORT.getTypeName();
        }
        exportTaskService.addExportTask(dto.getShId(), TaskTypeEnum.DECLARE_COMPANY_AUDIT_EXPORT, exportTitle,
                JsonUtils.objectToJson(dto), principal);
        return ResponseUtil.ok();
    }

    @GetMapping("expertAcceptance")
    @Operation(summary="获取专家需知formId，如果返回0说明无需填写")
    public Object expertAcceptance(@RequestParam Long declareId, @RequestParam Long userId) {
        return ResponseUtil.ok(projectDeclarationService.getExpertAcceptance(declareId, userId));
    }

    @PostMapping("expertAcceptanceCommit")
    @Operation(summary="提交专家需知表单")
    public Object expertAcceptanceCommit(@RequestBody @Validated XhyProjectExpertAcceptanceBo expertAcceptanceBo) {
        projectDeclarationService.expertAcceptanceCommit(expertAcceptanceBo);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteDraft")
    @Operation(summary = "删除申报记录")
    public Object deleteRecord(@RequestParam Integer shId, @RequestParam Long recordId) {
        projectDeclarationService.deleteDraft(shId, recordId);
        return ResponseUtil.ok();
    }

    @GetMapping("checkDeclarerDistinct")
    @Operation(summary = "校验申报人员是否重复（手机号/身份证）", parameters = {
            @Parameter(name = "declareId", description = "申报id"),
            @Parameter(name = "mobile", description = "要校验的手机号"),
            @Parameter(name = "idCard", description = "要校验的身份证号")
    })
    public ApiResult<Boolean> checkDeclarerDistinct(@RequestParam Long declareId, @RequestParam(required = false) String mobile,
                                                    @RequestParam(required = false) String idCard) {
        if(declareId == null || (StrUtil.isBlank(mobile) && StrUtil.isBlank(idCard))) {
            return ApiResult.ok(true);
        }
        return ApiResult.ok(projectDeclarationService.checkDeclarerDistinct(declareId, mobile, idCard));
    }

    @GetMapping("/getUploadApplyProcess")
    @Operation(summary = "获取流程中的申报表数据", parameters = {
            @Parameter(name = "recordId", description = "申报记录id")
    })
    public ApiResult<List<ProcessLogBo>> getUploadApplyProcess(@RequestParam Long recordId,
            @RequestParam(required = false) Long roundId, @LoginInfo XhyPrincipal principal) {
        if (roundId != null) {
            return ApiResult.ok(nodeDocumentService.getExpertApplyForms(principal.getShId(), principal.getUserId(),
                    recordId, roundId));
        }
        return ApiResult.ok(projectDeclarationService.getUploadApplyProcess(recordId));
    }

    @GetMapping("/getInquiryProcess")
    @Operation(summary = "获取流程中的问询节点数据", parameters = {
            @Parameter(name = "recordId", description = "申报记录id")
    })
    public ApiResult<List<InquiryNodeDto>> getInquiryProcess(@RequestParam Long recordId) {
        return ApiResult.ok(projectDeclarationService.getInquiryProcess(recordId));
    }

    @PostMapping("/setDeclareResult")
    @Operation(summary = "设置评审结果", parameters = {
            @Parameter(name = "recordIds", description = "评审记录id集合"),
            @Parameter(name = "typeId", description = "评审结果类型id"),
            @Parameter(name = "nodeId", description = "关联的节点id 为空则设置全局的评审结果")
    })
    public ApiResult<Boolean> setDeclareResult(@RequestParam List<Long> recordIds, @RequestParam Long typeId,
                                               @RequestParam(required = false) Long nodeId) {
        return ApiResult.ok(projectDeclarationService.setDeclareResult(recordIds, typeId, nodeId));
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

}
