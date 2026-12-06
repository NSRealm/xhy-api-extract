package com.shy.db.enums;

/**
 * @author lxl
 * @Description 报名状态枚举
 * @createTime 2023年10月25日 10:35:00
 */
public enum RegistrationStatusEnum {
    REFUNDING(-4, "退款中"), REFUSE(-2, "已驳回"), WAIT_AUDIT(-1, "待审核"), CANCEL(0, "报名取消"), SUCCESS(1, "报名成功"), AFTER_TO_PAY(3, "待支付"), WAIT_PAY_AUDIT(4, "待复核"), WAIT_AUDIT_LIVE_PAY(5, "待审核（现场支付）"), SUCCESS_LIVE_PAY(6, "已报名（现场支付）");
    private final int status;
    private final String desc;

    RegistrationStatusEnum(int status, String desc) {
        this.status = status;
        this.desc = desc;
    }

    public static String getDescByStatus(int registrationStatus) {
        for (RegistrationStatusEnum value : values()) {
            if (value.getStatus() == registrationStatus) {
                return value.desc;
            }
        }
        return "";
    }

    public int getStatus() {
        return this.status;
    }

    public String getDesc() {
        return this.desc;
    }
}
