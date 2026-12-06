package com.shy.db.enums;

/**
 * 财务填报收款方（服务订单「收款方」列）
 * <p>
 * 与支付通道无关：仅用于财务按回款明细表对账，由财务在服务订单列表手工选择。
 *
 * @author system
 */
public enum PayeeEnum {

    SHANGHAI_BANK(1, "上海公司网银"),
    WUHAN_BANK(2, "武汉公司网银"),
    WUHAN_ALIPAY(3, "武汉支付宝"),
    CHENGDU_BANK(4, "成都公司网银"),
    BEIJING_BANK(5, "北京公司网银"),
    GUANGZHOU_BANK(6, "广州公司网银");

    private final Integer code;

    private final String desc;

    PayeeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 按编码取枚举，非法编码返回 null（不抛异常，供列表/导出兜底）
     */
    public static PayeeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (PayeeEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 按编码取文案，非法编码返回 null
     */
    public static String getDescByCode(Integer code) {
        PayeeEnum value = getByCode(code);
        return value == null ? null : value.desc;
    }

    /**
     * 是否为合法编码
     */
    public static boolean isValidCode(Integer code) {
        return getByCode(code) != null;
    }
}
