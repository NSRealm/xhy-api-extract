package com.shy.common.enums;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/11/24
 */
public enum BranchTypeEnum {

    /**
     * 分会
     */
    BRANCH(1, "分会"),
    /**
     * 专委会
     */
    SPECIAL_COMMITTEE(2, "专委会"),
    /**
     * 入驻商会
     */
    SETTLED_IN(3, "入驻商会"),

    /**
     * 服务中心
     */
    SERVICE_CENTRE(4, "服务中心");

    private final int type;

    private final String name;

    BranchTypeEnum(int type, String name) {
        this.type = type;
        this.name = name;
    }

    public static String getNameByType(int type) {
        for (BranchTypeEnum typeEnum : values()) {
            if (typeEnum.getType() == type) {
                return typeEnum.name;
            }
        }
        return BRANCH.name;
    }

    public int getType() {
        return type;
    }

    public String getName() {
        return name;
    }
}
