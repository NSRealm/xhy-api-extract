package com.shy.common.enums;

import java.io.Serializable;

public enum ActivityTagTypeEnum implements Serializable {
    ACTIVITY_TAG_TYPE_CATEGORY(1, "活动类型标签"), ACTIVITY_TAG_TYPE_IDENTITY(2, "活动身份标签");
    private final int key;
    private final String value;

    public int getKey() {
        return this.key;
    }

    public String getValue() {
        return this.value;
    }

    private ActivityTagTypeEnum(final int key, final String value) {
        this.key = key;
        this.value = value;
    }
}
