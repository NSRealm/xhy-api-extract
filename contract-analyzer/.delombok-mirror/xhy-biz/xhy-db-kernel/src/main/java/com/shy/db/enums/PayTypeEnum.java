package com.shy.db.enums;

/**
 * @author lxl
 * @date 2022/1/6
 * @desc
 */
public enum PayTypeEnum {

    GIVEN_FREE(0, "赠送"),
    MINA_PAY(1, "小程序支付"),

    ALI_PAY(2, "支付宝支付"),
    OFFLINE_PAY(3, "对公转账"),
    OTHER_PAY(4, "其他"),

    WECHAT_PAY(5, "微信支付"),

    FREE(6, "无需支付"),

    LIVE_PAY(7, "现场支付");

    private final Integer payType;

    private final String desc;

    PayTypeEnum(Integer payType, String desc) {
        this.payType = payType;
        this.desc = desc;
    }

    public static PayTypeEnum getInstance(Integer payType) {
        for (PayTypeEnum value : values()) {
            if (value.payType.equals(payType)) {
                return value;
            }
        }
        return OTHER_PAY;
    }

    public Integer getPayType() {
        return payType;
    }

    public String getDesc() {
        return desc;
    }
}
