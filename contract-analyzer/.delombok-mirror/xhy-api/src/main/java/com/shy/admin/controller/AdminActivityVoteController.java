package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.ActivityVoteLaunchDto;
import com.shy.db.service.ActivityVoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

/**
 * 活动表决（活动列表 →「管理 → 活动表决」）管理端接口。
 * <p>租户一律取登录态，不接受前端传 shId：活动/任务的归属校验都在服务层按登录 shId 做。</p>
 */
@RestController
@RequestMapping("/admin/activityVote")
@Tag(name = "活动表决api")
public class AdminActivityVoteController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminActivityVoteController.class);
    @Resource
    private ActivityVoteService activityVoteService;

    @GetMapping("/list")
    @Operation(summary = "活动表决任务列表")
    public Object list(@RequestParam Integer activityId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size, @RequestShId Integer shId) {
        return ResponseUtil.ok(activityVoteService.pageTasks(shId, activityId, page, size));
    }

    @GetMapping("/groupOptions")
    @Operation(summary = "活动表决可选分组")
    public Object groupOptions(@RequestParam Integer activityId, @RequestShId Integer shId) {
        return ResponseUtil.ok(activityVoteService.listGroupOptions(shId, activityId));
    }

    @PostMapping("/launch")
    @Operation(summary = "发起表决任务")
    public Object launch(@RequestBody ActivityVoteLaunchDto dto, @RequestShId Integer shId) {
        return ResponseUtil.ok(activityVoteService.launch(shId, dto));
    }

    @PostMapping("/sync")
    @Operation(summary = "同步参会代表")
    public Object sync(@RequestParam Long taskId, Boolean notify, @RequestShId Integer shId) {
        return ResponseUtil.ok(activityVoteService.syncAttendees(shId, taskId, notify));
    }

    @GetMapping("/executors")
    @Operation(summary = "活动表决任务执行人列表")
    public Object executors(@RequestParam Long taskId, @RequestParam(required = false) Integer executeStatus, @RequestParam(required = false) String keyword, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size, @RequestShId Integer shId) {
        return ResponseUtil.ok(activityVoteService.pageTaskExecutors(shId, taskId, executeStatus, keyword, page, size));
    }
}
