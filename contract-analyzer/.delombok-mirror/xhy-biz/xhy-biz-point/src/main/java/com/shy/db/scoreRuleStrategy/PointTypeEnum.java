package com.shy.db.scoreRuleStrategy;

/**
 * @author zhaoli
 * @Description 协会易编号类型枚举
 */
public enum PointTypeEnum {

    USER_POINT(1, "用户积分"),

    MEMBER_POINT(2, "会员积分"),

    EXPERT_POINT(3, "专家积分");

    private int type;

    private String typeName;

    PointTypeEnum(int type, String typeName) {
        this.type = type;
        this.typeName = typeName;
    }

    public static PointTypeEnum getByType(int type) {
        for (PointTypeEnum item : PointTypeEnum.values()) {
            if (item.getType() == type) {
                return item;
            }
        }
        return USER_POINT;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

}
