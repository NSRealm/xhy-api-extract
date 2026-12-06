package com.shy.admin.task;

import org.apache.commons.lang3.StringUtils;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ScheduledFuture;
import java.util.function.Supplier;

/**
 * 独立调度器：配置变更时可 cancel 后按新 cron 立即重排。
 * 不使用共享 ScheduledTaskRegistrar，避免多个任务互相 destroy。
 */
public class DynamicCronScheduler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DynamicCronScheduler.class);
    private final String taskName;
    private final String cronPropertyKey;
    private final Supplier<String> cronSupplier;
    private final Runnable task;
    private final Environment environment;
    private final ThreadPoolTaskScheduler scheduler;
    private volatile ScheduledFuture<?> future;
    private volatile String scheduledCron;

    public DynamicCronScheduler(String taskName, String cronPropertyKey, Supplier<String> cronSupplier, Runnable task, Environment environment) {
        this.taskName = taskName;
        this.cronPropertyKey = cronPropertyKey;
        this.cronSupplier = cronSupplier;
        this.task = task;
        this.environment = environment;
        this.scheduler = new ThreadPoolTaskScheduler();
        this.scheduler.setPoolSize(1);
        this.scheduler.setThreadNamePrefix(taskName + "-");
        this.scheduler.setRemoveOnCancelPolicy(true);
        this.scheduler.initialize();
    }

    /**
     * 启动或按最新 cron 重新调度
     */
    public synchronized void schedule() {
        String cron = resolveCron();
        if (StringUtils.isBlank(cron)) {
            log.warn("【{}】cron 为空，跳过调度 property={}", taskName, cronPropertyKey);
            cancelFuture();
            scheduledCron = null;
            return;
        }
        if (future != null && !future.isCancelled() && Objects.equals(cron, scheduledCron)) {
            return;
        }
        cancelFuture();
        try {
            future = scheduler.schedule(task, new CronTrigger(cron));
            scheduledCron = cron;
            log.info("【{}】已按 cron 调度/重排 cron={}", taskName, cron);
        } catch (Exception e) {
            scheduledCron = null;
            log.error("【{}】cron 调度失败 cron={}", taskName, cron, e);
        }
    }

    /**
     * 配置刷新后：若本任务 cron 变更则立即重排
     */
    public void onEnvironmentChange(Set<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return;
        }
        boolean hit = keys.stream().anyMatch(k -> cronPropertyKey.equals(k) || k.endsWith(cronPropertyKey));
        if (!hit) {
            return;
        }
        String latest = resolveCron();
        if (Objects.equals(latest, scheduledCron)) {
            log.info("【{}】检测到配置刷新但 cron 未变化 cron={}", taskName, latest);
            return;
        }
        log.info("【{}】cron 变更，立即重排 old={} new={}", taskName, scheduledCron, latest);
        schedule();
    }

    private String resolveCron() {
        // Environment 在 EnvironmentChangeEvent 时已更新；优先读 Environment
        String fromEnv = environment.getProperty(cronPropertyKey);
        if (StringUtils.isNotBlank(fromEnv)) {
            return fromEnv.trim();
        }
        String fromSupplier = cronSupplier.get();
        return fromSupplier == null ? null : fromSupplier.trim();
    }

    private void cancelFuture() {
        if (future != null) {
            future.cancel(false);
            future = null;
        }
    }

    public void destroy() {
        cancelFuture();
        scheduler.shutdown();
    }
}
