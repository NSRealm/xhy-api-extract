package com.shy.wx.controller;

import com.shy.common.service.MinaSignKeyService;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 小程序签名密钥下发
 */
@RequestMapping("${minaCp.name}/wx/sign")
@RestController
public class WxSignConfigController {

    @Resource
    private MinaSignKeyService minaSignKeyService;

    @GetMapping("secretKey")
    @Operation(summary = "获取小程序签名密钥（RSA 加密）")
    public Object secretKey(@RequestParam(required = false) String keyVersion) {
        return ResponseUtil.ok(minaSignKeyService.buildSecretKeyResponse());
    }
}
