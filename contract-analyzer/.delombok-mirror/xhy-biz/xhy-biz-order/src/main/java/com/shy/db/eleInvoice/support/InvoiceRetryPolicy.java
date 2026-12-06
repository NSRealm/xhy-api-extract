package com.shy.db.eleInvoice.support;

/**
 * 自动开票失败重试的策略参数（集中一处，便于按线上效果调整）。
 * 口径见设计说明书：临时异常 5 次退避、需授权类等授权恢复、探不到授权态慢速兜底。
 */
public final class InvoiceRetryPolicy {

    private InvoiceRetryPolicy() {
    }

    /**
     * 临时异常退避（分钟）：第 1~5 次自动重试分别在 1、3、10、30、60 分钟后执行。
     * 下标即"已重试次数"，首次失败后的排期由登记逻辑给 1 分钟。
     */
    public static final int[] TRANSIENT_BACKOFF_MINUTES = {1, 3, 10, 30, 60};

    /** 临时异常最多自动重试次数（不含首次失败），达到即停止、转人工 */
    public static final int MAX_TRANSIENT_RETRY = 5;

    /** 需授权类的授权态探测间隔（分钟）：只有探测确认已恢复才重新提交，不做无意义重试 */
    public static final int AUTH_PROBE_INTERVAL_MINUTES = 10;

    /** 需授权类最长等待（天）：到期仍未恢复则停止自动重试（记录保持开票失败，可人工开票） */
    public static final int AUTH_EXPIRE_DAYS = 7;

    /** 探不到授权态（第三方无探测能力/接口异常）时的慢速兜底间隔（分钟） */
    public static final int AUTH_UNKNOWN_INTERVAL_MINUTES = 60;

    /** 探不到授权态时的轮次上限：约 24 小时，之后停止自动重试 */
    public static final int AUTH_UNKNOWN_MAX_ROUNDS = 24;

    /** 提交成功后进入"确认观察窗"的时长（分钟）：需覆盖确认阶段 10 分钟的等待出票上限 */
    public static final int CONFIRM_WATCH_MINUTES = 15;

    /** 定时任务单轮扫描上限：控制单轮第三方调用量与执行时长 */
    public static final int SCAN_BATCH_SIZE = 50;

    /** 单协会单轮最多重提的需授权单数：授权恢复后避免一次性打满第三方 */
    public static final int AUTH_ATTEMPT_PER_TENANT = 20;

    /** 执行抢占租约（分钟）：执行期间其它调度不得重复处理同一行 */
    public static final int CLAIM_LEASE_MINUTES = 5;

    /** 失败原因入库长度上限（与 xhy_invoice_retry.last_reason 的 varchar(500) 对齐） */
    public static final int REASON_MAX_LENGTH = 500;
}
