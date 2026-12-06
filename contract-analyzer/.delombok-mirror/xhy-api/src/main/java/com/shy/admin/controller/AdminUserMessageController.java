package com.shy.admin.controller;

import com.shy.admin.service.AdminUserMessageService;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

@RestController
@Validated
@RequestMapping("/admin/message")
@Tag(name = "管理员收件消息")
public class AdminUserMessageController {
    @Resource private AdminUserMessageService messageService;

    @PostMapping("/poll")
    @Operation(summary = "检查当前管理员提醒并取得消息摘要")
    public Object poll(@LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(messageService.poll(principal));
    }

    @GetMapping("/list")
    @Operation(summary = "当前管理员收件列表")
    public Object list(@LoginInfo XhyPrincipal principal, @RequestParam(defaultValue = "unread") String tab,
                       @RequestParam(defaultValue = "1") @Min(1) int page,
                       @RequestParam(defaultValue = "20") @Min(1) @Max(50) int limit) {
        return ResponseUtil.ok(messageService.list(principal, tab, page, limit));
    }

    @PostMapping("/{id}/read")
    @Operation(summary = "阅读当前管理员的一条消息")
    public Object read(@LoginInfo XhyPrincipal principal, @PathVariable @Min(1) Long id) {
        return ResponseUtil.ok(messageService.read(principal, id));
    }

    @GetMapping("/{id}/detail")
    @Operation(summary = "当前收件消息及有权处理的 OA 详情")
    public Object detail(@LoginInfo XhyPrincipal principal, @PathVariable @Min(1) Long id) {
        return ResponseUtil.ok(messageService.detail(principal, id));
    }
}
