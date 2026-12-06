package com.declare.handler;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.client.ExportTaskClient;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.template.AbstractExportTaskTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Component("declareTaskHandler")
public class TaskHandler extends AbstractExportTaskTemplate {

    public static String TASK_TODO_FLAG = "TASK_TODO_FALG_DECLARE";
    @Resource
    private ExportTaskClient exportTaskClient;

    @Override
    protected List<ExportTaskBo> findToDo() {
        return exportTaskClient.findToDo(TaskTypeEnum.getImmediateTypes(getProjectName()));
    }

    @Override
    protected void updateTaskStatus(Long taskId, Integer status) {
        ExportTaskBo taskBo = new ExportTaskBo();
        taskBo.setId(taskId);
        taskBo.setTaskStatus(status);
        exportTaskClient.updateTask(taskBo);
    }

    @Override
    protected String getProjectName() {
        return "declare";
    }

    @Override
    protected String getRedisLockKey() {
        return TASK_TODO_FLAG;
    }

    @Override
    protected void updateTaskResult(ExportTaskBo task) {
        exportTaskClient.updateTask(task);
    }


}
