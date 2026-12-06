package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.entity.ZpRole;
import com.shy.db.entity.ZpRoleResource;
import com.shy.db.service.ChamberService;
import com.shy.db.service.ResourceService;
import com.shy.db.service.RoleResourceService;
import com.shy.db.service.RoleService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/15
 */
@RestController
@RequestMapping("/admin/role")
@Tag(name= "会员角色api")
public class AdminRoleController {

    @Autowired
    private RoleService roleService;
    @Autowired
    private ResourceService resourceService;
    @Autowired
    private RoleResourceService roleResourceService;

    @GetMapping("list")
    @Operation(summary="角色列表")
    public Object list(@RequestShId Integer shId) {
        List<ZpRole> roles = roleService.getList(shId);
        return ResponseUtil.ok(roles);
    }

    @GetMapping("resourceList")
    @Operation(summary="获取资源列表")
    public Object resourceList() {
        return ResponseUtil.ok(resourceService.getAll());
    }


    @GetMapping("getResourceSettings")
    @Operation(summary="获取资源权限设置")
    public Object getResourceSettings(@RequestShId Integer shId, @RequestParam Integer resourceId) {
        return ResponseUtil.ok(roleResourceService.getResourceSettings(shId, resourceId));
    }

    @PostMapping("updateResourceSetting")
    @Operation(summary="修改资源权限设置")
    public Object updateResourceSetting(@RequestBody ZpRoleResource[] roleResources,
                                        @RequestShId Integer shId) {
        if (roleResources == null || roleResources.length == 0) {
            return ResponseUtil.badArgumentValue();
        }
        // 权限设置必须落在本租户角色上，避免用别家 roleId 覆盖本租户资源权限
        Set<Integer> roleIds = roleService.getList(shId).stream()
                .map(ZpRole::getId).collect(Collectors.toSet());
        for (ZpRoleResource roleResource : roleResources) {
            if (roleResource.getRoleId() == null || !roleIds.contains(roleResource.getRoleId())) {
                return ResponseUtil.fail(-1, "角色不存在！");
            }
            roleResource.setShId(shId);
        }
        roleResourceService.batchUpdate(Arrays.asList(roleResources));
        return ResponseUtil.ok();
    }

    @PostMapping("updateRole")
    @Operation(summary="修改会员角色名称")
    public Object updateRole(@RequestBody List<ZpRole> roles, @RequestShId Integer shId) {
        roleService.batchUpdateRoles(roles, shId);
        return ResponseUtil.ok();
    }
}
