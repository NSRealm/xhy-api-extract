package com.shy.db.enums;

/**
 * 分支结构栏目类型
 * @author ：ZhaoYuhao
 * @date   ：2025/7/14 18:12
 */
public enum BranchColumnTypeEnum {
    OVERVIEW(1, "概况"), GUIDE(2, "风采"), ARTICLE(3, "动态"), ACTIVITY(4, "活动");
    private final Integer type;
    private final String label;

    public static Integer getTypeByLabel(String label) {
        for (BranchColumnTypeEnum enu : values()) {
            if (enu.getLabel().equals(label)) {
                return enu.getType();
            }
        }
        return null;
    }

    public Integer getType() {
        return this.type;
    }

    public String getLabel() {
        return this.label;
    }

    private BranchColumnTypeEnum(final Integer type, final String label) {
        this.type = type;
        this.label = label;
    }
}
