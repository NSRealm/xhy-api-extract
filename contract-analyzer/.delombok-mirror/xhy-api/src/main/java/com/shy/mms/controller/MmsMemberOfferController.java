package com.shy.mms.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TKJob;
import com.shy.db.service.MemberOfferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * MMS端任职相关API
 */
@RestController
@RequestMapping("/mms/memberOffer")
@Tag(name = "MMS会员任职api")
public class MmsMemberOfferController {

    @Resource
    private MemberOfferService memberOfferService;

    @GetMapping("/applyJobList")
    @Operation(summary = "申请职务列表")
    public Object applyJobList(@RequestParam Integer shId, Long memberId, @RequestParam Integer branchId, Integer jobId) {
        List<TKJob> applyJobList = memberOfferService.getApplyJobList(shId, memberId, jobId, branchId);
        return ResponseUtil.ok(applyJobList);
    }
}
