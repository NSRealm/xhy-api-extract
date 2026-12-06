package com.shy.common.enums;

/**
 * 短信发送来源
 */
public enum SmsSendSourceEnum {
    /**
     * 业务自动触发（受自动触发短信开关控制）
     */
    AUTO(1), /**
     * 管理端人工触发（不受自动触发短信开关控制）
     */
    MANUAL(2), /**
     * 验证码发送（不受自动触发短信开关控制）
     */
    VERIFY(3);
    private final int type;

    SmsSendSourceEnum(int type) {
        this.type = type;
    }

    public int getType() {
        return this.type;
    }
}
