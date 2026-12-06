package com.declare.enums;

/**
 * 项目申报导出模板类型
 * @author ：ZhaoYuhao
 * @date   ：2025/10/23 16:59
 */
public enum DeclareDocTemplateTypeEnum {
    /**
     * 申报表
     */
    DECLARE(1), /**
     * 专家评审模板
     */
    EXPERT_REVIEW(2), /**
     * 单位审核汇总表模板（task4168）：按单位审核节点绑定，一个节点一份
     */
    COMPANY_SUMMARY(3);
    private final int key;

    public int getKey() {
        return this.key;
    }

    private DeclareDocTemplateTypeEnum(final int key) {
        this.key = key;
    }
}
