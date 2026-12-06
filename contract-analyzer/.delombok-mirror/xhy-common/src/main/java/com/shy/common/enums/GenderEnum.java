package com.shy.common.enums;

import com.shy.common.exception.BizException;

/**
 * @author lxl
 * @date 2022/2/9
 * @desc
 */
public enum GenderEnum {

    MALE("1", "男"),
    FEMALE("2", "女"),
    UNKNOWN("0", "未知");

    private String gender;

    private String desc;

    GenderEnum(String gender, String desc) {
        this.gender = gender;
        this.desc = desc;
    }

    public static String getByDesc(String desc) {
        for (GenderEnum value : values()) {
            if (value.desc.equalsIgnoreCase(desc)) {
                return value.gender;
            }
        }
        return desc;
    }

    public static String getByGender(String gender) {
        for (GenderEnum value : values()) {
            if (value.gender.equalsIgnoreCase(gender)) {
                return value.desc;
            }
        }
        return gender;
    }

    public static String getByDescStrict(String desc) {
        for (GenderEnum value : values()) {
            if (value.desc.equalsIgnoreCase(desc)) {
                return value.gender;
            }
        }
        throw new BizException("性别：{}，不合法", desc);
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
