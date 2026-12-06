package com.shy.db.spi.task;

import com.shy.common.bo.TaskExecutorLinkBo;

import java.util.List;
import java.util.Map;

/**
 * 任务执行人关联任务跳转信息只读 SPI（避免 message 域直接依赖 TaskService）。
 */
public interface TaskExecutorReadSpi {

    /**
     * @param taskExecutorIds 任务执行人主键（xhy_task_executor.id）
     * @return executorId -&gt; 对应任务的 linkType/linkId
     */
    Map<Long, TaskExecutorLinkBo> getTaskLinkByExecutorIds(List<Long> taskExecutorIds);
}
