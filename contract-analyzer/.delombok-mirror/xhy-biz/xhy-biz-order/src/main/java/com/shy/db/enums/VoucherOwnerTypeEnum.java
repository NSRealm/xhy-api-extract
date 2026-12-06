package com.shy.db.enums;

/**
 * 代金券持有主体类型枚举
 */
public enum VoucherOwnerTypeEnum {
    COMPANY(0, "单位"), PERSONAL(1, "个人");
    private final int key;
    private final String desc;

    /**
     * 根据key获取枚举
     */
    public static VoucherOwnerTypeEnum getByKey(Integer key) {
        if (key == null) {
            return null;
        }
        for (VoucherOwnerTypeEnum value : VoucherOwnerTypeEnum.values()) {
            if (value.getKey() == key) {
                return value;
            }
        }
        return null;
    }

    public int getKey() {
        return this.key;
    }

    public String getDesc() {
        return this.desc;
    }

    private VoucherOwnerTypeEnum(final int key, final String desc) {
        this.key = key;
        this.desc = desc;
    }
}
