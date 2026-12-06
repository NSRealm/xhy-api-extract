package com.shy.db.enums;

import lombok.Data;

/**
 * 活动签到状态
 * @author ：ZhaoYuhao
 * @date   ：2025/4/2 10:59
 */
public enum ActivityCheckStatusEnum {
    ACTIVITY_CHECK_STATUS_NO_CHECK(0, "未签到"), ACTIVITY_CHECK_STATUS_IS_CHECK(1, "已签到"), ACTIVITY_CHECK_STATUS_CHECK_OUT(2, "已签退");
    private Integer key;
    private String value;

    public static String getValue(Integer key) {
        for (ActivityCheckStatusEnum enu : ActivityCheckStatusEnum.values()) {
            if (enu.key.equals(key)) {
                return enu.getValue();
            }
        }
        return null;
    }

    private ActivityCheckStatusEnum(final Integer key, final String value) {
        this.key = key;
        this.value = value;
    }

    public Integer getKey() {
        return this.key;
    }

    public String getValue() {
        return this.value;
    }
}
