package com.shy.admin.controller;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.JudgeMemberNoDto;
import com.shy.db.service.MemberNoGenerateService;
import com.shy.db.service.MemberNoService;
import com.shy.db.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/admin/memberNo/")
@RestController
@Tag(name = "会员编号管理")
public class AdminMemberNoController {

    @Autowired
    private MemberNoService memberNoService;
    @Autowired
    private MemberNoGenerateService memberNoGenerateService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private MemberService memberService;

    @PostMapping("judgeMemberNo")
    @Operation(summary = "校验会员编号")
    public Object judgeMemberNo(@RequestBody JudgeMemberNoDto judgeMemberNoDto) {
        memberService.judgeMemberNoWithMemberId(judgeMemberNoDto.getShId(), judgeMemberNoDto.getMemberNo(),
                judgeMemberNoDto.getMemberId(), judgeMemberNoDto.getBranchId());
        return ResponseUtil.ok();
    }

    @PostMapping("batchGenMemberNo")
    @Operation(summary = "批量生成会员编号")
    public Object batchGenMemberNo(@RequestShId Integer shId, @RequestParam(required = false) List<Long> memberIds) {
        String lockKey = "batchGenMemberNo:" + shId;
        if (redisUtil.tryLock(lockKey, 5 * 60 * 1000)) {
            memberService.batchGenMemberNo(shId, memberIds, lockKey);
        } else {
            throw new ValidateException("编号生成中，请不要重复操作！");
        }
        return ResponseUtil.ok();
    }

    @PostMapping("getCurrentMemberNo")
    @Operation(summary = "获取自动生成的编号")
    public Object getCurrentMemberNo(@RequestBody JudgeMemberNoDto memberNoDto) {
        if (memberNoDto.getJobIds() == null || memberNoDto.getJobIds().isEmpty()) {
            return ResponseUtil.ok();
        }
        String currentNo = memberNoGenerateService.genMemberNo(memberNoDto.getShId(), memberNoDto.getMemberType(),
                memberNoDto.getJobIds(), null, memberNoDto.getMemberId());

        return ResponseUtil.ok(currentNo);
    }

    @GetMapping("getPrimaryNo")
    @Operation(summary = "获取当前会员在总会的会员编号")
    public Object getPrimaryNo(@RequestShId Integer shId, String keyword, Integer memberType) {
        String primaryNo = memberNoService.getPrimaryNo(shId, keyword, memberType);
        return ResponseUtil.ok(primaryNo);
    }
}
