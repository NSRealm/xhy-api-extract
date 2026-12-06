package com.shy.db.enums;

import cn.hutool.core.exceptions.ValidateException;

/**
 * 代金券业务类型枚举
 */
public enum VoucherTypeEnum {
    ACTIVITY(0, "活动");
    private final int key;
    private final String desc;

    /**
     * 根据key获取枚举
     */
    public static VoucherTypeEnum getByKey(Integer key) {
        if (key == null) {
            return null;
        }
        for (VoucherTypeEnum value : VoucherTypeEnum.values()) {
            if (value.getKey() == key) {
                return value;
            }
        }
        return null;
    }

    /**
     * 根据报名信息枚举获取对应的优惠券类型
     */
    public static VoucherTypeEnum getBySignUpTypeEnum(SignUpTypeEnum signUpTypeEnum) {
        if (signUpTypeEnum == SignUpTypeEnum.ACTIVITY) {
            return ACTIVITY;
        }
        throw new ValidateException("优惠券类型无效！");
    }

    public int getKey() {
        return this.key;
    }

    public String getDesc() {
        return this.desc;
    }

    private VoucherTypeEnum(final int key, final String desc) {
        this.key = key;
        this.desc = desc;
    }
}
