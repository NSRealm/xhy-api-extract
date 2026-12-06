package com.shy.common.enums;

import java.util.Arrays;

/**
 * 默认字段枚举类
 */
public enum StaticMemberFieldTypeEnum {

    INPUT(1, "input"),


    FULL_INPUT(2, "fullInput"),

    TEXT_AREA(3, "textArea"),

    IMG_UPLOAD(4, "imgUpload"),

    SELECT(20, "select"),

    RADIO(21, "radio"),

    SELECT_MORE(30, "selectMore"),

    ADDRESS(31, "address"),

    DATE(32, "date"),

    REGION(33, "region"),

    INDUSTRY_ID_SELECT(34, "selectMore"),

    MULTI_UPLOAD(35, "multiUpload"),

    BRANCH_SELECT(36, "select"),

    FILE_UPLOAD(37, "fileUpload"),

    SELECT_COMMITTEES(38, "selectMore"),

    SELECT_WITH_DATA_SOURCE(39, "selectWithDataSource"),

    SELECT_MORE_TILE(40, "selectMoreTile");



    private Integer type;

    private String enName;

    StaticMemberFieldTypeEnum(Integer type, String enName) {
        this.type = type;
        this.enName = enName;
    }

    public static boolean isUrlType(Integer type) {
        return Arrays.asList(4, 37, 35).contains(type);
    }

    public Integer getType() {
        return type;
    }

    public String getEnName() {
        return enName;
    }

    public static String getEnNameByType(Integer type) {
        for (StaticMemberFieldTypeEnum value : values()) {
            if (value.getType().equals(type)) {
                return value.getEnName();
            }
        }
        return INPUT.getEnName();
    }

    public static Integer getTypeByEnName(String enName) {
        for (StaticMemberFieldTypeEnum value : values()) {
            if (value.getEnName().equals(enName)) {
                return value.getType();
            }
        }
        return null;
    }
}
