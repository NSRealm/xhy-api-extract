package com.shy.admin.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.vo.AdminRouteVo;
import com.shy.db.entity.XhyAdminRole;
import com.shy.db.service.XhyAdminRoleService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RestController
@RequestMapping("/admin/adminRole")
@Tag(name= "角色及其路由api")
public class AdminRoleRouteController {

    @Autowired
    private XhyAdminRoleService adminRoleService;

    /**
     * 查询某个商会下所有角色及他的路由
     */
    @GetMapping("listRoleWithRoutes")
    @Operation(summary="获取管理角色和路由")
    public Object listRoleWithRoutes(@RequestShId Integer shId, @LoginInfo XhyPrincipal principal) {
        if (!canManageRoles(principal, shId)) {
            return ResponseUtil.noResource();
        }
        return ResponseUtil.ok(adminRoleService.getAdminRoleRouteVos(shId));
    }

    /**
     * 获取所有路由
     */
    @GetMapping("allRoutes")
    @Operation(summary="获取所有路由")
    public Object allRoutes(@RequestShId Integer shId, @LoginInfo XhyPrincipal principal) {
        if (!canManageRoles(principal, shId)) {
            return ResponseUtil.noResource();
        }
        return ResponseUtil.ok(adminRoleService.allRoutes(shId));
    }

    /**
     * 获取某个商会的管理角色
     */
    @GetMapping("listAdminRoles")
    @Operation(summary="获取某个商会的管理角色")
    public Object listAdminRoles(@RequestShId Integer shId,
                                 @RequestParam Integer adminLevel,
                                 @LoginInfo XhyPrincipal principal) {
        if (!canManageRoles(principal, shId)) {
            return ResponseUtil.noResource();
        }
        return ResponseUtil.ok(adminRoleService.getAllAdminRole(shId, adminLevel));
    }

    /**
     * 新增角色和路由
     */
    @PostMapping("addAdminRole")
    @Operation(summary="新增角色及其路由")
    public Object addAdminRole(@RequestBody(required = false) AdminRouteVo adminRouteVo,
                               @RequestShId Integer shId,
                               @LoginInfo XhyPrincipal principal) {
        if (adminRouteVo == null || adminRouteVo.getAdminRole() == null
                || adminRouteVo.getRoutes() == null
                || CommonUtil.isBlank(adminRouteVo.getAdminRole().getRoleName())) {
            return ResponseUtil.badArgument();
        }
        adminRouteVo.getAdminRole().setShId(shId);
        if (!canManageRoles(principal, shId)) {
            return ResponseUtil.noResource();
        }
        adminRoleService.addAdminRole(adminRouteVo.getAdminRole(), adminRouteVo.getRoutes());
        return ResponseUtil.ok();
    }

    /**
     * 删除角色和路由
     */
    @PostMapping("removeAdminRole")
    @Operation(summary="删除角色及其路由")
    public Object removeAdminRole(@RequestBody(required = false) XhyAdminRole adminRole,
                                  @RequestShId Integer shId,
                                  @LoginInfo XhyPrincipal principal) {
        if (adminRole == null || adminRole.getId() == null) {
            return ResponseUtil.badArgument();
        }
        adminRole.setShId(shId);
        if (!canManageRoles(principal, shId)) {
            return ResponseUtil.noResource();
        }
        adminRoleService.removeAdminRole(adminRole);
        return ResponseUtil.ok();
    }

    /**
     * 更新角色和路由
     */
    @PostMapping("updateAdminRole")
    @Operation(summary="更新角色及其路由")
    public Object updateAdminRole(@RequestBody(required = false) AdminRouteVo adminRoleVo,
                                  @RequestShId Integer shId,
                                  @LoginInfo XhyPrincipal principal) {
        if (adminRoleVo == null || adminRoleVo.getAdminRole() == null
                || adminRoleVo.getAdminRole().getId() == null
                || adminRoleVo.getRoutes() == null) {
            return ResponseUtil.badArgument();
        }
        adminRoleVo.getAdminRole().setShId(shId);
        if (!canManageRoles(principal, shId)) {
            return ResponseUtil.noResource();
        }
        adminRoleService.updateAdminRole(adminRoleVo.getAdminRole(), adminRoleVo.getRoutes());
        return ResponseUtil.ok();
    }

    /** 角色授权允许当前协会的本级高级/超级管理及平台管理身份，平台身份须先切换到目标协会。 */
    private boolean canManageRoles(XhyPrincipal principal, Integer shId) {
        return principal != null && principal.getPrincipalType() == 1
                && principal.getShId() != null && principal.getShId() > 0
                && Objects.equals(principal.getShId(), shId) && principal.getAdminBranch() == 0
                && (Objects.equals(principal.getIsAdmin(), 2) || Objects.equals(principal.getIsAdmin(), 3)
                || Objects.equals(principal.getIsAdmin(), 4));
    }

}
