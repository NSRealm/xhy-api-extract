package com.shy.common.util;

/**
 * 外部 HTTP 调用的统一超时常量（毫秒）。
 *
 * <p><b>为什么必须有超时</b>：Hutool 的 {@code HttpUtil.get/post/downloadBytes} 等便捷方法默认**不设超时**
 * （{@code HttpGlobalConfig.timeout = -1}），一旦外部依赖（微信、短信通道、支付网关、COS 兜底下载）不响应，
 * 调用线程会无限期挂住。2026-09-24 线上"异步线程池被占满 / 请求无响应"排查时确认了这条链路：
 * 通知链与文档生成都在这些调用上被拖死。</p>
 *
 * <p><b>用法</b>：一律用显式的 {@code HttpRequest.xxx(url).timeout(HttpTimeout.XXX_MS)} 形式，
 * 不要再用 {@code HttpUtil.xxx(...)} 便捷方法（它没有超时入口）。{@code timeout(ms)} 会同时设置建连与读取超时。</p>
 */
public final class HttpTimeout {

    /** 一般外部 API（微信、短信、高德、企业信息查询、支付网关等）：建连与读取各 10 秒 */
    public static final int SHORT_API_MS = 10_000;

    /** 文件下载（COS 兜底下载、PDF/图片、模板）：30 秒，与 COS SDK 默认 socket 超时同量级 */
    public static final int FILE_MS = 30_000;

    /** 等待并行子任务（CountDownLatch）：60 秒，够慢任务收尾，又不至于把线程占死 */
    public static final int PARALLEL_WAIT_MS = 60_000;

    private HttpTimeout() {
    }
}
