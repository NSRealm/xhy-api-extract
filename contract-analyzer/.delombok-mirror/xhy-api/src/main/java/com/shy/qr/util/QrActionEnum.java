package com.shy.qr.util;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/10/12
 */
public enum QrActionEnum {

    CONSOLE_LOGIN(1),
    MMS_LOGIN(2);

    private final Integer actionId;

    QrActionEnum(Integer actionId) {
        this.actionId = actionId;
    }

    public Integer getActionId() {
        return actionId;
    }
}
