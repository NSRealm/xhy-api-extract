package com.shy.db.enums;

import java.util.Arrays;
import java.util.List;

/**
 * @author lxl
 * @date 2022/2/18
 * @desc
 */
public enum UserTypeEnum {

    CHARGE_PERSON(1, "代表人"),

    LEGAL_PERSON(2, "法人"),
    CONTACT_PERSON(3, "联络人"),
    STAFF(4, "单位员工"),

    EXPERT(5, "专家"),

    GUEST_OTHER(6, "用户"),
    CIRCLE_FRIEND(7, "用户"),
    STUDENT(8, "学员"),

    SUPPLIER(9, "供应商"),

    GOV_LEADER(10, "政府领导"),

    CERT_HOLDER(11, "证书持有人"),
    VISITOR(12, "访客");

    private final Integer userType;

    private final String desc;

    UserTypeEnum(Integer userType, String desc) {
        this.userType = userType;
        this.desc = desc;
    }

    public static Integer getUserTypeByDesc(String desc) {
        for (UserTypeEnum value : values()) {
            if (value.desc.equals(desc)) {
                return value.userType;
            }
        }
        return GUEST_OTHER.userType;
    }

    public static List<Integer> memberTypes() {
        return Arrays.asList(1, 3, 5);
    }

    public Integer getUserType() {
        return userType;
    }

    public String getDesc() {
        return desc;
    }

    public static List<Integer> guestTypes() {
        return Arrays.asList(6, 7, 8, 9, 10, 11);
    }

    public static List<Integer> noMemberTypes() {
        return Arrays.asList(12, 6, 7, 8, 9, 10, 11);
    }

    public static String getDescByUserType(Integer userType) {
        for (UserTypeEnum value : values()) {
            if (value.userType.equals(userType)) {
                return value.desc;
            }
        }
        return STAFF.desc;
    }
}
