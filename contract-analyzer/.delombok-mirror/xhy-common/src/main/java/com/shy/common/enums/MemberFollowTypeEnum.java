package com.shy.common.enums;

import java.io.Serializable;

/**
 * 跟进记录类型
 * @author ：ZhaoYuhao
 * @date   ：2025/3/11 14:59
 */
public enum MemberFollowTypeEnum implements Serializable {
    /**
     * 跟进记录类型-个人
     */
    PERSONAL(0, "PERSONAL"), /**
     * 跟进记录类型-单位
     */
    COMPANY(1, "COMPANY");
    private Integer type;
    private String value;

    public Integer getType() {
        return this.type;
    }

    public String getValue() {
        return this.value;
    }

    private MemberFollowTypeEnum(final Integer type, final String value) {
        this.type = type;
        this.value = value;
    }

    private MemberFollowTypeEnum() {
    }
}
