package com.shy.db.enums;

import cn.hutool.core.exceptions.ValidateException;

/**
 * @desc 报名类型枚举类
 */
public enum SignUpTypeEnum {
    ACTIVITY(1, "pages/activity/detail/activityDetail", "活动报名", 3), TRAINING(2, "package-training/pages/content/content", "培训报名", 5), EXAM(3, "package-exhibition/pages/exhibitionDetail/exhibitionDetail", "考试报名", 6), EXHIBITION(4, "", "展会报名", 9), CONTINUE_EDUCATION(5, "", "继续教育", 13), /**
     * 职业技能认定（一期免费导入，暂无订单）
     */
    SKILL_CERTIFICATION(6, "", "职业技能认定", null);
    /**
     * 报名类型
     */
    private final int type;
    /**
     * 企业码路径
     */
    private final String path;
    private final String desc;
    /**
     * 订单类型
     */
    private final Integer orderType;

    SignUpTypeEnum(int type, String path, String desc, Integer orderType) {
        this.type = type;
        this.path = path;
        this.desc = desc;
        this.orderType = orderType;
    }

    public static SignUpTypeEnum getByType(Integer type) {
        if (type == null) {
            return null;
        }
        for (SignUpTypeEnum item : SignUpTypeEnum.values()) {
            if (item.type == type) {
                return item;
            }
        }
        throw new ValidateException("未找到报名类型：{}", type);
    }

    public static SignUpTypeEnum getByOrderType(int orderType) {
        for (SignUpTypeEnum item : SignUpTypeEnum.values()) {
            if (item.orderType != null && item.orderType == orderType) {
                return item;
            }
        }
        throw new ValidateException("未找到报名类型：{}", orderType);
    }

    /**
     * 报名类型
     */
    public int getType() {
        return this.type;
    }

    /**
     * 企业码路径
     */
    public String getPath() {
        return this.path;
    }

    public String getDesc() {
        return this.desc;
    }

    /**
     * 订单类型
     */
    public Integer getOrderType() {
        return this.orderType;
    }
}
