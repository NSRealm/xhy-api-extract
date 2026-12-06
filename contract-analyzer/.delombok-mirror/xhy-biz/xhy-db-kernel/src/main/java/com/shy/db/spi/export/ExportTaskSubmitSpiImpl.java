package com.shy.db.spi.export;

import com.shy.db.service.ExportTaskService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class ExportTaskSubmitSpiImpl implements ExportTaskSubmitSpi {

    @Resource
    private ExportTaskService exportTaskService;

    @Override
    public void addTask(Integer shId, String reqParams, String exportTitle, String taskType, Long userId) {
        exportTaskService.addTask(shId, reqParams, exportTitle, taskType, userId);
    }
}
