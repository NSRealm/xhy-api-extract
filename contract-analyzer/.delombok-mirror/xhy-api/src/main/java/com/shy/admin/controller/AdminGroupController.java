package com.shy.admin.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.GroupUserDto;
import com.shy.db.entity.ZpGroup;
import com.shy.common.util.Valid;
import com.shy.db.service.GroupService;
import com.shy.db.vo.ReceiptSendUserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @date 2022/1/11
 * @desc
 */
@RestController
@RequestMapping("admin/group")
@Tag(name = "用户组管理（通知）")
public class AdminGroupController {

    @Autowired
    private GroupService groupService;

    @GetMapping("list")
    @Operation(summary = "用户组列表（通知）")
    public Object groupList(@RequestShId Integer shId, String groupName) {
        List<ZpGroup> groupList = groupService.getGroupList(shId, groupName);
        return ResponseUtil.ok(groupList);
    }

    @PostMapping("create")
    @Operation(summary = "创建用户组（通知）")
    public Object createGroup(@Validated(Valid.Create.class) ZpGroup group, @RequestShId Integer shId) {
        // 分组租户统一取登录令牌，忽略表单传入值
        group.setShId(shId);
        Long groupId = groupService.createGroup(group);
        return ResponseUtil.ok(groupId);
    }

    @PostMapping("update")
    @Operation(summary = "更新用户组（通知）")
    public Object updateGroup(@Validated(Valid.Update.class) ZpGroup group, @RequestShId Integer shId) {
        group.setShId(shId);
        groupService.updateGroup(group, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("groupUsers")
    @Operation(summary = "获取用户组用户列表（通知）")
    public Object groupUsers(@RequestParam Long groupId, @RequestShId Integer shId) {
        Map<String, Object> groupUsers = groupService.getGroupUsers(groupId, shId);
        return ResponseUtil.ok(groupUsers);
    }

    @PostMapping("saveGroupUser")
    @Operation(summary = "保存用户组用户（通知）")
    public Object saveGroupUser(@RequestBody @Validated GroupUserDto groupUserDto, @RequestShId Integer shId) {
        groupService.saveGroupUser(groupUserDto, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("clearUser")
    @Operation(summary = "清空用户组用户（通知）")
    public Object clearUser(@RequestParam Long groupId, @RequestShId Integer shId) {
        groupService.clearGroup(groupId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("importUser")
    @Operation(summary = "导入用户组用户（通知）")
    @Idempotent(ttlSeconds = 600)
    public Object importUser(@RequestParam MultipartFile file, @RequestParam Long groupId, @RequestShId Integer shId) throws IOException {
        List<ReceiptSendUserVO> vos = groupService.importUser(file, groupId, shId);
        return ResponseUtil.ok(vos);
    }
}
