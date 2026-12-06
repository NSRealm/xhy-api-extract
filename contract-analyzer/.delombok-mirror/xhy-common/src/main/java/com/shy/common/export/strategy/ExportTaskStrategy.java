package com.shy.common.export.strategy;

import com.shy.common.bo.ExportTaskBo;

/**
 * 导出任务策略接口
 */
public interface ExportTaskStrategy {
    
    /**
     * 执行导出任务
     * 
     * @param task 任务对象
     * @return 导出文件URL
     * @throws Exception 执行异常
     */
    String execute(ExportTaskBo task) throws Exception;
    
    /**
     * 获取支持的任务类型
     * 
     * @return 任务类型
     */
    String getTaskType();
    
    /**
     * 是否支持指定的任务类型
     * 
     * @param taskType 任务类型
     * @return true支持，false不支持
     */
    default boolean supports(String taskType) {
        return getTaskType().equals(taskType);
    }
}
