package com.shy.db.enums;

/**
 * 发票操作记录表 zp_invoice_operate_log.opt_status
 */
public enum InvoiceOperateLogStatusEnum {
    SUCCESS(1, "成功"), FAIL(2, "失败");
    private final int code;
    private final String desc;

    InvoiceOperateLogStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static InvoiceOperateLogStatusEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (InvoiceOperateLogStatusEnum e : values()) {
            if (e.code == code) {
                return e;
            }
        }
        return null;
    }

    public int getCode() {
        return this.code;
    }

    public String getDesc() {
        return this.desc;
    }
}
