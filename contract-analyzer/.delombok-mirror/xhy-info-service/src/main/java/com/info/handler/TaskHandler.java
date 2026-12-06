package com.info.handler;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.client.ExportTaskClient;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.template.AbstractExportTaskTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Component
public class TaskHandler extends AbstractExportTaskTemplate {

    public static String TASK_TODO_FLAG = "TASK_TODO_FALG_ARTICLE";
    @Resource
    private ExportTaskClient exportTaskClient;


    @Override
    protected List<ExportTaskBo> findToDo() {
        return exportTaskClient.findToDo(TaskTypeEnum.getImmediateTypes(getProjectName()));
    }

    public void updateTaskStatus(Long id, Integer taskStatus) {
        ExportTaskBo updateTask = new ExportTaskBo();
        updateTask.setId(id);
        updateTask.setTaskStatus(taskStatus);
        exportTaskClient.updateTask(updateTask);
    }

    @Override
    protected String getProjectName() {
        return "info";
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
