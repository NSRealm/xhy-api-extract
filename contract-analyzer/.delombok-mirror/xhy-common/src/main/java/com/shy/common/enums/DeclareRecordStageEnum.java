package com.shy.common.enums;

/**
 * 项目申报记录阶段枚举
 */
public enum DeclareRecordStageEnum {

    MATERIAL_REVIEW(1, "材料初审"),

    EXPERT_REVIEW(2, "专家评审"),

    ASSOCIATION_FINAL_REVIEW(3, "协会终审");

    private final int value;
    private final String description;

    DeclareRecordStageEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

}
