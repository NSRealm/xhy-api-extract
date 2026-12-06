package com.shy.db.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 回执消息「每人一篇正文」上传 COS 的专用线程池。
 * <p>
 * 背景（2026-10-09）：Excel 模板消息里每个收件人的正文各不相同，一篇正文一次 COS PUT。1000 人的名单串行上传
 * 要 1 分钟以上，而前端 axios 默认 60 秒就断开连接（DevTools 显示 canceled），用户以为发送失败、服务端其实还在跑；
 * 改成有界并发上传后降到 10 秒级。
 * <p>
 * 为什么不复用已有的池：
 * <ul>
 *     <li>{@code taskExecutor}（xhy-common ThreadPoolConfig 的默认池）承载通知推送 / {@code @Async} / 事件监听，
 *         被一个长耗时的批量上传占满会拖慢通知；</li>
 *     <li>{@code heavyTaskExecutor} 的并发被刻意压到 core=2 / max=3（注释写明是"上次故障的放大器"），并发上不去，
 *         达不到提速效果。</li>
 * </ul>
 */
@Configuration
public class MessageContentUploadConfig {

    /**
     * 并发上传数（默认 12）。
     * <p>纯 I/O 等待，不吃 CPU；按 COS 出口带宽与限流情况可在 Nacos 用
     * {@code shy.message.content-upload.threads} 调整（调大前先确认没有触发 COS 限流）。
     */
    @Value("${shy.message.content-upload.threads:12}")
    private int uploadThreads;

    /** 队列容量（默认 5000）：等于导入名单上限，保证一次批量发送不会被拒绝 */
    @Value("${shy.message.content-upload.queue-capacity:5000}")
    private int uploadQueueCapacity;

    @Bean("messageContentUploadExecutor")
    public ThreadPoolTaskExecutor messageContentUploadExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // core = max：并发数固定可控，不随队列堆积临时扩容（避免把出口带宽打满）
        executor.setCorePoolSize(uploadThreads);
        executor.setMaxPoolSize(uploadThreads);
        executor.setQueueCapacity(uploadQueueCapacity);
        executor.setThreadNamePrefix("message-content-upload-");
        // 兜底：队列真被填满时由调用线程执行 —— 宁可慢一点，也不能丢掉正文上传（丢了这个收件人就没有正文）
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 发布/重启时等在途上传跑完，别把正在进行的正文上传掐断（掐断会让这一批整体失败）
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }
}
