package com.shy.db.handler;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.enums.ExportTaskStatusEnum;
import com.shy.common.export.TaskTypeEnum;
import com.shy.db.dao.XhyExportTaskMapper;
import com.shy.db.entity.XhyExportTask;
import com.shy.common.export.template.AbstractExportTaskTemplate;
import com.shy.db.util.ZPExample;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 导出任务处理器（重构后）
 */
@Component
public class ExportTaskHandler extends AbstractExportTaskTemplate {


    @Resource
    private XhyExportTaskMapper taskMapper;

    public static String TASK_TODO_FLAG = "TASK_TODO_FLAG";

    /**
     * 查找待处理任务
     */
    protected List<ExportTaskBo> findToDo() {
        ZPExample example = new ZPExample(XhyExportTask.class);
        example.and()
                .andEqualTo("taskStatus", ExportTaskStatusEnum.WAIT_DEAL.getStatus())
                .andEqualTo("deleted", 0)
                .andIn("type", TaskTypeEnum.getImmediateTypes(getProjectName()));
        return taskMapper.selectByExample(example).stream().map(XhyExportTask::trans2Bo).collect(Collectors.toList());
    }

    protected void updateTaskStatus(Long taskId, Integer status) {
        XhyExportTask exportTask = new  XhyExportTask();
        exportTask.setId(taskId);
        exportTask.setTaskStatus(status);
        taskMapper.updateByPrimaryKeySelective(exportTask);
    }

    @Override
    protected String getProjectName() {
        return "api";
    }

    @Override
    protected String getRedisLockKey() {
        return TASK_TODO_FLAG;
    }

    @Override
    protected void updateTaskResult(ExportTaskBo task) {
        XhyExportTask exportTask = new  XhyExportTask();
        BeanUtils.copyProperties(task, exportTask);
        taskMapper.updateByPrimaryKeySelective(exportTask);
    }
}
