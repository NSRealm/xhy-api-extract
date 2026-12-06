package com.shy.mms.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.annotation.RequestUser;
import com.shy.common.bo.FormBo;
import com.shy.common.util.TokenUtils;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.dto.ProcessBatchAuditDto;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyProcessTemplate;
import com.shy.db.entity.XhyProcessLog;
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
 * @Description mms端api
 * @createTime 2024年01月22日 10:40:00
 */
@RestController
@RequestMapping("/mms/process")
public class MmsProcessController {
    @Resource

    private ProcessService processService;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private TaskService taskService;

    @GetMapping("/countMyTodoNew")
    @Operation(summary = "我的待办数量")
    public Object countMyTodo( @RequestParam Integer shId, @RequestUser Long userId) {
        int count = processService.countMyTodo(shId, userId, false);
        return ResponseUtil.ok(count);
    }

    @GetMapping("/countMyTask")
    @Operation(summary = "我的任务数量（待处理）")
    public Object countMyTask(@RequestParam Integer shId, @RequestUser Long userId) {
        return ResponseUtil.ok(taskService.countMyTask(shId, userId, true));
    }

    @GetMapping("/getMyTodoNew")
    @Operation(summary = "我的待办列表", parameters = {
            @Parameter(name = "page", description = "页码"),
            @Parameter(name = "limit", description = "每页数量"),
            @Parameter(name = "shId", description = "商会ID"),
            @Parameter(name = "userId", description = "用户ID"),
            @Parameter(name = "processType", description = "流程类型"),
            @Parameter(name = "applyUserCompany", description = "单位名称"),
            @Parameter(name = "applySubject", description = "申请事项"),
            @Parameter(name = "remark", description = "审批意见"),
            @Parameter(name = "applyUserName", description = "申请人"),
            @Parameter(name = "applyUserMobile", description = "申请人手机号")
    })
    public Object getMyTodo(@RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "10") Integer limit,
                            @RequestParam Integer shId,
                            @RequestUser Long userId,
                            Integer processType,
                            String applyUserCompany,
                            String applySubject,
                            String remark,
                            String applyUserName,
                            String applyUserMobile) {
        return ResponseUtil.ok(processService.getMyTodo(shId, userId, page, limit, processType, false,
                applyUserCompany, applySubject, remark, applyUserName, applyUserMobile));
    }

    @GetMapping("/getMyDeal")
    @Operation(summary = "我处理过的")
    public Object getMyDeal(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit, @RequestParam Integer shId,
                            @RequestUser Long userId,Integer processType) {
        return ResponseUtil.ok(processService.getMyDeal(shId, userId, page , limit, processType,
                null, null, null, null, null));
    }

    @GetMapping("/myTaskList")
    @Operation(summary = "我的任务列表")
    public Object myTaskList(@RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer limit,
                             @RequestParam Integer shId,
                             @RequestUser Long userId,
                             Integer executeStatus,
                             String taskType) {
        return ResponseUtil.ok(taskService.myTaskList(shId, userId, executeStatus, taskType, true, page, limit));
    }

    @PostMapping("/rollback")
    @Operation(summary = "流程回退")
    public Object rollback(@RequestUser Long userId, @RequestParam Long processId) {
        processService.processRollback(userId, processId);
        return ResponseUtil.ok();
    }

    @PostMapping("/audit")
    @Operation(summary = "流程审批")
    @Idempotent
    public Object audit(@RequestBody @Validated ProcessAuditDto processAuditDto, @LoginInfo XhyPrincipal principal) {
        // 有无附件均使用真实登录身份，避免客户端传入其他审核人或自动审核身份。
        processAuditDto.setShId(principal.getShId());
        processAuditDto.setUserId(principal.getUserId());
        processService.audit(processAuditDto);
        return ResponseUtil.ok();
    }

    @PostMapping("/batchAudit")
    @Operation(summary = "流程批量审批")
    @Idempotent
    public Object batchAudit(@RequestBody @Validated ProcessBatchAuditDto processAuditDto,
                             @LoginInfo XhyPrincipal principal) {
        // 与单条审批一致：操作人/协会一律取登录身份，不信任客户端传来的 userId
        processAuditDto.setShId(principal.getShId());
        processAuditDto.setUserId(principal.getUserId());
        processService.batchAudit(processAuditDto);
        return ResponseUtil.ok();
    }

    @GetMapping("/groupDetail")
    @Operation(summary = "流程组详情")
    public Object groupDetail(@RequestParam Long id) {
        return ResponseUtil.ok(processTemplateService.groupDetail(id));
    }

    /**
     * 查询审批记录
     */
    @GetMapping("/searchProcessLogs")
    public Object searchProcessLogs(@RequestParam Integer shId,@RequestParam Long processId, Long userId) {
        List<XhyProcessLog> logs = processService.findByProcessId(shId, processId, userId);
        logs.forEach(log -> log.setFormFile(null));
        return ResponseUtil.ok(logs);
    }

    @GetMapping("/getCurNodeFormId")
    public Object getCurNodeFormId(@RequestParam Integer shId, @RequestParam Long processId){
        return ResponseUtil.ok(processService.getCurNodeFormId(shId, processId));
    }

    @GetMapping("/getNodesByTemplateId")
    @Operation(summary = "流程模版节点")
    public Object getNodesByTemplateId(@RequestParam Integer shId, @RequestParam Integer templateId, @RequestParam(name = "nodeType",required = false)List<String> nodeType) {
        List<ProcessNodeBo> list = processTemplateService.getNodesByTemplateId(shId, templateId, nodeType);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/getFirstNode")
    @Operation(summary = "获取开始节点之后的第一个节点")
    public Object getFirstNode(@RequestParam Integer shId, @RequestParam Integer processTemplateId) {
        return ResponseUtil.ok(processTemplateService.getFirstNode(shId, processTemplateId));
    }

    @GetMapping("/getProcessNodes")
    @Operation(summary = "查看流程进度")
    public Object getProcessNodes(@RequestParam Long processId) {
        return ResponseUtil.ok(processService.getProcessNodes(processId));
    }

    /**
     * 流程模板详情（主要用于获取 showProcess 等配置）
     */
    @GetMapping("/templateDetail")
    @Operation(summary = "流程模板详情", parameters = {
            @Parameter(name = "shId", description = "协会ID"),
            @Parameter(name = "templateId", description = "流程模板ID")
    })
    public Object templateDetail(@RequestParam Integer shId, @RequestParam Integer templateId) {
        XhyProcessTemplate template = processTemplateService.getById(templateId);
        if (template == null || !template.getShId().equals(shId)) {
            return ResponseUtil.fail(-1, "流程模板不存在");
        }
        return ResponseUtil.ok(template);
    }
}
