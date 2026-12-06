package com.shy.db.enums;

/**
 * 证书自动生图任务来源
 */
public enum CertAutoGenTaskSourceEnum {
    /**
     * 人工/即时（Console 批量生图、发证等）
     */
    MANUAL(0), /**
     * 会员证定时同步任务
     */
    MEMBER_CERT_SYNC(1);
    private final int code;

    CertAutoGenTaskSourceEnum(int code) {
        this.code = code;
    }

    public static int normalize(Integer taskSource) {
        if (taskSource == null) {
            return MANUAL.code;
        }
        if (taskSource == MEMBER_CERT_SYNC.code) {
            return MEMBER_CERT_SYNC.code;
        }
        return MANUAL.code;
    }

    public int getCode() {
        return this.code;
    }
}
