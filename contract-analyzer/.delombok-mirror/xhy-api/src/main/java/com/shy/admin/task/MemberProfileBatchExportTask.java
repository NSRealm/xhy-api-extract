package com.shy.admin.task;

import cn.hutool.core.collection.CollUtil;
import com.shy.admin.config.TaskConfig;
import com.shy.common.bo.ExportTaskBo;
import com.shy.common.enums.ExportTaskStatusEnum;
import com.shy.common.exception.BizException;
import com.shy.common.export.TaskTypeEnum;
import com.shy.db.entity.XhyExportTask;
import com.shy.db.service.ExportTaskService;
import com.shy.db.service.MemberProfileExportService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.environment.EnvironmentChangeEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 会员信息表「批量导出」定时任务。
 *
 * <p>与 {@link DataBackupTask} 同一套路：白天提交只入库（状态=待处理），凌晨由定时任务批量领取执行。
 * 原因：批量导出是一人一份 PDF + 图片/附件打包，重 CPU 且耗时长，放在白天的即时导出线程里
 * （{@code heavyTaskExecutor} 只有 2 个核、且即时任务还有 600 秒的处理锁）会拖慢其它 30 多种导出。</p>
 *
 * <p>领取用 {@code findToDoForUpdate}：事务内 select for update 后置「定时任务处理中」，多实例不会重复领。</p>
 */
