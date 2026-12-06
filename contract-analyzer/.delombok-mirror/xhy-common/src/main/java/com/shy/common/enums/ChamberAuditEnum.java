package com.shy.common.enums;

public enum ChamberAuditEnum {
    NOT_PASS("未通过", -1),
    PASS("审核通过", 1),
    NOT_AUDIT("未审核", 0);

    private final String desc;

    private final Integer type;

    ChamberAuditEnum(String desc, Integer type) {
        this.desc = desc;
        this.type = type;
    }

    public String getDesc() {
        return desc;
    }

    public Integer getType() {
        return type;
    }
}
