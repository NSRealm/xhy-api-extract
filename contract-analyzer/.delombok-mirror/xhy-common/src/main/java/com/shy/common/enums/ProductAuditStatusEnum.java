package com.shy.common.enums;

/**
 * 产品审核状态枚举
 */
public enum ProductAuditStatusEnum {
    REJECT(-1, "审核拒绝"), AUDITING(0, "待审核"), APPROVE(1, "审核通过");
    private final Integer key;
    private final String value;

    private ProductAuditStatusEnum(final Integer key, final String value) {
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
