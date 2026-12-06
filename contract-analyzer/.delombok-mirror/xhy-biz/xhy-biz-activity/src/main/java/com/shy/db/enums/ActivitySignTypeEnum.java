package com.shy.db.enums;

import java.io.Serializable;

/**
 * 签到打卡类型
 */
public enum ActivitySignTypeEnum implements Serializable {
    CLOSE(0, "关闭"), HAND(1, "手写签到"), PHOTO(2, "拍照打卡");
    private final Integer key;
    private final String desc;

    public static ActivitySignTypeEnum getByKey(Integer key) {
        for (ActivitySignTypeEnum value : values()) {
            if (value.key.equals(key)) {
                return value;
            }
        }
        return null;
    }

    public Integer getKey() {
        return this.key;
    }

    public String getDesc() {
        return this.desc;
    }

    private ActivitySignTypeEnum(final Integer key, final String desc) {
        this.key = key;
        this.desc = desc;
    }
}
