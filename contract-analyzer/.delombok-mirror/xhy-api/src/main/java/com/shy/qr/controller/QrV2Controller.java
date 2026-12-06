package com.shy.qr.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.qr.dto.QrCreateRequest;
import com.shy.qr.service.QrLoginService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 扫码登录 v2（免登域，走 /qr/** 白名单）。
 *
 * <p>与旧 {@code /qr/qrCode}、{@code /qr/code}、{@code /qr/qrStatus} 并行；
 * 旧接口保持原契约，供旧版小程序/旧 PC 使用。</p>
 */
@RestController
public class QrV2Controller {

    @Resource
    private QrLoginService qrLoginService;

    /**
     * 创建 v2 票：返回 ticket + pollSecret（pollSecret 只给 PC，不进二维码）。
     */
    @PostMapping("qr/v2/ticket")
    public Object ticket(@RequestParam Integer actionId,
                         @RequestParam(required = false) Integer shId,
                         @RequestParam String anti,
                         @RequestParam(required = false) String qrType) {
        return ResponseUtil.ok(qrLoginService.create(QrCreateRequest.v2(actionId, shId, anti, qrType)));
    }

    /**
     * 小程序提交 ticket + scanCode；不接收裸 userId。
     */
    @PostMapping("qr/v2/scan")
    public Object scan(@RequestParam String ticket,
                       @RequestParam(required = false) String scanCode) {
        qrLoginService.scanByScanCode(ticket, scanCode);
        return ResponseUtil.ok();
    }

    /**
     * PC 轮询：必须带 pollSecret；等待扫码返回 554（errmsg 为剩余 TTL）。
     */
    @PostMapping("qr/v2/status/{ticket}")
    public Object status(@PathVariable String ticket, @RequestParam String pollSecret) {
        return ResponseUtil.ok(qrLoginService.statusV2(ticket, pollSecret));
    }
}
