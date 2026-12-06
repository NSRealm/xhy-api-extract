package com.shy.superAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.service.ChamberSetupAcceptanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/superAdmin/api/setupAcceptance")
@Tag(name = "超管-搭建验收")
public class SuperSetupAcceptanceController {

    @Resource
    private ChamberSetupAcceptanceService chamberSetupAcceptanceService;

    @GetMapping("/check")
    @Operation(summary = "按协会检查搭建验收项")
    public Object check(@RequestParam Integer shId) {
        return ResponseUtil.ok(chamberSetupAcceptanceService.getAcceptanceCheckResult(shId));
    }
}
