package com.shy.wx.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${minaCp.name}/wx/task")
public class WxTaskController {

    @Autowired
    private TaskService taskService;

    @PostMapping("executorDetail")
    @Operation(summary = "任务执行详情")
    public Object executorDetail(@RequestParam Long executorId){
        return ResponseUtil.ok(taskService.executorDetail(executorId));
    }

}
