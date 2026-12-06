package com.shy.common.enums;

/**
 * 运营统计类型
 */
public enum StatisticsReportTypeEnum {
    LOGIN_USER(1, "登录用户"), NEW_LOGIN_USER(2, "新增用户"), ARTICLE_VIEW(3, "文章阅读"), PAYMENT_USER(4, "缴费用户"), MEMBER_APPLY(5, "申请入会"), NEW_MEMBER(6, "新增会员");
    private final int type;
    private final String typeName;

    public static StatisticsReportTypeEnum getByType(Integer type) {
        if (type == null) {
            return null;
        }
        for (StatisticsReportTypeEnum value : values()) {
            if (value.getType() == type) {
                return value;
            }
        }
        return null;
    }

    public int getType() {
        return this.type;
    }

    public String getTypeName() {
        return this.typeName;
    }

    private StatisticsReportTypeEnum(final int type, final String typeName) {
        this.type = type;
        this.typeName = typeName;
    }
}
