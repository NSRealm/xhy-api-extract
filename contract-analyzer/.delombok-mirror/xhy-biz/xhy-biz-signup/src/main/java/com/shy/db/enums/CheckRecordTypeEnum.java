package com.shy.db.enums;

/**
 * 报名签到记录类型（xhy_check_record.type）
 * 签到/签退/打卡都写在同一条记录表里，靠类型区分：打卡只记考勤，不回写报名记录的签到状态。
 *
 * @author ：ZhaoYuhao
 * @date   ：2026/10/13
 */
public enum CheckRecordTypeEnum {
    SIGN(1, "签到"), SIGN_OUT(2, "签退"), CHECK_IN(3, "打卡");
    private final Integer type;
    private final String desc;

    public static CheckRecordTypeEnum getByType(Integer type) {
        for (CheckRecordTypeEnum enu : CheckRecordTypeEnum.values()) {
            if (enu.type.equals(type)) {
                return enu;
            }
        }
        return null;
    }

    public static String getDescByType(Integer type) {
        CheckRecordTypeEnum enu = getByType(type);
        return enu == null ? "" : enu.getDesc();
    }

    private CheckRecordTypeEnum(final Integer type, final String desc) {
        this.type = type;
        this.desc = desc;
    }

    public Integer getType() {
        return this.type;
    }

    public String getDesc() {
        return this.desc;
    }
}
