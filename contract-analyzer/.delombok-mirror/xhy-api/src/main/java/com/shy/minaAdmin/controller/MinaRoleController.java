package com.shy.minaAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpRole;
import com.shy.db.entity.ZpRoleResource;
import com.shy.db.service.ResourceService;
import com.shy.db.service.RoleResourceService;
import com.shy.db.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("minaAdmin/role")
public class MinaRoleController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private RoleService roleService;
    @Autowired
    private ResourceService resourceService;
    @Autowired
    private RoleResourceService roleResourceService;

    @GetMapping("list")
    @Operation(summary="角色列表")
    public Object list(@RequestParam Integer shId) {
        List<ZpRole> roles = roleService.getList(shId);
        return ResponseUtil.ok(roles);
    }

    @PostMapping("create")
    @Operation(summary="创建自定义角色")
    public Object create(ZpRole role) {
        if (role == null || role.getShId() == null || StringUtils.isBlank(role.getRoleName())) {
            return ResponseUtil.badArgument();
        }
        roleService.insert(role);
        return ResponseUtil.ok();
    }

    @GetMapping("getMaxSort")
    public Object getMaxSort(@RequestParam Integer shId) {
        return ResponseUtil.ok(roleService.getMaxSort(shId) + 1);
    }

    @PostMapping("delete")
    @Operation(summary="删除角色，已绑定职务的角色无法删除")
    public Object delete(@RequestParam Integer id) {
        ZpRole role = roleService.getById(id);
        if (!role.getIsExtend()) {
            return ResponseUtil.fail(456, "默认角色无法删除！");
        }
        roleService.logicDeleteById(id);
        return ResponseUtil.ok();
    }

    @PostMapping("move")
    @Operation(summary="上下移角色")
    public Object move(@RequestParam Integer id, @RequestParam Integer shId, @RequestParam  Integer upDown) {
        int move = roleService.move(id, shId, upDown);
        return move == 1 ? ResponseUtil.ok() : ResponseUtil.fail(456, "移动失败！");
    }

    @GetMapping("resourceList")
    @Operation(summary="获取资源列表")
    public Object resourceList() {
        return ResponseUtil.ok(resourceService.getAll());
    }

    @GetMapping("roleResources")
    public Object roleResources(@RequestParam Integer shId, @RequestParam Integer roleId, @RequestParam Integer resourceId) {
        return ResponseUtil.ok(roleResourceService.getByRoleIdAndResourceId(shId, roleId, resourceId));
    }

    @PostMapping("roleResource/update")
    public Object updateRoleResource(ZpRoleResource roleResource) {
        if (roleResource.getShId() == null || roleResource.getId() == null
                || roleResource.getRoleId() == null || roleResource.getResourceId() == null) {
            return ResponseUtil.badArgument();
        }
        roleResourceService.updateRoleResource(roleResource);
        return ResponseUtil.ok();
    }

    @GetMapping("getResourceSettings")
    @Operation(summary="获取资源权限设置")
    public Object getResourceSettings(@RequestParam Integer shId, @RequestParam Integer resourceId) {
        List<ZpRoleResource> list = roleResourceService.getResourceSettings(shId, resourceId);
        return ResponseUtil.ok(list);
    }


    @PostMapping("updateResourceSetting")
    @Operation(summary="修改资源权限设置")
    public Object updateResourceSetting(@RequestBody ZpRoleResource[] roleResources) {
        roleResourceService.batchUpdate(Arrays.asList(roleResources));
        return ResponseUtil.ok();
    }

}
