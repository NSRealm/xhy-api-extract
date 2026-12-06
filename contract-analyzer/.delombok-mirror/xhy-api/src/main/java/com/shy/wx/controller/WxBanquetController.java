package com.shy.wx.controller;

import com.shy.common.annotation.DesensitizationData;
import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpActivityResourceGroup;
import com.shy.db.entity.ZpActivityResourceUser;
import com.shy.db.service.ActivityResourceService;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/11/2
 */
@RestController
@RequestMapping("${minaCp.name}/banquet")
public class WxBanquetController {

    @Autowired
    private ActivityResourceService activityResourceService;

    /**
     * 根据 资源id 或 分组 id 和关键字查询 用户分组
     *
     * @param shId       商会id
     * @param resourceId 资源id
     * @param tableId    分组id
     * @param keyword    关键字
     */
    @GetMapping("getResourceGroupUsers")
    @Operation(summary="资源组宾客查询")
    public Object getResourceGroupUsers( @RequestParam Integer shId,
                                         @RequestParam(required = false) Integer resourceId,
                                         @RequestParam(required = false) Integer tableId,
                                         @RequestParam(required = false) String keyword,
                                        @RequestParam(name = "myUserId", required = false) Long userId) {
        List<ZpActivityResourceUser> tableUsers = activityResourceService.getResourceGroupUsers(shId, resourceId, tableId, keyword);
        tableUsers = activityResourceService.removeGroupInsideVisUser(tableUsers, userId);
        return ResponseUtil.ok(tableUsers);
    }

    /**
     * 根据商会id 活动id 和资源id 查询 资源组
     *
     * @param shId       商会id
     * @param activityId 活动id
     * @param resourceId 资源组
     */
    @GetMapping("getResourceGroups")
    @Operation(summary="资源组列表查询")
    public Object getResourceGroups( @RequestParam Integer shId,
                                     @RequestParam Integer activityId,
                                     @RequestParam Integer resourceId) {
        List<ZpActivityResourceGroup> resourceGroups = activityResourceService.getResourceGroups(shId, activityId, resourceId);
        return ResponseUtil.ok(resourceGroups);
    }

    @GetMapping("tableUsers")
    @DesensitizationData
    public Object tableUsers(@RequestParam Integer tableId,
                             @RequestUser(false) Long userId) {
        List<ZpActivityResourceUser> tableUser = activityResourceService.getTableUser(tableId);
        tableUser = activityResourceService.removeGroupInsideVisUser(tableUser, userId);
        return ResponseUtil.ok(tableUser);
    }
}
