package com.shy.db.enums;

/**
 * @author lxl
 * @date 2022/2/9
 * @desc
 */
public enum MemberTypeEnum {
    PERSONAL(1, "个人会员"), COMPANY(2, "单位会员"), TEAM(3, "团体会员"), OFFER(4, "会员任职");
    private final int memberType;
    private final String desc;

    MemberTypeEnum(int memberType, String desc) {
        this.memberType = memberType;
        this.desc = desc;
    }

    public static boolean isPersonal(Integer memberType) {
        return PERSONAL.getMemberType() == memberType || OFFER.getMemberType() == memberType;
    }

    public static String getDescByType(int type) {
        for (MemberTypeEnum value : values()) {
            if (value.memberType == type) {
                return value.desc;
            }
        }
        return "";
    }

    public int getMemberType() {
        return this.memberType;
    }

    public String getDesc() {
        return this.desc;
    }
}
