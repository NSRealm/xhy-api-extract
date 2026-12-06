package com.shy.admin.controller;

import com.shy.admin.aop.AdminPerm;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkOrganization;
import com.shy.db.entity.XhyBranchProgress;
import com.shy.db.entity.XhyOrgSession;
import com.shy.db.service.OrganizationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author PC
 */
@RestController
@RequestMapping("/admin/organization")
@Tag(name = "组织架构管理")
public class AdminOrganizationController {

    @Resource
    private OrganizationService organizationService;

    @GetMapping("sessions")
    @Operation(summary = "组织架构届数设置")
    public Object sessions(@RequestShId Integer shId, @RequestParam Integer branchId) {
        List<XhyOrgSession> sessions = organizationService.getSessions(shId, branchId);
        return ResponseUtil.ok(sessions);
    }

    @PostMapping("addSession")
    @Operation(summary = "增加届数")
    public Object addSession(@RequestShId Integer shId,
                             @RequestBody @Validated(XhyOrgSession.AddSessionGroup.class) XhyOrgSession session) {
        session.setShId(shId);
        organizationService.addSession(session, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateSession")
    @Operation(summary = "修改届数")
    public Object updateSession(@RequestShId Integer shId,
                                @RequestBody @Validated(XhyOrgSession.UpdateSessionGroup.class) XhyOrgSession session) {
        session.setShId(shId);
        organizationService.updateSession(session, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("sessionMembers")
    @Operation(summary = "历届成员列表")
    public Object sessionMembers(@RequestShId Integer shId, @RequestParam Long sessionId, @RequestParam(defaultValue = "0") Integer orgId,
                                 @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> map = organizationService.sessionMembers(shId, sessionId, orgId, page, size);
        return ResponseUtil.ok(map);
    }

    @PostMapping("importSessionMembers")
    @Operation(summary = "导入历届成员")
    public Object importSessionMembers(@RequestShId Integer shId, @RequestParam Long sessionId,
                                      @RequestPart("file") MultipartFile file) {
        organizationService.importSessionMembers(shId, sessionId, file);
        return ResponseUtil.ok();
    }

    @GetMapping("/detail")
    @Operation(summary = "组织架构详情")
    public Object getDetail(@RequestShId Integer shId,@RequestParam Integer orgId) {
        Map<String, Object> map = organizationService.getOne(shId, orgId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("branchList")
    @Operation(summary = "分支机构列表")
    public Object branchList(@RequestShId Integer shId, Integer branchType, @RequestParam String keyword,
                             @RequestParam Integer page, @RequestParam Integer size,
                             @RequestParam(defaultValue = "false") Boolean onlyWithCurrentSessionMembers) {
        Map<String, Object> map = organizationService.branchList(shId, branchType, keyword, page, size, onlyWithCurrentSessionMembers);
        return ResponseUtil.ok(map);
    }

    @GetMapping("branchProgress")
    @Operation(summary = "分支机构历程")
    public Object branchProgress(@RequestShId Integer shId, @RequestParam Integer branchId, @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> map = organizationService.branchProgress(shId, branchId, page, size);
        return ResponseUtil.ok(map);
    }

    @PostMapping("addBranchProgress")
    @Operation(summary = "添加历程")
    public Object addBranchProgress(@RequestShId Integer shId,
                                    @RequestBody @Validated(XhyBranchProgress.AddBranchProgressGroup.class) XhyBranchProgress branchProgress) {
        branchProgress.setShId(shId);
        organizationService.addBranchProgress(branchProgress, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateBranchProgress")
    @Operation(summary = "编辑历程")
    public Object updateBranchProgress(@RequestShId Integer shId,
                                       @RequestBody @Validated(XhyBranchProgress.UpdateBranchProgressGroup.class) XhyBranchProgress branchProgress) {
        branchProgress.setShId(shId);
        organizationService.updateBranchProgress(branchProgress, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteBranchProgress")
    @Operation(summary = "删除历程")
    public Object deleteBranchProgress(@RequestParam Long progressId, @RequestShId Integer shId) {
        organizationService.deleteBranchProgress(progressId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("changeSession")
    @Operation(summary = "发起换届",parameters = {
            @Parameter(name = "sessionId",description = "所选届数的id")
    })
    public Object changeSession(@RequestShId Integer shId, @RequestParam Long sessionId) {
        organizationService.changeSession(shId, sessionId);
        return ResponseUtil.ok();
    }

    @PostMapping("setCurrentSession")
    @Operation(summary = "设置当前届", parameters = {
            @Parameter(name = "sessionId", description = "要设置为当前届的届次id")
    })
    public Object setCurrentSession(@RequestShId Integer shId, @RequestParam Long sessionId) {
        organizationService.setCurrentSession(shId, sessionId);
        return ResponseUtil.ok();
    }

    @GetMapping("branchInfo")
    @Operation(summary = "分支机构信息（含换届状态）")
    public Object branchInfo(@RequestShId Integer shId, @RequestParam Integer branchId) {
        return ResponseUtil.ok(organizationService.getBranch(shId, branchId));
    }

    @PostMapping("prepareChangeover")
    @Operation(summary = "准备换届")
    public Object prepareChangeover(@RequestShId Integer shId, @RequestParam Integer branchId) {
        organizationService.prepareChangeover(shId, branchId);
        return ResponseUtil.ok();
    }

    @PostMapping("cancelChangeover")
    @Operation(summary = "取消换届")
    public Object cancelChangeover(@RequestShId Integer shId, @RequestParam Integer branchId) {
        organizationService.cancelChangeover(shId, branchId);
        return ResponseUtil.ok();
    }

    @PostMapping("completeChangeover")
    @Operation(summary = "一键换届")
    public Object completeChangeover(@RequestShId Integer shId, @RequestParam Integer branchId,
                                     @RequestParam Long nextSessionId) {
        organizationService.completeChangeover(shId, branchId, nextSessionId);
        return ResponseUtil.ok();
    }

    @GetMapping("/list")
    @Operation(summary = "组织架构列表", parameters = {
            @Parameter(name = "needCount", description = "是否需要统计每个组织架构的人数")
    })
    public Object getList(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId, Integer jobType,
                          @RequestParam(defaultValue = "false") Boolean needCount) {
        List<TkOrganization> list = organizationService.getList(shId, branchId, jobType, needCount);
        return ResponseUtil.ok(list);
    }

    @PostMapping("/add")
    @AdminPerm("orgSetting.edit")
    @Operation(summary = "创建组织架构")
    public Object add(@RequestShId Integer shId, @RequestBody TkOrganization organization) {
        organization.setShId(shId);
        organizationService.add(organization, shId);
        return ResponseUtil.ok();
    }


    @PostMapping("/{id}/delete")
    @Operation(summary = "删除组织架构")
    public Object delete(@PathVariable(value = "id") Integer id, @RequestShId Integer shId) {
        organizationService.delete(id, shId);
        return ResponseUtil.ok();
    }


    @PostMapping("update")
    @AdminPerm("orgSetting.edit")
    @Operation(summary = "编辑组织架构")
    public Object update(@RequestShId Integer shId, @RequestBody TkOrganization organization) {
        organization.setShId(shId);
        organizationService.updateNew(organization, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/move")
    @Operation(summary = "调整排序")
    public Object moveUp(@RequestParam Integer id, @RequestParam Integer sortOrder, @RequestShId Integer shId) {
        organizationService.move(id, sortOrder, shId);
        return ResponseUtil.ok();
    }


}
