package com.shy.db.enums;

public enum ChamberAutoSendEnum {
    OPEN(1, "开启"),

    CLOSE(0, "关闭");


    private Integer type;

    private String desc;

    ChamberAutoSendEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }
}
