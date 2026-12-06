package com.shy.mms.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.MemberSupplementCommitDto;
import com.shy.db.service.MemberSupplementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/mms/memberSupplement")
@Tag(name = "MMS会员信息补录")
public class MmsMemberSupplementController {

    @Resource
    private MemberSupplementService memberSupplementService;

    @GetMapping("/pageFields")
    @Operation(summary = "单位会员信息补录表单（单位/代表人/联络人，空表）")
    public Object pageFields(@RequestParam Integer shId) {
        return ResponseUtil.ok(memberSupplementService.getCompanySupplementApplyPageFields(shId));
    }

    @PostMapping("/commit")
    @Operation(summary = "会员信息补录提交")
    @Idempotent
    public Object commit(@RequestBody @Validated MemberSupplementCommitDto dto, @RequestUser Long myUserId) {
        Long supplementId = memberSupplementService.supplementCommit(dto, myUserId);
        return ResponseUtil.ok(supplementId);
    }

    @PostMapping("/getApplyDoc")
    @Operation(summary = "下载会员信息补录申请表（已入库会员资料+页面正在填写的内容）")
    public Object getApplyDoc(@RequestBody @Validated MemberSupplementCommitDto dto, @RequestUser Long myUserId) {
        return ResponseUtil.ok(memberSupplementService.genCompanySupplementApplyDoc(dto, myUserId));
    }
}
