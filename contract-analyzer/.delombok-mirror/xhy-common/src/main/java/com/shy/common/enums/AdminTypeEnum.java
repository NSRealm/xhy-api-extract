package com.shy.common.enums;

/**
 * 管理员类型
 */
public enum AdminTypeEnum {
    NORMAL_USER(0, "普通用户"), NORMAL_ADMIN(1, "普通管理员"), SENIOR_ADMIN(2, "高级管理员(销售)"), SUPER_ADMIN(3, "超级管理员"), TECH_SUPPORT(4, "技术支持");
    private final int key;
    private final String desc;

    public static boolean isSuper(int key) {
        return key == SUPER_ADMIN.getKey() || key == TECH_SUPPORT.getKey();
    }

    public int getKey() {
        return this.key;
    }

    public String getDesc() {
        return this.desc;
    }

    private AdminTypeEnum(final int key, final String desc) {
        this.key = key;
        this.desc = desc;
    }
}
