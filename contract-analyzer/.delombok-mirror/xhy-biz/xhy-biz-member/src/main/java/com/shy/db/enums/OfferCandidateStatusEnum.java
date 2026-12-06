package com.shy.db.enums;

/**
 * 任职候选状态
 */
public enum OfferCandidateStatusEnum {
    PENDING(0, "待候选"),
    PROMOTED(1, "已通过"),
    CANCELLED(2, "淘汰");

    private final int status;
    private final String desc;

    OfferCandidateStatusEnum(int status, String desc) {
        this.status = status;
        this.desc = desc;
    }

    public int getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }
}
