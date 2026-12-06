package com.shy.db.spi.export;

/**
 * 异步导出任务提交（实现留装配层 xhy-db）
 */
public interface ExportTaskSubmitSpi {

    void addTask(Integer shId, String reqParams, String exportTitle, String taskType, Long userId);
}
