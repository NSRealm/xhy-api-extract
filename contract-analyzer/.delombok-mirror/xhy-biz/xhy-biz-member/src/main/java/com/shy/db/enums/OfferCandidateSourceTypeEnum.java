package com.shy.db.enums;

/**
 * 任职候选来源
 */
public enum OfferCandidateSourceTypeEnum {
    APPLY(1, "任职申请"),
    IMPORT(2, "导入"),
    MANUAL(3, "手工新增");

    private final int type;
    private final String desc;

    OfferCandidateSourceTypeEnum(int type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public int getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }
}
