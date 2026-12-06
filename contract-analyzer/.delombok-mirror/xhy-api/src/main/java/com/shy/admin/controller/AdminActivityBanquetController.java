package com.shy.admin.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.common.vo.ActivityResourceVo;
import com.shy.db.entity.*;
import com.shy.db.service.ActivityAgendaService;
import com.shy.db.service.ActivityResourceService;
import com.shy.db.service.ActivityService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/10/26
 */
@RestController
@RequestMapping("/admin/banquet")
@Tag(name= "活动宴会排座api")
public class AdminActivityBanquetController {

    @Autowired
    private ActivityResourceService activityResourceService;
    @Autowired
    private ActivityService activityService;
    @Autowired
    private ActivityAgendaService activityAgendaService;

    @GetMapping("resourceList")
    public Object resourceList(@RequestShId Integer shId, @RequestParam Integer activityId) {
        List<ZpActivityResource> resourceList = activityResourceService.getResourceList(shId, activityId);
        return ResponseUtil.ok(resourceList);
    }

    @PostMapping("updateResource")
    public Object updateResource(@RequestShId Integer shId, @Validated(Valid.Update.class) ZpActivityResource resource) {
        requireResource(resource.getId(), shId);
        if (resource.getActivityId() != null) {
            requireActivity(resource.getActivityId(), shId);
        }
        resource.setShId(shId);
        activityResourceService.updateResource(resource);
        return ResponseUtil.ok();
    }

    @GetMapping("resourceDetail")
    public Object resourceDetail(@RequestShId Integer shId, @RequestParam Integer resourceId) {
        Map<String, Object> map = new HashMap<>();
        ZpActivityResource resource = requireResource(resourceId, shId);
        map.put("resource", resource);
        XhyActivity activity = activityService.findById(resource.getActivityId());
        map.put("activityTitle", activity.getTitle());
        if (resource.getAgendaId() > 0) {
            TkActivityAgenda agenda = activityAgendaService.getDetail(resource.getAgendaId(), resource.getShId());
            map.put("agendaTitle", agenda.getTitle());
        }
        return ResponseUtil.ok(map);
    }

    @PostMapping("updateUnallocatedSeat")
    public Object updateUnallocatedSeat(@RequestShId Integer shId, @RequestParam Integer resourceId, @RequestParam String unallocatedSeat) {
        requireResource(resourceId, shId);
        activityResourceService.updateUnallocatedSeat(resourceId, unallocatedSeat);
        return ResponseUtil.ok();
    }

    @PostMapping("createResource")
    public Object createResource(@RequestShId Integer shId, @Validated(Valid.Create.class) ZpActivityResource resource) {
        requireActivity(resource.getActivityId(), shId);
        resource.setShId(shId);
        activityResourceService.createResource(resource);
        return ResponseUtil.ok();
    }

    @GetMapping("customerList")
    @Operation(summary="宾客列表",parameters = {
            @Parameter(name = "seated", description = "是否已排座"),
            @Parameter(name = "sortFiled", description = "排序字段 1活动身份 2单位名称 3会员身份"),
            @Parameter(name = "sortType", description = "排序方式 0 升序 1 降序"),
            @Parameter(name = "jobId", description = "会员等级id，为空表示不筛选")
    })
    public Object customerList(@RequestShId Integer shId, @RequestParam Integer activityId,
                               @RequestParam(defaultValue = "false") Boolean seated, @RequestParam(defaultValue = "1") Integer page,
                               @RequestParam(defaultValue = "1") Integer sortType, @RequestParam(defaultValue = "1") Integer sortFiled,
                               @RequestParam(defaultValue = "10") Integer size, String username, @RequestParam Integer resourceId, Integer jobId) {
        requireResource(resourceId, shId);
        requireActivity(activityId, shId);
        return ResponseUtil.ok(activityResourceService.getCustomerList(activityId, seated, shId, page, size, username, resourceId, sortType, sortFiled, jobId));
    }

    @PostMapping("createTable")
    @Operation(summary="新增资源组")
    public Object createGroup(@RequestShId Integer shId, @RequestBody ZpActivityResourceGroup group) {
        if (group.getActivityId() == null || group.getSeatNum() == null || group.getResourceId() == null) {
            return ResponseUtil.badArgument();
        }
        requireActivity(group.getActivityId(), shId);
        requireResource(group.getResourceId(), shId);
        group.setShId(shId);
        activityResourceService.createGroup(group);
        return ResponseUtil.ok(group.getId());
    }

    @PostMapping("updateTable")
    @Operation(summary="修改资源组类型/人数")
    public Object updateGroup(@RequestShId Integer shId, @RequestBody ZpActivityResourceGroup group) {
        if (group.getId() == null) {
            return ResponseUtil.badArgument();
        }
        requireGroup(group.getId(), shId);
        if (group.getActivityId() != null) {
            requireActivity(group.getActivityId(), shId);
        }
        if (group.getResourceId() != null) {
            requireResource(group.getResourceId(), shId);
        }
        group.setShId(shId);
        activityResourceService.updateGroup(group);
        return ResponseUtil.ok();
    }

