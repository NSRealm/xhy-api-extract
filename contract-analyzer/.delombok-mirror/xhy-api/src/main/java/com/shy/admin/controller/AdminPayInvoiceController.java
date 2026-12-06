package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpPayInvoiceSetting;
import com.shy.db.service.PayInvoiceSettingService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RequestMapping("admin/paySetting")
@RestController
@Tag(name= "统一支付发票设置api")
public class AdminPayInvoiceController {

    @Autowired
    private PayInvoiceSettingService payInvoiceSettingService;

    @GetMapping("detail")
    @Operation(summary = "获取支付设置详情",parameters = {
            @Parameter(name = "subjectId",description = "配置主体id，后续扩展用 0-协会通用"),
            @Parameter(name = "type",description = "支付设置主体类型 与订单类型一致")
    })
    public Object getDetail(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Long subjectId, @RequestParam Integer type) {
        ZpPayInvoiceSetting detail = payInvoiceSettingService.getDetail(shId, subjectId, type);
        return ResponseUtil.ok(detail);
    }

    @PostMapping("save")
    @Operation(summary = "保存支付设置")
    public Object save(@Validated ZpPayInvoiceSetting setting, @RequestShId Integer shId) {
        // 支付设置归属只取登录令牌
        setting.setShId(shId);
        payInvoiceSettingService.saveSetting(setting);
        return ResponseUtil.ok();
    }
}
