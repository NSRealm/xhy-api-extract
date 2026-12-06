package com.shy.db.enums;

/**
 * 开票对象枚举
 */
public enum InvoiceToEnum {
    PERSONAL(1, "个人"), COMPANY(2, "单位"), ASSOCIATION(3, "协会");
    private final Integer key;
    private final String desc;

    private InvoiceToEnum(final Integer key, final String desc) {
        this.key = key;
        this.desc = desc;
    }

    public Integer getKey() {
        return this.key;
    }

    public String getDesc() {
        return this.desc;
    }
}
