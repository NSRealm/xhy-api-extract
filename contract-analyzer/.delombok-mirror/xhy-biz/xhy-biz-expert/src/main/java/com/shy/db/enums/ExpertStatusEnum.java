package com.shy.db.enums;

import java.io.Serializable;

/**
 * 专家状态枚举类
 */
public enum ExpertStatusEnum implements Serializable {
    NORMAL(0, "正常"), DEPART(1, "离库");
    private final Integer key;
    private final String desc;

    public Integer getKey() {
        return this.key;
    }

    public String getDesc() {
        return this.desc;
    }

    private ExpertStatusEnum(final Integer key, final String desc) {
        this.key = key;
        this.desc = desc;
    }
}
