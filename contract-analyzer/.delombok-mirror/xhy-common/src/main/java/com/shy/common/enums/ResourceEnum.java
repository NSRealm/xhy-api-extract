package com.shy.common.enums;

/**
 * 系统资源枚举类
 * @author lxl
 * @date 2022/10/21
 * @desc
 */
public enum ResourceEnum {
    /**
     * 通讯录
     */
    CALL_BOOK(1),
    /**
     * 供应
     */
    SUPPLY(2),
    /**
     * 需求
     */
    DEMAND(3),
    /**
     * 会员权益
     */
    MEMBER_BENEFIT(4),
    /**
     * 管理员功能
     */
    ADMIN(5),
    /**
     * 会员功能
     */
    MEMBER(6),
    /**
     * 产品展示
     */
    PRODUCT(7);

    private final Integer resourceId;

    ResourceEnum(Integer resourceId) {
        this.resourceId = resourceId;
    }

    public Integer getResourceId() {
        return resourceId;
    }
}
