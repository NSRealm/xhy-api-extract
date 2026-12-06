package com.shy.common.enums;

/**
 * 报名审核状态
 */
public enum SignUpAuditStatusEnum {

    CANCEL(-2, "已取消"),

    REJECT(-1, "审核拒绝"),

    AUDITING(0, "待审核"),

    APPROVE(1, "审核通过"),

    IGNORE(2, "已忽略");

    private final int type;
    private final String desc;

    SignUpAuditStatusEnum(int type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public static SignUpAuditStatusEnum getByType(int type) {
        for (SignUpAuditStatusEnum item : SignUpAuditStatusEnum.values()) {
            if (item.getType() == type) {
                return item;
            }
        }
        return null;
    }

    public int getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

}
