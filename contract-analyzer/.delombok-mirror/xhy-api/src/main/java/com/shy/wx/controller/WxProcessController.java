package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.ProcessService;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zhaoli
 * @Description wx端api
 * @createTime 2024年01月22日 10:40:00
 */
@RestController
@RequestMapping("${minaCp.name}/wx/process")
public class WxProcessController {

    @Resource
    private ProcessService processService;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private TaskService taskService;

    @PostMapping("/audit")
    @Operation(summary = "流程审批")
    @Idempotent
    public Object audit(@RequestBody @Validated ProcessAuditDto processAuditDto, @RequestUser Long userId) {
        // 操作人一律取登录身份：不再信任客户端传来的 userId（可被伪造成他人或 -1 免检）
        processAuditDto.setUserId(userId);
        processService.audit(processAuditDto);
        return ResponseUtil.ok();
    }

    @GetMapping("/getMyTodoNew")
    @Operation(summary = "我的待办列表", parameters = {
            @Parameter(name = "page", description = "页码"),
            @Parameter(name = "limit", description = "每页数量"),
            @Parameter(name = "processType", description = "流程类型（不传即跨类型搜索）"),
            @Parameter(name = "applyUserCompany", description = "单位名称"),
            @Parameter(name = "applySubject", description = "申请事项（按显示标题搜索）"),
            @Parameter(name = "remark", description = "审批意见"),
            @Parameter(name = "applyUserName", description = "申请人"),
            @Parameter(name = "applyUserMobile", description = "申请人手机号")
    })
    public Object getMyTodo(@RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "10") Integer limit,
                            @RequestUser Long userId,
                            @LoginInfo XhyPrincipal principal,
                            Integer processType,
                            String applyUserCompany,
                            String applySubject,
                            String remark,
                            String applyUserName,
                            String applyUserMobile) {
        // 协会一律取登录主体：客户端传的 shId 不再参与查询
        return ResponseUtil.ok(processService.getMyTodo(principal.getShId(), userId, page , limit, processType, false,
                applyUserCompany, applySubject, remark, applyUserName, applyUserMobile));
    }

    @GetMapping("/getMyDeal")
    @Operation(summary = "我处理过的")
    public Object getMyDeal(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit,
            @RequestUser Long userId, @LoginInfo XhyPrincipal principal,
            Integer processType, String applySubject) {
        return ResponseUtil.ok(processService.getMyDeal(principal.getShId(), userId, page , limit, processType,
                null, applySubject, null, null, null));
    }

    @GetMapping("/getMyCc")
    @Operation(summary = "抄送给我的")
    public Object getMyCc(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit,
            @RequestUser Long userId, @LoginInfo XhyPrincipal principal, String applySubject) {
        return ResponseUtil.ok(processService.getMyCc(principal.getShId(), userId, page , limit, applySubject));
    }

    @GetMapping("/countMyTodoNew")
    @Operation(summary = "我的待办数量")
    public Object countMyTodo( @RequestParam Integer shId, @RequestUser(false) Long userId) {
        int count = processService.countMyTodo(shId, userId, false);
        return ResponseUtil.ok(count);
    }

    @GetMapping("/countMyTask")
    @Operation(summary = "我的任务数量（待处理）")
    public Object countMyTask(@RequestParam Integer shId, @RequestUser Long userId,
                              @RequestParam(defaultValue = "false") Boolean supportProjectDifferenceElection) {
        return ResponseUtil.ok(taskService.countMyTask(shId, userId, supportProjectDifferenceElection));
    }

    @GetMapping("/myTaskList")
    @Operation(summary = "我的任务列表")
    public Object myTaskList(@RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer limit,
                             @RequestParam Integer shId,
                             @RequestUser Long userId,
                             Integer executeStatus,
                             String taskType,
                             @RequestParam(defaultValue = "false") Boolean supportProjectDifferenceElection) {
        return ResponseUtil.ok(taskService.myTaskList(shId, userId, executeStatus, taskType,
                supportProjectDifferenceElection, page, limit));
    }

    @GetMapping("/getMyApplyNew")
    @Operation(summary = "我的申请列表")
    public Object getMyApply(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit,
                             @RequestUser Long userId, @LoginInfo XhyPrincipal principal, String applySubject) {
        // 申请人一律取登录主体：不再信任请求里的 myUserId
        return ResponseUtil.ok(processService.getMyApply(principal.getShId(), userId, page , limit, applySubject));
    }

    @GetMapping("/getProcessNodes")
    @Operation(summary = "查看流程进度")
    public Object getProcessNodes(@RequestParam Long processId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(processService.getMemberProcessNodes(principal.getShId(), processId, principal.getUserId()));
    }

    @GetMapping("/exportProcessLog2Doc")
    @Operation(summary = "导出审批文件（仅 OA 流程）")
    public Object exportProcessLog2Doc(@RequestParam Long processId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(processService.exportMemberProcessDoc(principal.getShId(), processId, principal.getUserId()));
    }

    @GetMapping("/getCurNodeFormId")
    public Object getCurNodeFormId(@RequestParam Integer shId, @RequestParam Long processId){
        return ResponseUtil.ok(processService.getCurNodeFormId(shId, processId));
    }

    @GetMapping("/getFirstNode")
    @Operation(summary = "获取开始节点之后的第一个节点")
    public Object getFirstNode(@RequestParam Integer shId, @RequestParam Integer processTemplateId) {
        return ResponseUtil.ok(processTemplateService.getFirstNode(shId, processTemplateId));
    }

    @GetMapping("/getNodesByTemplateId")
    @Operation(summary = "按模板ID获取流程节点列表（含单位审核节点解析单位组用）")
    public Object getNodesByTemplateId(@RequestParam Integer shId, @RequestParam Integer templateId,
            @RequestParam(name = "nodeType", required = false) List<String> nodeType) {
        return ResponseUtil.ok(processTemplateService.getNodesByTemplateId(shId, templateId, nodeType));
    }

    @GetMapping("/groupDetail")
    @Operation(summary = "流程组详情")
    public Object groupDetail(@RequestParam Long id) {
        return ResponseUtil.ok(processTemplateService.groupDetail(id));
    }
}
