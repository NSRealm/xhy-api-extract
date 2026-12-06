package com.shy.wx.controller;



import com.shy.common.annotation.RequestUser;

import com.shy.common.util.AssertUtils;

import com.shy.common.util.ResponseUtil;

import com.shy.db.service.MemberClassHourService;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;



import javax.annotation.Resource;

import java.math.BigDecimal;

import java.util.List;

import java.util.Map;



/**

 * 小程序学时累计相关接口。

 */

@RestController

@RequestMapping("${minaCp.name}/wx/classHour")

public class WxClassHourController {



    @Resource

    private MemberClassHourService memberClassHourService;



    @GetMapping("/applyConfig")

    @Operation(summary = "学时累计证书申请配置（须同时配置学时证书模板与添加证书申请流程）")

    public Object applyConfig(@RequestParam(name = "xh_id", required = false) Integer xhId,

                              @RequestParam(required = false) Integer shId) {

        return ResponseUtil.ok(memberClassHourService.getWxApplyConfig(resolveShId(shId, xhId)));

    }



    @PostMapping("/stashApplyIds")

    @Operation(summary = "暂存本次勾选的学时 id（跳转证书申请前调用）")

    public Object stashApplyIds(@RequestParam(name = "xh_id", required = false) Integer xhId,

                                @RequestParam(required = false) Integer shId,

                                @RequestUser Long userId,

                                @RequestBody Map<String, List<String>> body) {

        List<String> classHourIds = body == null ? null : body.get("classHourIds");

        memberClassHourService.stashWxApplyClassHourIds(resolveShId(shId, xhId), userId, classHourIds);

        return ResponseUtil.ok();

    }



    @GetMapping("/consumeApplyIds")

    @Operation(summary = "读取并清除暂存的学时 id")

    public Object consumeApplyIds(@RequestParam(name = "xh_id", required = false) Integer xhId,

                                  @RequestParam(required = false) Integer shId,

                                  @RequestUser Long userId) {

        return ResponseUtil.ok(memberClassHourService.consumeWxApplyClassHourIds(resolveShId(shId, xhId), userId));

    }



    @GetMapping("/list")

    @Operation(summary = "我的学时列表")

    public Object list(@RequestParam(name = "xh_id", required = false) Integer xhId,

                       @RequestParam(required = false) Integer shId,

                       @RequestUser Long userId,

                       @RequestParam(defaultValue = "1") Integer page,

                       @RequestParam(defaultValue = "10") Integer limit,

                       @RequestParam(required = false) Long memberCertId,

                       Integer classHourType,

                       Integer classHourYear) {

        Map<String, Object> map = memberClassHourService.getWxClassHourList(

                resolveShId(shId, xhId), userId, page, limit, memberCertId, classHourType, classHourYear);

        return ResponseUtil.ok(map);

    }



    @GetMapping("/sum")

    @Operation(summary = "我的可用学时合计")

    public Object sum(@RequestParam(name = "xh_id", required = false) Integer xhId,

                      @RequestParam(required = false) Integer shId,

                      @RequestUser Long userId) {

        BigDecimal availableSum = memberClassHourService.getSumByUserIdAll(resolveShId(shId, xhId), userId);

        return ResponseUtil.ok(availableSum);

    }



    private static Integer resolveShId(Integer shId, Integer xhId) {

        Integer resolved = shId != null ? shId : xhId;

        AssertUtils.error(resolved == null, "缺少商会参数");

        return resolved;

    }

}



