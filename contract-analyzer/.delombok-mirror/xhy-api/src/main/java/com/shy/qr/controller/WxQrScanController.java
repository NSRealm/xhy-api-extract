package com.shy.qr.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.TokenUtils;
import com.shy.qr.service.QrLoginService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 小程序扫码凭证接口（登录态，走正常 API 域，不放在 /qr/** 免登域）。
 *
 * <p>小程序用现有 {@code request} 调用，自动带 Authorization/sign；
 * 服务端据 token 解析 userId 后签发一次性 scanCode，scanCode 不直接暴露 token。</p>
 */
@RestController
@RequestMapping("${minaCp.name}/wx/qr")
public class WxQrScanController {

    @Resource
    private QrLoginService qrLoginService;
    @Resource
    private TokenUtils tokenUtils;

    /**
     * 换取一次性 scanCode；仅记录 principalType 埋点，不拦截 COMPANY（评审决定）。
     */
    @PostMapping("/scanCode")
    public Object scanCode(@RequestParam String ticket, @RequestUser Long userId) {
        Integer principalType = tokenUtils.getPrincipal().getPrincipalType();
        return ResponseUtil.ok(qrLoginService.createScanCode(ticket, userId, principalType));
    }
}
