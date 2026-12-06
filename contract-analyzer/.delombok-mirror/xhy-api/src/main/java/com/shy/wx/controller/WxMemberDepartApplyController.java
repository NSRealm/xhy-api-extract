package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.MemberDepartApplySubmitDto;
import com.shy.db.entity.TkApplyDescribe;
import com.shy.db.service.MemberDepartApplyService;
import com.shy.db.service.MemberDepartApplyTypeService;
import com.shy.db.service.UserApplyConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("${minaCp.name}/wx/memberDepartApply")
@Tag(name = "退会申请api")
public class WxMemberDepartApplyController {

    @Resource
    private MemberDepartApplyService memberDepartApplyService;
    @Resource
    private MemberDepartApplyTypeService memberDepartApplyTypeService;
    @Resource
    private UserApplyConfigService userApplyConfigService;

    @PostMapping("/submit")
    @Operation(summary = "提交退会申请")
    @Idempotent
    public Object submit(@RequestBody @Validated MemberDepartApplySubmitDto dto, @RequestUser Long applyUserId) {
        memberDepartApplyService.submit(dto, applyUserId);
        return ResponseUtil.ok();
    }

    @GetMapping("/detail")
    @Operation(summary = "退会申请详情")
    public Object detail(@RequestParam Integer shId, @RequestParam Integer applyId,
                         @RequestUser Long applyUserId) {
        return ResponseUtil.ok(memberDepartApplyService.detail(shId, applyId, applyUserId, true));
    }

    @GetMapping("/currentDetail")
    @Operation(summary = "当前进行中的退会申请详情")
    public Object currentDetail(@RequestParam Integer shId, @RequestParam Long memberId,
                                @RequestUser Long applyUserId) {
        return ResponseUtil.ok(memberDepartApplyService.currentDetail(shId, memberId, applyUserId, true));
    }

    @GetMapping("/formConfig")
    @Operation(summary = "退会申请表单配置")
    public Object formConfig(@RequestParam Integer shId, @RequestParam Long memberId) {
        return ResponseUtil.ok(memberDepartApplyTypeService.getFormConfig(shId, memberId));
    }

    @GetMapping("/homeDesc")
    @Operation(summary = "退会申请前言/结语")
    public Object homeDesc(@RequestParam Integer shId) {
        return ResponseUtil.ok(userApplyConfigService.getApplyDescribeByShId(shId, TkApplyDescribe.DESCRIBE_TYPE_DEPART));
    }

    @GetMapping("/exportWord")
    @Operation(summary = "导出退会申请Word")
    public Object exportWord(@RequestParam Integer shId, @RequestParam Integer applyId,
                             @RequestUser Long applyUserId) {
        return ResponseUtil.ok(memberDepartApplyService.exportWord(shId, applyId, applyUserId, true));
    }
}
