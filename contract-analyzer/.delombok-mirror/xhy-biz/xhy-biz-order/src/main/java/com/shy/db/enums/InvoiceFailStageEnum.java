package com.shy.db.enums;

/**
 * 自动开票失败发生的阶段。
 * 失败类型判定优先使用"阶段/异常类型/平台票况"等结构化事实，第三方文案只做兜底，
 * 避免厂商改一句提示语就把"信息错误"当成"临时异常"反复重试。
 */
public enum InvoiceFailStageEnum {
    /**
     * 我方开票前置校验：抬头/税号与单位工商信息不一致（属信息错误，重试无意义）
     */
    HEADER("抬头税号校验"), /**
     * 开票配置/环境：未开通自动开票、配置变更、未找到开票设备（重试无意义）
     */
    CONFIG("配置环境"), /**
     * 提交待开：向第三方提交开票信息（生成待开记录）失败
     */
    SUBMIT("提交待开"), /**
     * 确认开具：查询票况 / 提交开具失败
     */
    CONFIRM("确认开具"), /**
     * 等待第三方出票超过等待上限（我方计时，属临时问题）
     */
    TIMEOUT("等待出票超时"), /**
     * 未知阶段
     */
    UNKNOWN("未知");
    private final String desc;

    InvoiceFailStageEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return this.desc;
    }
}
