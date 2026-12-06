package com.declare.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.declare.handler.TaskHandler;
import com.declare.service.ExportTaskService;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ExportTaskBo;
import com.shy.common.client.ExportTaskClient;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.entity.ApiResult;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 导出任务service实现类
 * @author ：ZhaoYuhao
 * @date   ：2025/10/30 14:38
 */
@Service
public class ExportTaskServiceImpl implements ExportTaskService {

    @Resource
    private ExportTaskClient exportTaskClient;
    @Resource(name = "declareTaskHandler")
    private TaskHandler taskHandler;

    /**
     * 添加导出任务
     */
    @Override
    public Boolean addExportTask(Integer shId, TaskTypeEnum taskTypeEnum, String exportTitle, String reqParams, XhyPrincipal principal){
        ExportTaskBo taskDto = new ExportTaskBo();
        taskDto.setType(taskTypeEnum.getType());
        taskDto.setExportTitle(exportTitle);
        taskDto.setReqParams(reqParams);
        taskDto.setShId(shId);
        taskDto.setUserId(principal.getUserId());
        ApiResult<Object> result = exportTaskClient.addTask(taskDto);
        if (result == null || !Integer.valueOf(0).equals(result.getErrno())) {
            throw new ValidateException(result == null ? "导出任务提交失败" : result.getErrmsg());
        }

        //调用任务处理方法
        taskHandler.beginDealTask();

        return true;
    }

}
