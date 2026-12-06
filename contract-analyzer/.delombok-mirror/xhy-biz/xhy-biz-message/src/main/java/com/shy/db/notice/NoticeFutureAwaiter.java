package com.shy.db.notice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * 通知结果（{@link NoticeResult}）的<b>有界等待</b>工具。
 *
 * <p>背景：{@code subscribeTemplateService.push(...)} 返回 {@code CompletableFuture}，多个业务链路在
 * <b>请求线程</b>上直接 {@code future.get()} 无限等待（2026-09-28 排查"异步池/请求线程被占满导致全站无响应"
 * 时发现）。通知链里有微信/短信/邮件等外部调用，一旦某个卡住，请求线程就被无限期占住，进而把
 * Undertow worker 吃光，表现为"服务连得上、不响应"（上游 Feign 只看到 Read timed out）。</p>
 *
 * <p>这里统一改成"有界等待 + 超时按未通知成功降级"：超时只记 WARN 并返回 {@code null}，
 * 由调用方按"未通知成功"处理，绝不阻塞请求线程。通知是<b>副作用</b>，绝不能让它决定业务请求的生死。</p>
 */
public final class NoticeFutureAwaiter {

    private static final Logger log = LoggerFactory.getLogger(NoticeFutureAwaiter.class);

    /**
     * 默认等待上限（秒）。取 30 秒的依据：通知链里微信接口走共享 restTemplate，其 socket 超时就是 30 秒，
     * 正常情况下 30 秒内必然有结果；再长对用户也没有意义（前端/nginx 早就断了）。
     */
    public static final long DEFAULT_TIMEOUT_SECONDS = 30L;

    private NoticeFutureAwaiter() {
    }

    /**
     * 有界等待通知结果。
     *
     * @param future 通知任务（可为 null，直接返回 null）
     * @param scene  业务现场描述，用于日志定位（如 "名片交换申请 shId=1, userId=2, targetId=3"）
     * @return 通知结果；超时/中断/执行异常一律返回 {@code null}，调用方需按"未通知成功"处理
     */
    public static NoticeResult await(CompletableFuture<NoticeResult> future, String scene) {
        return await(future, DEFAULT_TIMEOUT_SECONDS, scene);
    }

    /**
     * 有界等待通知结果（自定义超时）。
     */
    public static NoticeResult await(CompletableFuture<NoticeResult> future, long timeoutSeconds, String scene) {
        if (future == null) {
            return null;
        }
        try {
            return future.get(timeoutSeconds, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            log.warn("等待通知结果超时（{}秒），按未通知成功处理：{}", timeoutSeconds, scene);
        } catch (InterruptedException e) {
            // 恢复中断标记，不能把中断信号吞掉
            Thread.currentThread().interrupt();
            log.warn("等待通知结果被中断，按未通知成功处理：{}", scene);
        } catch (ExecutionException e) {
            log.warn("通知执行异常，按未通知成功处理：{}，原因：{}", scene,
                    e.getCause() == null ? e.getMessage() : e.getCause().getMessage());
        }
        return null;
    }
}
