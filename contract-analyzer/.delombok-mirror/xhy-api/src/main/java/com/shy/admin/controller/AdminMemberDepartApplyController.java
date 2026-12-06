package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.MemberDepartApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/admin/memberDepartApply")
@Tag(name = "退会申请管理api")
public class AdminMemberDepartApplyController {

    @Resource
    private MemberDepartApplyService memberDepartApplyService;

    @GetMapping("/detail")
    @Operation(summary = "退会申请详情")
    public Object detail(@RequestShId Integer shId, @RequestParam Integer applyId) {
        return ResponseUtil.ok(memberDepartApplyService.detail(shId, applyId, null, false));
    }

    @GetMapping("/exportWord")
    @Operation(summary = "导出退会申请Word")
    public Object exportWord(@RequestShId Integer shId, @RequestParam Integer applyId) {
        return ResponseUtil.ok(memberDepartApplyService.exportWord(shId, applyId, null, false));
    }
}
