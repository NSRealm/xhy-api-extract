package com.shy.wx.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.signqr.service.SignQrService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

/**
 * 小程序扫码签名：标记扫码 + 提交签名图。
 */
@RestController
@RequestMapping("${minaCp.name}/wx/sign/qr")
@Tag(name = "扫码签名-小程序")
public class WxSignQrController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxSignQrController.class);
    @Resource
    private SignQrService signQrService;

    @Operation(summary = "标记已扫码")
    @PostMapping("scan")
    public Object scan(@RequestParam String ticket, @RequestUser(false) Long userId) {
        signQrService.scan(ticket, userId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "提交签名图")
    @PostMapping("submit")
    public Object submit(@RequestParam String ticket, @RequestParam String signUrl, @RequestUser(false) Long userId) {
        signQrService.submit(ticket, signUrl, userId);
        return ResponseUtil.ok();
    }
}
