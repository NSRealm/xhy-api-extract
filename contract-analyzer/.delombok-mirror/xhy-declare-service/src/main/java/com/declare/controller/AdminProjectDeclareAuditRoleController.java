package com.declare.controller;

import com.declare.entity.bo.XhyProjectDeclareAuditRoleBo;
import com.declare.entity.dto.DeclareAuditRoleSaveDto;
import com.declare.service.ProjectDeclareAuditRoleService;
import com.shy.common.entity.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import com.shy.common.annotation.RequestShId;

/**
 * 项目申报评审角色权限管理
 */
@RestController
@RequestMapping("/admin/declaration/auditRole")
@Tag(name = "【adminApi】项目申报-评审角色权限")
public class AdminProjectDeclareAuditRoleController {

    @Resource
    private ProjectDeclareAuditRoleService projectDeclareAuditRoleService;

    @GetMapping("/list")
    @Operation(summary = "评审角色权限列表")
    public ApiResult<List<XhyProjectDeclareAuditRoleBo>> list(@RequestShId Integer shId, @RequestParam Long declarationId) {
        return ApiResult.ok(projectDeclareAuditRoleService.listByDeclarationId(shId, declarationId));
    }

    @PostMapping("/save")
    @Operation(summary = "保存评审角色权限")
    public ApiResult<Boolean> save(@RequestShId Integer shId, @RequestBody @Validated DeclareAuditRoleSaveDto dto) {
        // 评审角色权限的协会以登录上下文为准，请求体 shId 不作数
        dto.setShId(shId);
        projectDeclareAuditRoleService.saveRolePermissions(dto.getShId(), dto.getDeclarationId(), dto.getRolePermissions());
        return ApiResult.ok();
    }
}

