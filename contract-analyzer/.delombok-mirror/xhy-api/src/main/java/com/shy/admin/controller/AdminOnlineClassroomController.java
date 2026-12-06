package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.ZpOnlineClassroom;
import com.shy.db.service.OnlineClassroomService;
import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/8/10
 */
@RestController
@RequestMapping("/admin/onlineClassroom")
@Tag(name = "在线课堂管理")
public class AdminOnlineClassroomController {

    @Autowired
    private OnlineClassroomService onlineClassroomService;

    @GetMapping("list")
    @Operation(summary = "在线课堂列表")
    public Object list(@RequestShId Integer shId, Integer categorySn, String title, Integer publishStatus, @RequestParam(defaultValue = "0") Long courseId,
                       Integer type,@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size,Long sectionId) {
        Map<String, Object> map = onlineClassroomService.getList(shId, categorySn, title, publishStatus, courseId, 0L, page, size, type, sectionId);
        return ResponseUtil.ok(map);
    }

    @PostMapping("bindingSection")
    @Operation(summary="课程批量绑定章节")
    public Object bindingSection(@RequestParam List<Long> classRoomIds, @RequestParam Long sectionId, @RequestShId Integer shId) {
        onlineClassroomService.bindingSection(classRoomIds, sectionId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("create")
    @Operation(summary = "创建在线课堂")
    public Object create(@RequestBody @Validated(Valid.Create.class) ZpOnlineClassroom onlineClassroom) {
        onlineClassroomService.insert(onlineClassroom);
        return ResponseUtil.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改在线课堂")
    public Object update(@RequestBody @Validated(Valid.Update.class) ZpOnlineClassroom onlineClassroom) {
        // 租户由请求体 marker 统一覆盖，服务层按库里课时归属校验
        onlineClassroomService.update(onlineClassroom, onlineClassroom.getShId());
        return ResponseUtil.ok();
    }

    @PostMapping("batchDelete")
    @Operation(summary = "批量删除在线课堂")
    public Object batchDelete(@RequestParam List<Long> ids, @RequestShId Integer shId) {
        onlineClassroomService.batchDelete(ids, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("detail")
    @Operation(summary = "在线课堂详情")
    public Object detail(@RequestParam Long id, @RequestShId Integer shId) {
        ZpOnlineClassroom detail = onlineClassroomService.getDetail(id, -1L, null, shId);
        return ResponseUtil.ok(detail);
    }

    @PostMapping("move")
    @Operation(summary="修改在线课程的的课程内容排序")
    public Object moveOnlineClassroom(@RequestParam Long id,
                                      @RequestParam Integer sortOrder, @RequestShId Integer shId) {
        onlineClassroomService.moveOnlineClassroom(id, sortOrder, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("/copy")
    @Operation(summary = "复制在线课堂")
    @Validated
    public Object copy(@RequestParam @NotNull(message = "id不能为空!") Long id, @RequestShId Integer shId) {
        ZpOnlineClassroom onlineClassroom = onlineClassroomService.copy(id, shId);
        return ResponseUtil.ok(onlineClassroom);
    }

    @PostMapping("/batchUpdateOnline")
    @Operation(summary="批量上下线")
    public Object batchUpdateOnline(@RequestParam List<Long> ids, @RequestParam Boolean isOnline, @RequestShId Integer shId) {
        onlineClassroomService.batchUpdateOnline(ids, isOnline, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/batchUpdateChoice")
    @Operation(summary="批量切换必修选修")
    public Object batchUpdateChoice(@RequestParam List<Long> ids, @RequestParam Boolean isChoice, @RequestShId Integer shId) {
        onlineClassroomService.batchUpdateChoice(ids, isChoice, shId);
        return ResponseUtil.ok();
    }

}
