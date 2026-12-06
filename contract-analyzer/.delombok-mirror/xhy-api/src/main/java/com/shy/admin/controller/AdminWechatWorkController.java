package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.WechatWorkService;
import com.shy.common.util.WechatWorkUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2022/7/25
 */
@RestController
@RequestMapping("admin/wechatWork")
@Tag(name = "企业微信管理")
public class AdminWechatWorkController {

    @Resource
    private WechatWorkUtil wechatWorkUtil;
    @Resource
    private WechatWorkService wechatWorkService;

    /**
     * @return 获取授权页网址
     */
    @GetMapping("getTempAuthCodeUrl")
    @Operation(summary ="获取授权页网址")
    public Object getTempAuthCodeUrl(String state) {
        return ResponseUtil.ok(wechatWorkUtil.getTempAuthCodeUrl(state));
    }

    /**
     * @return 获取wechatWork信息
     */
    @GetMapping("getWechatWork")
    @Operation(summary ="获取wechatWork信息")
    public Object getWechatWork(@RequestShId Integer shId) {
        return ResponseUtil.ok(wechatWorkService.findByShId(shId));
    }

    /**
     * @return 绑定contactSecret
     */
    @PostMapping("updateContactSecret")
    @Operation(summary ="绑定contactSecret")
    public Object updateContactSecret(@RequestShId Integer shId, @RequestParam String contactSecret) {
        wechatWorkService.updateContactSecret(shId, contactSecret);
        return ResponseUtil.ok();
    }

}
