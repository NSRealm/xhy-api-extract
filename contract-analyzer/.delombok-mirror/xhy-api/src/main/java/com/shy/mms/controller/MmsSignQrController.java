package com.shy.mms.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.dto.SignQrCreateDto;
import com.shy.common.util.ResponseUtil;
import com.shy.signqr.service.SignQrService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * MMS 扫码签名：出码 + 轮询。
 */
@RestController
@RequestMapping("/mms/sign/qr")
@Tag(name = "扫码签名-MMS")
public class MmsSignQrController {

    @Resource
    private SignQrService signQrService;

    @Operation(summary = "创建签名码")
    @PostMapping("create")
    public Object create(@RequestParam Integer shId,
                         @RequestBody(required = false) @Validated SignQrCreateDto dto,
                         @RequestUser Long userId) {
        return ResponseUtil.ok(signQrService.create(shId, userId, dto));
    }

    @Operation(summary = "轮询签名状态")
    @GetMapping("status")
    public Object status(@RequestParam Integer shId, @RequestParam String ticket, @RequestUser Long userId) {
        return ResponseUtil.ok(signQrService.status(ticket, shId, userId));
    }
}
