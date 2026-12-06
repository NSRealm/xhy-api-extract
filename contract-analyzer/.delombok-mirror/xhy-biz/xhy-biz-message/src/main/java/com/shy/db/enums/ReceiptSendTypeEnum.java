package com.shy.db.enums;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2022/8/17
 */
public enum ReceiptSendTypeEnum {
    ALL(1, "消息通知"), SMS(2, "纯短信通知"), WX(3, "纯微信通知");
    private final Integer id;
    private final String desc;

    public Integer getId() {
        return this.id;
    }

    public String getDesc() {
        return this.desc;
    }

    private ReceiptSendTypeEnum(final Integer id, final String desc) {
        this.id = id;
        this.desc = desc;
    }
}
