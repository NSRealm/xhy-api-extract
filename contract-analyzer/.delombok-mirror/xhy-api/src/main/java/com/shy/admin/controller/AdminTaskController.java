package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyTask;
import com.shy.db.service.TaskService;
import com.shy.db.vo.ReceiptVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @date 2025/1/7
 * @desc
 */
@RestController
@RequestMapping("/admin/task")
@Tag(name= "会员任务api")
public class AdminTaskController {

    @Autowired
    private TaskService taskService;

    @GetMapping("taskList")
    @Operation(summary = "任务列表")
    public Object taskList(@RequestShId Integer shId, String title, @RequestParam Integer page, @RequestParam Integer size){
        Map<String, Object> taskList = taskService.taskList(shId, title, page, size);
        return ResponseUtil.ok(taskList);
    }

    @GetMapping("detail")
    @Operation(summary = "任务详情")
    public Object taskDetail(@RequestParam Long id, @RequestShId Integer shId){
        XhyTask task = taskService.taskDetail(id, shId);
        return ResponseUtil.ok(task);
    }

    @PostMapping("create")
    @Operation(summary = "创建任务")
    public Object createTask(@RequestBody @Validated XhyTask task){
        taskService.createTask(task);
        return ResponseUtil.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除任务")
    public Object deleteTask(@RequestParam List<Long> ids, @RequestShId Integer shId){
        taskService.deleteTask(ids, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateTakTitle")
    @Operation(summary = "修改任务标题")
    public Object updateTakTitle(@RequestParam  Long id, @RequestParam String title, @RequestShId Integer shId){
        taskService.updateTakTitle(id, title, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateStartTime")
    @Operation(summary = "修改任务开始时间")
    public Object updateStartTime(@RequestParam  Long id, @RequestParam(required = false) Date startTime, @RequestShId Integer shId){
        taskService.updateStartTime(id, startTime, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateEndTime")
    @Operation(summary = "修改任务结束时间")
    public Object updateEndTime(@RequestParam  Long id, @RequestParam Date endTime, @RequestShId Integer shId){
        taskService.updateEndTime(id, endTime, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("executorList")
    @Operation(summary = "任务接收人列表", parameters = {
            @Parameter(name = "taskId", description = "任务id"),
            @Parameter(name = "memberName", description = "接收人名称,搜索"),
            @Parameter(name = "executeStatus", description = "完成状态 0 未完成 1 已完成"),
    })
    public Object executorList(@RequestShId Integer shId, @RequestParam Long taskId, String memberName, @RequestParam Boolean executeStatus,
                               @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> map = taskService.executorList(shId, taskId, memberName, executeStatus, page, size);
        return ResponseUtil.ok(map);
    }

    @PostMapping("executorDetail")
    @Operation(summary = "任务执行详情")
    public Object executorDetail(@RequestParam  Long executorId, @RequestShId Integer shId){
        return ResponseUtil.ok(taskService.executorDetail(executorId, shId));
    }

    @PostMapping("noticeAll")
    @Operation(summary = "一键通知未完成会员",parameters = {
            @Parameter(name = "taskId", description = "任务id"),
            @Parameter(name = "userType", description = "需要通知的人员类型  1 负责人 3 联络人，都通知不传")
    })
    public Object noticeAll(@RequestShId Integer shId,@RequestParam Long taskId, Integer userType){
        taskService.noticeAll(shId, taskId, userType);
        return ResponseUtil.ok();
    }

    @PostMapping("noticeSingle")
    @Operation(summary = "单独通知某个会员")
    public Object noticeSingle(@RequestShId Integer shId, @RequestParam Long executorId, Integer userType) {
        taskService.noticeSingle(shId, executorId, userType);
        return ResponseUtil.ok();
    }

    @PostMapping("noticeBatch")
    @Operation(summary = "批量通知勾选的执行人", parameters = {
            @Parameter(name = "taskId", description = "任务id"),
            @Parameter(name = "executorIds", description = "勾选的执行人记录id"),
    })
    public Object noticeBatch(@RequestShId Integer shId, @RequestParam Long taskId,
                              @RequestParam List<Long> executorIds) {
        return ResponseUtil.ok(taskService.noticeBatch(shId, taskId, executorIds));
    }

    @GetMapping("messageRecord")
    @Operation(summary = "消息通知记录")
    public Object messageRecord(@RequestShId Integer shId, @RequestParam Long executorId) {
        List<ReceiptVO> messageRecord = taskService.messageRecord(shId, executorId);
        return ResponseUtil.ok(messageRecord);
    }
}
