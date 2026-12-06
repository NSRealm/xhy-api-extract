package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyCompanyEmployeePermission;
import com.shy.db.service.XhyCompanyEmployeePermissionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/permission")
@Tag(name= "单位员工权限api")
public class AdminEmployeePermissionController {

    private final XhyCompanyEmployeePermissionService companyEmployeePermissionService;

    public AdminEmployeePermissionController(XhyCompanyEmployeePermissionService companyEmployeePermissionService) {
        this.companyEmployeePermissionService = companyEmployeePermissionService;
    }

    @GetMapping("/getPermissionList")
    @Operation(summary="获取某个协会的权限列表")
    public Object getCompanyEmployeePermissionList(@RequestShId Integer shId) {
        List<XhyCompanyEmployeePermission> list = companyEmployeePermissionService.getCompanyEmployeePermissionList(shId);
        return ResponseUtil.ok(list);
    }

    @PostMapping("/updatePermissionList")
    @Operation(summary="更新某个协会的单位员工权限列表")
    public Object updateCompanyEmployeePermissionList( @RequestShId Integer shId,
                                                       @RequestBody List<XhyCompanyEmployeePermission> list) {
        companyEmployeePermissionService.updateCompanyEmployeePermissionList(shId, list);
        return ResponseUtil.ok();
    }

}
