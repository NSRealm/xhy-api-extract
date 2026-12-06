package com.declare.enums;

/**
 * 项目申报评审角色权限枚举（declare_audit_role）
 *
 * <p>角色权限：
 * 0 - 主评
 * 1 - 辅评
 * 2 - 校验
 *
 * @author Cursor
 * @date 2026/03/26
 */
public enum DeclareAuditRoleEnum {
    /**
     * 主评
     */
    MAIN_REVIEW(0, "主评", true, true, true, false, true), /**
     * 辅评
     */
    ASSISTANT_REVIEW(1, "辅评", true, true, true, false, false), /**
     * 校验
     */
    CHECK(2, "校验", false, false, false, false, true);
    private final int key;
    private final String name;
    /**
     * 评审意见默认权限
     */
    private final boolean remark;
    /**
     * 评审结果默认权限
     */
    private final boolean result;
    /**
     * 评审打分默认权限
     */
    private final boolean score;
    /**
     * 查看上轮专家评审默认权限
     */
    private final boolean reviewHistory;
    /**
     * 查看组员评分默认权限
     */
    private final boolean reviewGroup;

    public static DeclareAuditRoleEnum of(Integer key) {
        if (key == null) {
            return null;
        }
        for (DeclareAuditRoleEnum value : values()) {
            if (value.getKey() == key) {
                return value;
            }
        }
        return null;
    }

    public int getKey() {
        return this.key;
    }

    public String getName() {
        return this.name;
    }

    /**
     * 评审意见默认权限
     */
    public boolean isRemark() {
        return this.remark;
    }

    /**
     * 评审结果默认权限
     */
    public boolean isResult() {
        return this.result;
    }

    /**
     * 评审打分默认权限
     */
    public boolean isScore() {
        return this.score;
    }

    /**
     * 查看上轮专家评审默认权限
     */
    public boolean isReviewHistory() {
        return this.reviewHistory;
    }

    /**
     * 查看组员评分默认权限
     */
    public boolean isReviewGroup() {
        return this.reviewGroup;
    }

    private DeclareAuditRoleEnum(final int key, final String name, final boolean remark, final boolean result, final boolean score, final boolean reviewHistory, final boolean reviewGroup) {
        this.key = key;
        this.name = name;
        this.remark = remark;
        this.result = result;
        this.score = score;
        this.reviewHistory = reviewHistory;
        this.reviewGroup = reviewGroup;
    }
}
