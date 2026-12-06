package com.shy.common.enums;

public enum FileTypeEnum {
    IMAGE(0, "图片"),
    VIDEO(1, "视频"),
    OTHER(2, "其他");

    private Integer type;

    private String desc;

    FileTypeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
