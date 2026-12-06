package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.MemberSupplementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("admin/memberSupplement")
@Tag(name = "会员信息补录审核")
public class AdminMemberSupplementController {

    @Resource
    private MemberSupplementService memberSupplementService;

    @GetMapping("/list")
    @Operation(summary = "会员信息补录审核列表")
    public Object list(@RequestShId Integer shId,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size,
                       Integer auditStatus) {
        return ResponseUtil.ok(memberSupplementService.memberSupplementList(shId, page, size, auditStatus));
    }

    @GetMapping("/detail")
    @Operation(summary = "会员信息补录详情")
    public Object detail(@RequestShId Integer shId, @RequestParam Long id) {
        return ResponseUtil.ok(memberSupplementService.memberSupplementDetail(shId, id));
    }

    @PostMapping("/audit")
    @Operation(summary = "会员信息补录审核")
    public Object audit(@RequestShId Integer shId,
                        @RequestParam Long id,
                        @RequestParam Integer auditStatus,
                        @RequestParam(required = false) String reason,
                        @RequestUser Long auditUserId) {
        memberSupplementService.memberSupplementAudit(shId, id, auditStatus, auditUserId, reason);
        return ResponseUtil.ok();
    }
}
