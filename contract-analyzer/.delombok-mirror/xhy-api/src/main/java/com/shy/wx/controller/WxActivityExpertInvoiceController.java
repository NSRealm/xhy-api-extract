package com.shy.wx.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.ActivityExpertInvoiceCreateDto;
import com.shy.db.service.ActivityExpertInvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("${minaCp.name}/wx/signUp")
public class WxActivityExpertInvoiceController {

    @Resource
    private ActivityExpertInvoiceService activityExpertInvoiceService;

    @GetMapping("activityExpertInvoiceContext")
    @Operation(summary = "获取活动专家劳务代开确认信息")
    public Object activityExpertInvoiceContext(@RequestParam(name = "xh_id") Integer shId,
                                               @RequestParam Long id,
                                               @RequestUser Long userId) {
        return ResponseUtil.ok(activityExpertInvoiceService.getContext(shId, userId, id));
    }

    @PostMapping("createActivityExpertInvoiceAgency")
    @Operation(summary = "幂等创建活动专家劳务代开记录")
    public Object createActivityExpertInvoiceAgency(@RequestParam(name = "xh_id") Integer shId,
                                                    @RequestUser Long userId,
                                                    @RequestBody @Validated ActivityExpertInvoiceCreateDto createDto) {
        return ResponseUtil.ok(activityExpertInvoiceService.create(shId, userId, createDto));
    }
}
