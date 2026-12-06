package com.shy.db.enums;

public enum TagSubjectTypeEnum {
    MEMBER(1, "会员"), COMPANY(2, "单位"), PERSONAL(3, "个人");
    private final int key;
    private final String desc;

    public int getKey() {
        return this.key;
    }

    public String getDesc() {
        return this.desc;
    }

    private TagSubjectTypeEnum(final int key, final String desc) {
        this.key = key;
        this.desc = desc;
    }
}
