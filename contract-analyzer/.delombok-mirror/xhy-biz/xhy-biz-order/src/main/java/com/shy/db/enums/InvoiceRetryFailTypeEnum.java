package com.shy.db.enums;

/**
 * 自动开票失败类型（对应 xhy_invoice_retry.fail_type）。
 * 只有「需重新授权」与「临时异常」会进重试队列；信息错误、配置问题重试也开不出来，不入队。
 */
public enum InvoiceRetryFailTypeEnum {
    /**
     * 需重新授权：开票账号登录态失效，等人工恢复授权后再重跑（不按次数重试）
     */
    AUTH(1, "需重新授权"), /**
     * 临时异常：税局/网络/第三方抖动，按退避重试
     */
    TRANSIENT(2, "临时异常");
    private final int code;
    private final String desc;

    InvoiceRetryFailTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static InvoiceRetryFailTypeEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (InvoiceRetryFailTypeEnum value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        return null;
    }

    public int getCode() {
        return this.code;
    }

    public String getDesc() {
        return this.desc;
    }
}
