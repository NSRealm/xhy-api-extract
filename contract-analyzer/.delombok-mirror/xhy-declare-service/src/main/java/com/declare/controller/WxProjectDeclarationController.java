package com.declare.controller;

import com.declare.entity.bo.XhyProjectDeclarationBo;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.entity.bo.XhyProjectDeclareAuditRoleBo;
import com.declare.service.ProjectDeclareAuditRoleService;
import com.declare.entity.dto.RecordSearchDto;
import com.declare.service.ProjectDeclarationService;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormPageBo;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 项目申报小程序端api
 * @createTime 2022年12月26日 15:30:00
 */
@RestController
@RequestMapping("${minaCp.name}/wx/declaration")
@Tag(name= "项目申报小程序端api")
public class WxProjectDeclarationController {

    @Autowired
    private ProjectDeclarationService projectDeclarationService;
    @Autowired
    private ProjectDeclareAuditRoleService projectDeclareAuditRoleService;

    @GetMapping("list")
    @Operation(summary = "项目申报列表")
    public Object declarationList(@RequestParam Integer shId, String title, @RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "true") Boolean isMember,
                                  HttpServletRequest request) {
        return ResponseUtil.ok(projectDeclarationService.getList(shId, title, true, page, size, false, isMember, null, request));
    }

    @GetMapping("/detail")
    @Operation(summary = "项目申报详情")
    public Object declarationDetail(@RequestParam Long id, @RequestUser(false) Long userId) {
        XhyProjectDeclarationBo declaration = projectDeclarationService.getDetail(id);
        Map<String, Object> map = new HashMap<>();
        map.put("declaration", declaration);
        // 详情页底部按钮取决于「当前登录人最近一次申报记录」：没有记录（含未登录 userId=0）时前端按立即申报展示；
        // shId 取申报活动自身归属，避免信任客户端传入的租户
        if (declaration != null && declaration.getShId() != null && userId != null && userId > 0L) {
            map.put("record", projectDeclarationService.getLatestUserRecord(declaration.getShId(), id, userId));
        }
        return ResponseUtil.ok(map);
    }

    @GetMapping("/auditRole/list")
    @Operation(summary = "评审角色权限列表")
    public Object auditRoleList(@RequestParam Integer shId, @RequestParam Long declarationId) {
        List<XhyProjectDeclareAuditRoleBo> list = projectDeclareAuditRoleService.listByDeclarationId(shId, declarationId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/recordList")
    @Operation(summary = "wx查看用户的某个项目申报的申报记录")
    public Object recordList(RecordSearchDto recordSearchDto, @RequestShId Integer shId, @RequestUser(false) Long userId) {
        // 登录态下租户与申报人一律取自认证上下文，忽略客户端同名入参，避免跨租户、跨用户读取记录；
        // 匿名访问（未带登录态的老版本小程序）保持原有入参，兼容存量调用
        if (userId != null && userId > 0L) {
            recordSearchDto.setShId(shId);
            recordSearchDto.setUserId(userId);
        }
        return ResponseUtil.ok(projectDeclarationService.getRecordPage(recordSearchDto));
    }

    @GetMapping("/recordDetail")
    @Operation(summary = "wx用户查看申报记录")
    public Object declareRecordDetail( @RequestParam Long recordId) {
        return ResponseUtil.ok(projectDeclarationService.declareRecordDetail(recordId));
    }

    @GetMapping("/getDeclareId")
    @Operation(summary = "根据recordId查询declareId")
    public Object getDeclareId( @RequestParam Long recordId) {
        return ResponseUtil.ok(projectDeclarationService.getDeclareId(recordId));
    }

    @PostMapping("/revoke")
    @Operation(summary = "撤回申报信息")
    public Object revoke(@RequestParam Integer shId, @RequestParam Long recordId,@RequestUser Long userId) {
        projectDeclarationService.revoke(shId, recordId, userId);
        return ResponseUtil.ok();
    }

    @PostMapping("/commitDraft")
    @Operation(summary = "提交申报信息草稿")
    @Idempotent
    public Object commitDraft(@RequestBody @Validated XhyProjectDeclareRecordBo record) {
        return ResponseUtil.ok(projectDeclarationService.commitDraft(record));
    }

    @PostMapping("/getApplyDoc")
    @Operation(summary = "获取填充后的申请表")
    @Idempotent(ttlSeconds = 600)
    public Object getApplyDoc(@RequestUser Long userId, @RequestBody List<FormPageBo> formPages, @RequestParam Long declareId, @RequestParam Long templateId, Long projectTypeId) {
        return ResponseUtil.ok(projectDeclarationService.getApplyDoc(declareId, formPages, templateId, projectTypeId));
    }

    @PostMapping("/commit")
    @Operation(summary = "提交申报信息")
    @Idempotent
    public Object commitDeclaration(@RequestBody @Validated XhyProjectDeclareRecordBo record, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(projectDeclarationService.commitRecord(record, principal));
    }

    /**
     * mms 获取分配给该用户专家身份的项目申报记录
     */
    @GetMapping("getExpertRecords")
    @Operation(summary="获取分配给该用户专家身份的项目申报记录")
    public Object getExpertRecords( @RequestParam Integer shId,
                                    @RequestUser Long userId,
                                    @RequestParam Long declarationId,
                                    String title,
                                    Integer reviewStatus,
                                    @RequestParam(defaultValue = "1") Integer pageNum,
                                    @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseUtil.ok(projectDeclarationService.getExpertRecords(shId, userId, pageNum, pageSize, title, declarationId, reviewStatus, null));
    }

    @GetMapping("getExpertDeclares")
    @Operation(summary="获取分配给专家的项目申报")
    public Object getExpertDeclares( @RequestParam Integer shId,
                                     @RequestUser Long userId,
                                     String title,
                                     Integer reviewStatus,
                                     @RequestParam(defaultValue = "1") Integer pageNum,
                                     @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseUtil.fail(-1, "小程序暂不支持该功能，请前往pc端处理");
    }

    @PostMapping("deleteDraft")
    @Operation(summary = "删除申报记录")
    public Object deleteRecord(@RequestParam Integer shId, @RequestParam Long recordId) {
        projectDeclarationService.deleteDraft(shId, recordId);
        return ResponseUtil.ok();
    }
}