@Component
public class MemberProfileBatchExportTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberProfileBatchExportTask.class);
    public static final String CRON_PROPERTY = "shy.task.memberProfileBatchExport.taskTime";
    public static final String RECOVER_CRON_PROPERTY = "shy.task.memberProfileBatchExport.recoverTime";
    /**
     * 单次执行的时间预算：跑不完的留到下一次调度，避免从凌晨一路跑进白天业务时段
     */
    private static final long TIME_BUDGET_MILLIS = 4L * 3600 * 1000;
    /**
     * 「打包中/定时任务处理中」超过这么多小时视为卡死（发布、重启、打包回调丢失）
     */
    private static final int STALE_HOURS = 6;
    /**
     * 需要回收的任务类型：单份与批量都可能卡在「文件打包中」
     */
    private static final List<String> PROFILE_EXPORT_TYPES = Collections.unmodifiableList(Arrays.asList(TaskTypeEnum.MEMBER_PROFILE_EXPORT.getType(), TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType()));
    @Autowired
    private MemberProfileExportService memberProfileExportService;
    @Autowired
    private ExportTaskService exportTaskService;
    @Autowired
    private TaskConfig taskConfig;
    @Autowired
    private Environment environment;
    private DynamicCronScheduler cronScheduler;
    /**
     * 每小时回收一次卡死任务：单份导出也会卡在「文件打包中」，不能只靠夜间那次批量任务顺带回收
     */
    private DynamicCronScheduler recoverScheduler;

    @PostConstruct
    public void init() {
        cronScheduler = new DynamicCronScheduler("会员信息表批量导出", CRON_PROPERTY, taskConfig::getMemberProfileBatchExportTaskTime, this::executeTask, environment);
        cronScheduler.schedule();
        recoverScheduler = new DynamicCronScheduler("导出任务卡死回收", RECOVER_CRON_PROPERTY, taskConfig::getMemberProfileBatchExportRecoverTime, this::recoverStaleTasks, environment);
        recoverScheduler.schedule();
    }

    @EventListener
    public void onEnvironmentChange(EnvironmentChangeEvent event) {
        if (cronScheduler != null) {
            cronScheduler.onEnvironmentChange(event.getKeys());
        }
        if (recoverScheduler != null) {
            recoverScheduler.onEnvironmentChange(event.getKeys());
        }
    }

    @PreDestroy
    public void destroy() {
        if (cronScheduler != null) {
            cronScheduler.destroy();
        }
        if (recoverScheduler != null) {
            recoverScheduler.destroy();
        }
    }

    /**
     * 回收卡在「打包中 / 定时任务处理中」超过 {@value #STALE_HOURS} 小时的任务。
     * <p>结果对象还在的算成功（文件其实已产出，只是回调没来），否则置失败并写原因。</p>
     */
    public void recoverStaleTasks() {
        try {
            int recovered = exportTaskService.recoverStaleExportTasks(PROFILE_EXPORT_TYPES, STALE_HOURS);
            if (recovered > 0) {
                log.warn("【导出任务回收】回收 {} 个卡死超过 {} 小时的任务", recovered, STALE_HOURS);
            }
        } catch (Exception e) {
            // 回收失败不能影响下一次调度
            log.error("【导出任务回收】执行失败", e);
        }
    }

    /**
     * 领取并处理待办任务：每批最多 batchNum 个，处理完继续领，直到队列为空或到时间预算。
     * 当天跑不完的留到下一次调度，不阻塞彼此。
     */
    public void executeTask() {
        String taskType = TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType();
        // 先回收上一轮卡死的任务：领取条件只认「待处理」，不回收就永远不会再有进展
        recoverStaleTasks();
        Integer configuredBatchNum = taskConfig.getMemberProfileBatchExportBatchNum();
        int batchNum = configuredBatchNum == null || configuredBatchNum < 1 ? 5 : configuredBatchNum;
        long deadline = System.currentTimeMillis() + TIME_BUDGET_MILLIS;
        log.info("【会员信息表批量导出】定时任务开始，每批最多 {} 个任务", batchNum);
        AtomicInteger success = new AtomicInteger(0);
        AtomicInteger failed = new AtomicInteger(0);
        List<XhyExportTask> tasks = exportTaskService.findToDoForUpdate(Collections.singletonList(taskType), batchNum);
        while (CollUtil.isNotEmpty(tasks)) {
            log.info("【会员信息表批量导出】本批领取 {} 个任务", tasks.size());
            int processed = 0;
            try {
                for (int i = 0; i < tasks.size(); i++) {
                    // 预算按任务粒度判断：一批 5 个、单个批量可能十几分钟，只在批间判断会整整超出一批的时长
                    if (System.currentTimeMillis() >= deadline) {
                        int released = releaseRemaining(tasks.subList(i, tasks.size()));
                        log.warn("【会员信息表批量导出】已达单次执行时间预算（{} 小时），已出件 {} 个、失败 {} 个，{} 个未处理任务退回待处理", TIME_BUDGET_MILLIS / 3600000L, success.get(), failed.get(), released);
                        return;
                    }
                    dealTask(tasks.get(i), success, failed);
                    processed = i + 1;
                }
            } catch (Throwable t) {
                // Error（例如超大图片解码 OOM）或未捕获异常：把本批剩余任务退回待处理，
                // 否则它们会一直停在「定时任务处理中」，只能等 6 小时后的回收兜底
                log.error("【会员信息表批量导出】本批处理中断，剩余任务退回待处理", t);
                releaseRemaining(tasks.subList(processed, tasks.size()));
                return;
            }
            tasks = exportTaskService.findToDoForUpdate(Collections.singletonList(taskType), batchNum);
        }
        log.info("【会员信息表批量导出】定时任务结束，已提交出件 {} 个，失败 {} 个", success.get(), failed.get());
    }

    /**
     * 把本批还没处理的任务退回「待处理」：到点退出时不退回，它们会一直停在
     * 「定时任务处理中」，只能等 6 小时后的回收兜底。
     */
    private int releaseRemaining(List<XhyExportTask> remaining) {
        int released = 0;
        for (XhyExportTask task : remaining) {
            try {
                XhyExportTask update = new XhyExportTask();
                update.setId(task.getId());
                update.setTaskStatus(ExportTaskStatusEnum.WAIT_DEAL.getStatus());
                update.setUpdateTime(new Date());
                exportTaskService.updateTask(update);
                released++;
            } catch (Exception e) {
                log.error("【会员信息表批量导出】退回待处理失败 taskId={}", task.getId(), e);
            }
        }
        return released;
    }

    /**
     * 单个任务：出件 → 先落库结果地址 → 状态交给 COS 打包回调。
     */
    private void dealTask(XhyExportTask task, AtomicInteger success, AtomicInteger failed) {
        try {
            String url = memberProfileExportService.export(task.trans2Bo());
            if (StringUtils.isBlank(url)) {
                // 出件逻辑正常不会返回空地址；真为空就别当成功，否则任务会成为「成功但没下载链接」
                throw new BizException("生成文件地址为空，请稍后重试");
            }
            ExportTaskBo result = new ExportTaskBo();
            result.setId(task.getId());
            result.setResult(url);
            // zip 由后端自己拼好再上传，出件返回时文件已在 COS 上，直接置成功（不再等 COS 打包回调）；
            // errorMsg 传空串是为了清掉历史失败/回收写入的原因（selective 更新会跳过 null，清不掉旧值）
            result.setTaskStatus(ExportTaskStatusEnum.SUCCESS.getStatus());
            result.setErrorMsg("");
            saveResult(result, url);
            // 定时任务链路不经过导出模板，这里补一次「附件大小」回填，否则列表里一直是 0.0KB
            exportTaskService.fillAttachmentSize(task.getId(), url);
            success.incrementAndGet();
        } catch (Throwable e) {
            // 捕 Throwable：单张坏图解码可能抛 OutOfMemoryError，只捕 Exception 会让整批后续任务一起停摆
            failed.incrementAndGet();
            log.error("【会员信息表批量导出】任务执行失败 taskId={}", task.getId(), e);
            ExportTaskBo fail = new ExportTaskBo();
            fail.setId(task.getId());
            // errorMsg 非空时 updateTask 会把状态置为失败；NPE 这类没有 message 的异常也要给出原因。
            // error_msg 是 varchar(255)，这里截到 200，避免超长导致这条落库再失败、任务停在「处理中」
            String reason = StringUtils.defaultIfBlank(e.getMessage(), e.getClass().getSimpleName());
            fail.setErrorMsg(reason.length() > 200 ? reason.substring(0, 200) + "…" : reason);
            try {
                exportTaskService.updateTask(fail);
            } catch (Exception updateException) {
                // 失败落库本身再抛异常会冲出 for 循环，把本批其它已领取的任务一起卡在 status=3
                log.error("【会员信息表批量导出】失败状态落库异常 taskId={}", task.getId(), updateException);
            }
        }
    }

    /**
     * 结果地址落库：失败重试一次。
     * zip 已在 COS 生成，地址丢了就会出现「任务成功但下载链接为空」，重试成本远低于让用户重提。
     */
    private void saveResult(ExportTaskBo result, String url) {
        try {
            exportTaskService.updateTask(result);
        } catch (Exception e) {
            log.error("【会员信息表批量导出】结果地址落库失败，重试一次 taskId={} url={}", result.getId(), url, e);
            exportTaskService.updateTask(result);
        }
    }
}
