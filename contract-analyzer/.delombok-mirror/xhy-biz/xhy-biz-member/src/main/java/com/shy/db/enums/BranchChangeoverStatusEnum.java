package com.shy.db.enums;

/**
 * 分支机构换届状态
 */
public enum BranchChangeoverStatusEnum {
    NORMAL(0, "正常"),
    CHANGING(1, "换届中");

    private final int status;
    private final String desc;

    BranchChangeoverStatusEnum(int status, String desc) {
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
