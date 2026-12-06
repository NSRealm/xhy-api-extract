package com.shy.db.enums;

/**
 * 协会搭建进度：未开始、配置中、已配置、无需配置
 */
public enum ChamberBuildStatusEnum {
    NOT_STARTED(0, "未开始"), IN_PROGRESS(1, "配置中"), CONFIGURED(2, "已配置"), NOT_REQUIRED(3, "无需配置");
    private final int code;
    private final String desc;

    ChamberBuildStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static ChamberBuildStatusEnum of(Integer code) {
        if (code == null) {
            return NOT_STARTED;
        }
        for (ChamberBuildStatusEnum item : values()) {
            if (item.code == code) {
                return item;
            }
        }
        return NOT_STARTED;
    }

    public int getCode() {
        return this.code;
    }

    public String getDesc() {
        return this.desc;
    }
}
