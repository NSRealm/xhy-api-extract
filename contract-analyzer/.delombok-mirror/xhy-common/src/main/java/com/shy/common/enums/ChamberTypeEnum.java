package com.shy.common.enums;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/11/24
 */
public enum ChamberTypeEnum {
    /**
     * 商会
     */
    COMMERCE(1, "商会"), /**
     * 协会
     */
    ASSOCIATION(2, "协会"), /**
     * 学会
     */
    SOCIETY(4, "学会");
    private final int type;
    private final String name;

    ChamberTypeEnum(int type, String name) {
        this.type = type;
        this.name = name;
    }

    public static String getNameByType(int type) {
        for (ChamberTypeEnum typeEnum : values()) {
            if (typeEnum.getType() == type) {
                return typeEnum.name;
            }
        }
        return ASSOCIATION.name;
    }

    public int getType() {
        return this.type;
    }

    public String getName() {
        return this.name;
    }
}
