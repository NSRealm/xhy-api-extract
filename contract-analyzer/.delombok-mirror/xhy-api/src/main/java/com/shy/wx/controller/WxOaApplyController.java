package com.shy.wx.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.xhyOaApply;
import com.shy.db.entity.XhyProcessLog;
import com.shy.db.service.OaApplyService;
import com.shy.db.service.ProcessService;
import com.shy.db.vo.ProcessFormSubmitVo;
import com.shy.db.vo.XhyOaApplyVo;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("${minaCp.name}/process/form")
public class WxOaApplyController {

    @Resource
    private OaApplyService oaApplyService;
    @Resource
    private ProcessService processService;

    @GetMapping("/getMyApply")
    @Operation(summary = "我的申请列表")
    public Object getMyApply(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit, @RequestParam Integer shId,
                             @RequestUser Long userId) {
        HashMap<String, Object> map = oaApplyService.getMyApply(shId, userId, page, limit);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/getMyTodo")
    @Operation(summary = "我的待办列表")
    public Object getMyTodo(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit, @RequestParam Integer shId,
                @RequestUser Long userId) {
        PageHelper.startPage(page, limit);
        List<XhyOaApplyVo> list = oaApplyService.getMyTodo(shId, userId);
        HashMap<String, Object> map = Maps.newHashMap();
        map.put("list", list);
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        return ResponseUtil.ok(map);
    }

    @GetMapping("/countMyTodo")
    @Operation(summary = "我的待办数量")
    public Object countMyTodo( @RequestParam Integer shId, @RequestUser Long userId) {
        int count = oaApplyService.countMyTodo(shId, userId);
        return ResponseUtil.ok(count);
    }

    /**
     * 查询审批记录
     */
    @GetMapping("/searchProcessLogs")
    public Object searchProcessLogs(@RequestParam Long processId, @LoginInfo XhyPrincipal principal) {
        // 协会与登录人一律取登录主体：按可见性校验后才返回全量日志
        List<XhyProcessLog> logs = processService.getMemberProcessLogs(principal.getShId(), processId, principal.getUserId());
        logs.forEach(log -> log.setFormFile(null));
        return ResponseUtil.ok(logs);
    }

    @GetMapping("/list")
    @Operation(summary = "上线的流程表单")
    public Object list(@RequestParam Integer shId,@LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(oaApplyService.getEnableTemplate(shId, principal));
    }

    @GetMapping("/applyDetail")
    @Operation(summary = "表单详情")
    public Object applyDetail(@RequestParam Long id, @LoginInfo XhyPrincipal principal) {
        // 协会与可见性一律按登录主体校验：跨租户 id 与无关会员统一报「无权访问或申请不存在」
        return ResponseUtil.ok(processService.getMemberOaApplyDetail(principal.getShId(), id, principal.getUserId()));
    }

    @PostMapping("/submit")
    @Operation(summary = "表单提交")
    @Idempotent
    public Object submit(@RequestBody @Validated ProcessFormSubmitVo processFormSubmitVo,
                         @LoginInfo XhyPrincipal principal) {
        // 发起分会只认登录身份的当前机构，不接受前端传值
        processFormSubmitVo.setApplyBranchId(
                principal == null || principal.getAdminBranch() <= 0 ? 0 : principal.getAdminBranch());
        oaApplyService.submit(processFormSubmitVo);
        return ResponseUtil.ok();
    }

    @PostMapping("/reSubmit")
    @Operation(summary = "表单重新提交")
    @Idempotent
    public Object reSubmit(@RequestBody @Validated ProcessFormSubmitVo processFormSubmitVo,
                           @LoginInfo XhyPrincipal principal) {
        // 重提不重算分会：沿用原申请的值
        oaApplyService.reSubmit(processFormSubmitVo);
        return ResponseUtil.ok();
    }

    @PostMapping("/cancel")
    @Operation(summary = "表单撤销")
    public Object cancel(@RequestParam Long formApplyId, @RequestUser Long userId) {
        oaApplyService.cancel(formApplyId, userId);
        return ResponseUtil.ok();
    }

    @PostMapping("/audit")
    @Operation(summary = "流程审批")
    @Idempotent
    public Object audit(@RequestBody @Validated ProcessAuditDto processAuditDto,
                        @LoginInfo XhyPrincipal principal) {
        // 操作人/协会一律取登录身份：不信任客户端传来的 userId（可被伪造成他人或 -1 免检）
        processAuditDto.setShId(principal.getShId());
        processAuditDto.setUserId(principal.getUserId());
        processService.audit(processAuditDto);
        return ResponseUtil.ok();
    }

}
