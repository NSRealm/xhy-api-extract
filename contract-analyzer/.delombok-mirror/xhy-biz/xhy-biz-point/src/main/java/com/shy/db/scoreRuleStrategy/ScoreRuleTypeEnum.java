package com.shy.db.scoreRuleStrategy;

/**
 * @author zhaoli
 * @Description 协会易编号类型枚举
 */
public enum ScoreRuleTypeEnum {

    FIX(1, "固定积分"),

    RANGE(2, "积分范围"),

    USER_JOB(3, "按身份设置"),

    SELF(99, "自定义设置");

    private int type;

    private String typeName;

    ScoreRuleTypeEnum(int type, String typeName) {
        this.type = type;
        this.typeName = typeName;
    }

    public static ScoreRuleTypeEnum getByType(int type) {
        for (ScoreRuleTypeEnum item : ScoreRuleTypeEnum.values()) {
            if (item.getType() == type) {
                return item;
            }
        }
        return null;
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
