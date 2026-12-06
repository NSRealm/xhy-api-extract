package com.shy.qr.controller;

import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.qr.service.QrLoginService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 旧小程序扫码接口：只做参数绑定，票校验/写入统一在 QrLoginService。
 */
@RestController
public class WxQrController {

    @Resource
    private QrLoginService qrLoginService;

    /**
     * 校验二维码并返回 actionId（旧小程序扫普通二维码时调用）。
     */
    @GetMapping("qr/checkCode")
    public Object checkCode(@RequestParam String code) {
        return ResponseUtil.ok(qrLoginService.checkCode(code));
    }

    /**
     * 小程序扫码回调（旧接口，裸 userId）。
     */
    @GetMapping("qr/code/{qrId}")
    @ApiDeprecated(version = "5.10")
    public Object qrScan(@PathVariable String qrId, @RequestParam Long userId) {
        qrLoginService.scanByUserId(qrId, userId);
        return ResponseUtil.ok();
    }
}
