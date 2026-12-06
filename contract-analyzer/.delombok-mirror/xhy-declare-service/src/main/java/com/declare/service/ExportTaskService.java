package com.declare.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.export.TaskTypeEnum;

/**
 * 导出任务service
 * @author ：ZhaoYuhao
 * @date   ：2025/10/30 14:37
 */
public interface ExportTaskService {

    /**
     * 添加导出任务
     */
    Boolean addExportTask(Integer shId, TaskTypeEnum taskTypeEnum, String exportTitle, String reqParams, XhyPrincipal principal);

}
