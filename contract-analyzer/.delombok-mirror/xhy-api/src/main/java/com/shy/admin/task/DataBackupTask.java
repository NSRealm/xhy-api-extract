package com.shy.admin.task;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.admin.config.TaskConfig;
import com.shy.common.dto.export.DataBackUpDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.JsonUtils;
import com.shy.db.entity.XhyExportTask;
import com.shy.db.service.DataBackupService;
import com.shy.db.service.ExportTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.environment.EnvironmentChangeEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 数据全量备份task
 * @author ：ZhaoYuhao
 * @date   ：2025/6/6 16:22
 */
@Component
public class DataBackupTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DataBackupTask.class);
    public static final String CRON_PROPERTY = "shy.task.allDataBackup.taskTime";
    @Autowired
    private DataBackupService dataBackupService;
    @Autowired
    private ExportTaskService exportTaskService;
    @Autowired
    private TaskConfig taskConfig;
    @Autowired
    private Environment environment;
    private DynamicCronScheduler cronScheduler;

    @PostConstruct
    public void init() {
        cronScheduler = new DynamicCronScheduler("数据全量备份", CRON_PROPERTY, taskConfig::getAllDataBackupTaskTime, this::executeTask, environment);
        cronScheduler.schedule();
    }

    @EventListener
    public void onEnvironmentChange(EnvironmentChangeEvent event) {
        if (cronScheduler != null) {
            cronScheduler.onEnvironmentChange(event.getKeys());
        }
    }

    @PreDestroy
    public void destroy() {
        if (cronScheduler != null) {
            cronScheduler.destroy();
        }
    }

    /**
     * 全量备份 业务逻辑
     */
    public void executeTask() {
        log.info("【数据全量备份】开始数据全量备份定时任务,当前cron {}", taskConfig.getAllDataBackupTaskTime());
        AtomicInteger sucNum = new AtomicInteger(0);
        AtomicInteger failNum = new AtomicInteger(0);
        //查询所有待处理任务
        List<XhyExportTask> taskList = exportTaskService.findToDoForUpdate(Collections.singletonList(TaskTypeEnum.ALL_DATA_BACKUP.getType()), taskConfig.getAllDataBackupBatchNum());
        while (CollUtil.isNotEmpty(taskList)) {
            log.info("【数据全量备份】当前批次获取到待处理任务数量：{}，每批次处理最大数量：{}", taskList.size(), taskConfig.getAllDataBackupBatchNum());
            dealTask(taskList, sucNum, failNum);
            taskList = exportTaskService.findToDoForUpdate(Collections.singletonList(TaskTypeEnum.ALL_DATA_BACKUP.getType()), taskConfig.getAllDataBackupBatchNum());
            ;
        }
        log.info("【数据全量备份】数据全量备份定时任务完成，成功数量：{}，失败数量：{}", sucNum.get(), failNum.get());
    }

    private void dealTask(List<XhyExportTask> taskList, AtomicInteger sucNum, AtomicInteger failNum) {
        for (XhyExportTask task : taskList) {
            try {
                DataBackUpDto exportDto = JsonUtils.jsonToPojo(task.getReqParams(), DataBackUpDto.class);
                dataBackupService.exportBackUp(exportDto, task.getId(), task.getUserId());
                sucNum.getAndIncrement();
            } catch (Exception e) {
                failNum.getAndIncrement();
                log.error("【数据全量备份】全量数据备份异常! taskId:{}, backUpDto:{}", task.getId(), task.getReqParams(), e);
                exportTaskService.failBackupTask(task.getId(), e instanceof ValidateException ? e.getMessage() : null);
            }
        }
    }
}
