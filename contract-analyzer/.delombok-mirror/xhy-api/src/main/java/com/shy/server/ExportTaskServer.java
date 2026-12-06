package com.shy.server;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.entity.ApiResult;
import com.shy.db.service.ExportTaskService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/server/exportTask")
public class ExportTaskServer {

    @Resource
    private ExportTaskService exportTaskService;

    @PostMapping("/addTask")
    public ApiResult<Void> addTask(@RequestBody ExportTaskBo exportTaskDto) {
        exportTaskService.addTask(exportTaskDto.getShId(), exportTaskDto.getReqParams(), exportTaskDto.getExportTitle(),
                exportTaskDto.getType(), exportTaskDto.getUserId());
        return ApiResult.ok();
    }

    @PostMapping("/updateTask")
    public void updateTask(@RequestBody ExportTaskBo exportTaskDto) {
        exportTaskService.updateTask(exportTaskDto);
    }

    @PostMapping("/updateUploadSize")
    public void updateUploadSize(@RequestParam Long taskId, @RequestParam Long fileSize) {
        exportTaskService.updateUploadSize(taskId, fileSize);
    }

    @GetMapping("findToDo")
    List<ExportTaskBo> findToDo(@RequestParam List<String> types){
        return exportTaskService.findToDo(types);
    }


}
