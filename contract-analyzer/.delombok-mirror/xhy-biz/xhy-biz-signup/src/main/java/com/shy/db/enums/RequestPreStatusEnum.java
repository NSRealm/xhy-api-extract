package com.shy.db.enums;

/**
 * 单位预报名 request_pre 状态
 */
public enum RequestPreStatusEnum {
    PENDING(0, "预报名待单位审核"), REJECTED(1, "单位已拒绝"), BATCHED(2, "已纳入批次"), CANCELLED(3, "用户取消");
    private final int status;
    private final String desc;

    RequestPreStatusEnum(int status, String desc) {
        this.status = status;
        this.desc = desc;
    }

    public static String getDescByStatus(Integer status) {
        if (status == null) {
            return "";
        }
        for (RequestPreStatusEnum value : values()) {
            if (value.status == status) {
                return value.desc;
            }
        }
        return "";
    }

    public int getStatus() {
        return this.status;
    }

    public String getDesc() {
        return this.desc;
    }
}
