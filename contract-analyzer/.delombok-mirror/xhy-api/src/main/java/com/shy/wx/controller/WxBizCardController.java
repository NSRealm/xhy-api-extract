package com.shy.wx.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.BizCardService;
import com.shy.db.vo.BizCardExchangeInfo;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ExecutionException;

/**
 * @author lxl
 * @Description
 * @createTime 2023年12月13日 09:36:00
 */
@RestController
@RequestMapping("${minaCp.name}/wx/bizCard")
@Tag(name= "名片相关api")
public class WxBizCardController {

    @Autowired
    private BizCardService bizCardService;

    @PostMapping("exchangeApply")
    @Operation(summary = "申请交换名片",parameters = {
            @Parameter(name = "userId",description = "当前登录人userId"),
            @Parameter(name = "targetId",description = "申请查看的名片的userId")
    })
    public Object exchangeApply(@RequestUser Long userId, @RequestParam Long targetId, @RequestParam Integer shId) throws ExecutionException, InterruptedException {
        bizCardService.exchangeApply(userId, targetId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("exchangeAudit")
    @Operation(summary = "名片交换审核",parameters = {
            @Parameter(name = "userId",description = "当前登录人userId"),
            @Parameter(name = "auditStatus",description = "-1 拒绝 1同意"),
    })
    public Object exchangeAudit(@RequestUser Long userId,@RequestParam Long messageId,@RequestParam Integer auditStatus) throws ExecutionException, InterruptedException {
        bizCardService.exchangeAudit(userId, messageId,auditStatus);
        return ResponseUtil.ok();
    }

    @GetMapping("applyExchangeInfo")
    @Operation(summary = "名片申请交换信息")
    public Object applyExchangeInfo(@RequestParam Long messageId,@RequestParam Long userId,@RequestParam Integer messageType){
        BizCardExchangeInfo exchangeInfo = bizCardService.applyExchangeInfo(userId, messageId, messageType);
        return ResponseUtil.ok(exchangeInfo);
    }

}
