package com.shy.db.enums;

/**
 * @author lxl
 * @date 2022/9/5
 * @desc 首页轮播类型枚举
 */
public enum HomeSlideInfoTypeEnum {
    /**
     * 需求
     */
    demand(0),
    /**
     * 供应
     */
    supply(1),
    /**
     * 企业展示
     */
    company_show(2);

    private final Integer type;

    HomeSlideInfoTypeEnum(Integer type) {
        this.type = type;
    }

    public Integer getType() {
        return type;
    }
}
