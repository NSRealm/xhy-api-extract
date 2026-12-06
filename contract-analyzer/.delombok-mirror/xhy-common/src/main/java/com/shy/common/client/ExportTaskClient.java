package com.shy.common.client;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.entity.ApiResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "xhy-api", contextId = "exportTaskClient", path = "/server/exportTask")
public interface ExportTaskClient {

    @PostMapping("addTask")
    ApiResult<Object> addTask(@RequestBody ExportTaskBo exportTaskDto);

    @PostMapping("updateTask")
    void updateTask(@RequestBody ExportTaskBo exportTaskDto);

    @PostMapping("updateUploadSize")
    void updateUploadSize(@RequestParam Long taskId, @RequestParam Long fileSize);

    @GetMapping("findToDo")
    List<ExportTaskBo> findToDo(@RequestParam List<String> types);

}
