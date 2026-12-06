package com.shy.common.process.enums;

public enum ProcessStatusEnum {
    AUDITING(0, "审批中"), APPROVE(1, "通过"), REJECT(-1, "驳回"), CANCEL(-2, "未通过");
    private final int type;
    private final String desc;

    ProcessStatusEnum(int type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public static ProcessStatusEnum getByType(Integer type) {
        if (type != null) {
            for (ProcessStatusEnum value : values()) {
                if (value.type == type) {
                    return value;
                }
            }
        }
        return null;
    }

    public int getType() {
        return this.type;
    }

    public String getDesc() {
        return this.desc;
    }
}