    @GetMapping("tableList")
    @Operation(summary="资源组列表（含宾客）")
    public Object groupList(@RequestShId Integer shId, @RequestParam Integer activityId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "5") Integer size,
                            @RequestParam Integer resourceId) {
        requireResource(resourceId, shId);
        requireActivity(activityId, shId);
        return ResponseUtil.ok(activityResourceService.getGroupList(activityId, page, size, resourceId));
    }

    @GetMapping("table/users")
    @Operation(summary="获取单资源组宾客列表")
    public Object groupUsers(@RequestShId Integer shId, @RequestParam Integer groupId, @RequestParam Integer activityId) {
        requireGroup(groupId, shId);
        requireActivity(activityId, shId);
        return ResponseUtil.ok(activityResourceService.groupUsers(groupId, activityId));
    }

    @PostMapping("seat")
    @Operation(summary="排座/取消排座")
    @Idempotent
    public Object seat(@RequestShId Integer shId, @RequestBody ZpActivityResourceUser user) {
        if (CollUtil.isEmpty(user.getActUserIds()) || user.getGroupId() == null || user.getSeated() == null) {
            return ResponseUtil.badArgumentValue();
        }
        requireGroup(user.getGroupId(), shId);
        requireResource(user.getResourceId(), shId);
        if (user.getActivityId() != null) {
            requireActivity(user.getActivityId(), shId);
        }
        user.setShId(shId);
        activityResourceService.seat(user);
        return ResponseUtil.ok(user.getId());
    }

    @PostMapping("autoSeat")
    @Operation(summary="自动排座")
    public Object autoSeat(@RequestShId Integer shId, @RequestParam Integer activityId,@RequestParam Integer resourceId){
        requireResource(resourceId, shId);
        requireActivity(activityId, shId);
        activityResourceService.autoSeat(activityId, resourceId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateGroupNo")
    @Operation(summary="修改排座号")
    public Object updateGroupNo(@RequestShId Integer shId, @RequestParam Long resourceUserId, @RequestParam String groupNo) {
        requireResourceUser(resourceUserId, shId);
        activityResourceService.updateGroupNo(resourceUserId, groupNo);
        return ResponseUtil.ok();
    }

    @PostMapping("user/move")
    @Operation(summary="上下移动调整座位号",parameters = {
            @Parameter(name = "id", description = "宴会桌列表（含宾客）--排座宾客主键id"),
            @Parameter(name = "sortOrder", description = "移动后的排序")
    })
    public Object moveUser(@RequestShId Integer shId, @RequestParam Long id, @RequestParam Integer sortOrder) {
        requireResourceUser(id, shId);
        activityResourceService.moveUser(id, sortOrder);
        return ResponseUtil.ok();
    }

    @PostMapping("table/move")
    @Operation(summary="调整资源组号",parameters = {
            @Parameter(name = "tableId", description = "宴会桌主键id"),
            @Parameter(name = "sortOrder", description = "移动后的排序号")
    })
    public Object moveTable(@RequestShId Integer shId, @RequestParam Integer groupId, @RequestParam Integer sortOrder) {
        requireGroup(groupId, shId);
        activityResourceService.moveTable(groupId, sortOrder);
        return ResponseUtil.ok();
    }

    @GetMapping("exportToExcel")
    @Operation(summary="导出到excel")
    public Object exportToExcel(@RequestShId Integer shId, @RequestParam Integer activityId, @RequestParam Integer resourceId) {
        requireResource(resourceId, shId);
        requireActivity(activityId, shId);
        String url = activityResourceService.export(activityId, resourceId);
        return ResponseUtil.ok(url);
    }

    /**
     * 资源组用户导入
     *
     * @param activityId 活动id
     * @param resourceId 资源id
     * @param file       文件
     */
    @PostMapping("importResourceUser")
    @Operation(summary="资源组用户导入")
    public Object importResourceUser( @RequestShId Integer shId,
                                      @RequestParam Integer activityId,
                                      @RequestParam Integer resourceId,
                                      @RequestPart MultipartFile file) {
        requireResource(resourceId, shId);
        requireActivity(activityId, shId);
        Map<String, Object> map = activityResourceService.importResourceUser(shId, activityId, resourceId, file);
        return ResponseUtil.ok(map);
    }

    @PostMapping("sendNotice")
    @Operation(summary="发送资源分配结果通知")
    public Object sendNotice(@RequestShId Integer shId, @RequestParam Integer resourceId) {
        requireResource(resourceId, shId);
        activityResourceService.sendNotice(shId, resourceId);
        return ResponseUtil.ok();
    }

    @GetMapping("signUserAllocateResource")
    @Operation(summary="获取报名人员分配的资源信息")
    public Object signUserAllocateResource(@RequestShId Integer shId, @RequestParam Integer activityId, @RequestParam Long signUserId) {
        requireActivity(activityId, shId);
        List<ActivityResourceVo> signUserAllocateResource = activityResourceService.getSignUserAllocateResource(shId, activityId, signUserId);
        return ResponseUtil.ok(signUserAllocateResource);
    }

    /**
     * 资源必须属于当前租户，避免仅凭 resourceId 跨协会读写。
     */
    private ZpActivityResource requireResource(Integer resourceId, Integer shId) {
        ZpActivityResource resource = activityResourceService.getResourceById(resourceId, shId);
        if (resource == null) {
            throw new ValidateException("资源不存在！");
        }
        return resource;
    }

    private ZpActivityResourceGroup requireGroup(Integer groupId, Integer shId) {
        ZpActivityResourceGroup group = activityResourceService.getResourceGroupById(groupId, shId);
        if (group == null) {
            throw new ValidateException("资源组不存在！");
        }
        return group;
    }

    private ZpActivityResourceUser requireResourceUser(Long id, Integer shId) {
        ZpActivityResourceUser user = activityResourceService.getResourceUserById(id, shId);
        if (user == null) {
            throw new ValidateException("排座记录不存在！");
        }
        return user;
    }

    private void requireActivity(Integer activityId, Integer shId) {
        if (activityService.getByIdAndShId(activityId, shId) == null) {
            throw new ValidateException("活动不存在！");
        }
    }

}
