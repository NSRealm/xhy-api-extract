package com.shy.db.enums;

/**
 * @author zhaoli
 * @Description 消息通知变量枚举
 * @createTime 2024年01月23日 10:49:00
 */
public enum ReceiptMessageParamEnum {

    ACTIVITY_RESOURCE("activityResource", "活动资源分配"),

    MEETING_SEAT("meetingSeat", "会议排座");

    private String code;

    private String codeName;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCodeName() {
        return codeName;
    }

    public void setCodeName(String codeName) {
        this.codeName = codeName;
    }

    ReceiptMessageParamEnum(String code, String codeName) {
        this.code = code;
        this.codeName = codeName;
    }

}
