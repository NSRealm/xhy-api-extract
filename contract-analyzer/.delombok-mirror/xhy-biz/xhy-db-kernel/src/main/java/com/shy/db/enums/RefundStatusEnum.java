package com.shy.db.enums;

public enum RefundStatusEnum {
    INIT(0, "未退款"), WAIT_CHECK(1, "退款等待审核"), WAIT_REFUND(2, "等待退款"), REFUND_SUCCESS(3, "退款成功"), REFUND_REJECT(4, "拒绝退款"), REFUNDING(5, "退款中"), PART_REFUND(6, "部分退款");
    private final int status;
    private final String desc;

    RefundStatusEnum(int status, String desc) {
        this.status = status;
        this.desc = desc;
    }

    public static String getDescByStatus(int status) {
        for (RefundStatusEnum value : values()) {
            if (value.status == status) {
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
