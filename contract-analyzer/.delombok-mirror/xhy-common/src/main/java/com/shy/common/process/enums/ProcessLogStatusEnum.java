package com.shy.common.process.enums;

import org.apache.commons.lang3.StringUtils;

public enum ProcessLogStatusEnum {

    AUDITING(0, "审批中"),

    APPROVE(1, "通过"),

    REJECT(-1, "驳回");


    private final int type;

    private final String desc;

    ProcessLogStatusEnum(int type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public int getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    public static String getByType(Integer type, String auditResultType) {
        if(type != null){
            for (ProcessLogStatusEnum value : values()) {
                if (value.type == type) {
                    if (StringUtils.isNotBlank(auditResultType)) {
                        return value.getDesc() + "(" + auditResultType + ")";
                    }
                    return value.getDesc();
                }
            }
        }
        return null;
    }

}
