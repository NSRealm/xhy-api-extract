package com.shy.common.enums;

/**
 * 默认字段枚举类
 */
public enum SpecialStaticFieldTypeEnum {

    JOB_ID("jobId,job2,job3", "jobName"),
    CLASSIFICATION_IDS("classificationIds", "classificationIdList"),
    APPLY_JOB("applyJobName", "applyJob");

    private final String userField;

    private final String fieldProperty;

    SpecialStaticFieldTypeEnum(String userField, String fieldProperty) {
        this.userField = userField;
        this.fieldProperty = fieldProperty;
    }

    public static String getUserFieldByFieldProperty(String fieldProperty) {
        for (SpecialStaticFieldTypeEnum value : values()) {
            if (value.fieldProperty.equals(fieldProperty)) {
                return value.userField;
            }
        }
        return fieldProperty;
    }

}
