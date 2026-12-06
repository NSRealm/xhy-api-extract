package com.shy.db.enums;

/**
 * 发票操作记录表 zp_invoice_operate_log.opt_type
 */
public enum InvoiceOperateLogTypeEnum {
    /**
     * 开票（确认开票等与第三方开票交互）
     */
    INVOICE(0, "开票"), /**
     * 红冲
     */
    RED_PUNCH(1, "红冲");
    private final int code;
    private final String desc;

    InvoiceOperateLogTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static InvoiceOperateLogTypeEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (InvoiceOperateLogTypeEnum e : values()) {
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
