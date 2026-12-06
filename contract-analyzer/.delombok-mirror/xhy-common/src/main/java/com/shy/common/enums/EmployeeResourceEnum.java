package com.shy.common.enums;

/**
 * 单位员工系统资源枚举类
 */
public enum EmployeeResourceEnum {

    /**
     * 通讯录
     */
    ADDRESS_BOOK_ACCESS(1),

    /**
     * 供应
     */
    SUPPLY_ACCESS(2),

    /**
     * 需求
     */
    DEMAND_ACCESS(3),

    /**
     * 文件库
     */
    SPECIAL_FILE_ACCESS(11),

    /**
     * 会员名片
     */
    BUSINESS_CARD_ACCESS(12),

    /**
     * 会员价
     */
    ENJOY_MEMBER_PRICE(13),

    /**
     * 会员折扣价
     */
    ENJOY_MEMBER_DISCOUNT_PRICE(14),

    /**
     * 电子会刊
     */
    PERIODICAL_ACCESS(15),

    /**
     * 单位会员员工折扣
     */
    ENJOY_EMPLOYEE_DISCOUNT(16);

    private final Integer resourceId;

    EmployeeResourceEnum(Integer resourceId) {
        this.resourceId = resourceId;
    }

    public Integer getResourceId() {
        return resourceId;
    }
}
