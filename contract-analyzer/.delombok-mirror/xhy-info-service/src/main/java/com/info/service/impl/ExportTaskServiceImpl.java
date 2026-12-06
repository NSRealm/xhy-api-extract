package com.info.service.impl;

import com.alibaba.fastjson.JSON;
import cn.hutool.core.exceptions.ValidateException;
import com.info.handler.TaskHandler;
import com.info.service.ExportTaskService;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ExportTaskBo;
import com.shy.common.client.ExportTaskClient;
import com.shy.common.enums.ExportTaskStatusEnum;
import com.shy.common.entity.ApiResult;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.SequenceUtils;
import com.shy.common.util.TokenUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@Service
public class ExportTaskServiceImpl implements ExportTaskService {

    @Resource
    private ExportTaskClient exportTaskClient;
    @Resource
    private TaskHandler taskHandler;
    @Resource
    private TokenUtils tokenUtils;

    @Override
    public void addTask(Integer shId, String reqParams, String exportTitle, TaskTypeEnum taskTypeEnum, HttpServletRequest request) {
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        ExportTaskBo task = new ExportTaskBo();
        task.setId(SequenceUtils.getLongSequence());
        task.setReqParams(reqParams);
        task.setType(taskTypeEnum.getType());
        task.setExportTitle(exportTitle);
        task.setShId(shId);
        task.setTaskStatus(ExportTaskStatusEnum.WAIT_DEAL.getStatus());
        task.setUserId(principal.getUserId());
        ApiResult<Object> result = exportTaskClient.addTask(task);
        if (result == null || !Integer.valueOf(0).equals(result.getErrno())) {
            throw new ValidateException(result == null ? "导出任务提交失败" : result.getErrmsg());
        }

        //调用任务处理方法
        taskHandler.beginDealTask();
    }

}
