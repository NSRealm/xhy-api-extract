package com.shy.admin.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.dto.SignQrCreateDto;
import com.shy.common.util.ResponseUtil;
import com.shy.signqr.service.SignQrService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 秘书处工作台扫码签名：出码 + 轮询。
 */
@RestController
@RequestMapping("admin/sign/qr")
@Tag(name = "扫码签名")
public class AdminSignQrController {

    @Resource
    private SignQrService signQrService;

    @Operation(summary = "创建签名码")
    @PostMapping("create")
    public Object create(@RequestBody(required = false) @Validated SignQrCreateDto dto,
                         @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(signQrService.create(principal.getShId(), principal.getUserId(), dto));
    }

    @Operation(summary = "轮询签名状态")
    @GetMapping("status")
    public Object status(@RequestParam String ticket, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(signQrService.status(ticket, principal.getShId(), principal.getUserId()));
    }
}
