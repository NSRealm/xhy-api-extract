package com.shy.db.service.impl.spi;

import com.shy.common.bo.TaskExecutorLinkBo;
import com.shy.db.entity.XhyTask;
import com.shy.db.service.TaskService;
import com.shy.db.spi.task.TaskExecutorReadSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
@Service
public class TaskExecutorReadSpiImpl implements TaskExecutorReadSpi {

    @Autowired
    private TaskService taskService;

    @Override
    public Map<Long, TaskExecutorLinkBo> getTaskLinkByExecutorIds(List<Long> taskExecutorIds) {
        if (taskExecutorIds == null || taskExecutorIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, XhyTask> taskMap = taskService.getTaskMapByExecutorIds(taskExecutorIds);
        if (taskMap == null || taskMap.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, TaskExecutorLinkBo> out = new LinkedHashMap<>();
        for (Map.Entry<Long, XhyTask> e : taskMap.entrySet()) {
            XhyTask t = e.getValue();
            if (t == null) {
                continue;
            }
            TaskExecutorLinkBo bo = new TaskExecutorLinkBo();
            bo.setLinkType(t.getLinkType());
            bo.setLinkId(t.getLinkId());
            out.put(e.getKey(), bo);
        }
        return out;
    }
}
