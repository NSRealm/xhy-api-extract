package com.shy.db.enums;

/**
 * 优惠券核销状态枚举
 */
public enum VoucherUseStatusEnum {
    USED(0, "已核销"), CANCELLED(1, "已撤销");
    private final int key;
    private final String desc;

    /**
     * 根据key获取枚举
     */
    public static VoucherUseStatusEnum getByKey(Integer key) {
        if (key == null) {
            return null;
        }
        for (VoucherUseStatusEnum value : VoucherUseStatusEnum.values()) {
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

    private VoucherUseStatusEnum(final int key, final String desc) {
        this.key = key;
        this.desc = desc;
    }
}
