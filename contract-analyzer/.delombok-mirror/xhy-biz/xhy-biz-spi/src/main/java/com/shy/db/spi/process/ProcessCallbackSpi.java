package com.shy.db.spi.process;

import com.shy.common.process.dto.ProcessAuditDto;

/**
 * 流程审批结果回调 SPI：审批通过/驳回/取消后由业务模块执行副作用。
 * <p>
 * 每个 ProcessType 的实现端在对应的 biz 模块中（xhy-db / xhy-biz-cert 等），
 * 通过监听 Spring 事件完成回调。
 * <p>
 * 若某个 ProcessType 无需副作用（如 OaProcess），可不提供实现。
 *
 * @author lxl
 * @since 2026-06-15
 */
public interface ProcessCallbackSpi {

    /** 本 SPI 适用的 ProcessType 值 */
    int processType();

    /**
     * 审批前准备：各业务类型可在审批前补充 auditDto。
     * <p>
     * 替代旧 {@code getBizInfo()} — ProjectDeclareProcess 在这里查申报记录获取 auditCompany。
     * 默认空实现。
     */
    default void prepareAuditDto(ProcessAuditDto auditDto, Long subjectId, Integer templateId) {
    }

    /** 流程通过 */
    default void onApproved(Integer shId, Long subjectId, String remark) {
    }

    /** 流程驳回 */
    default void onRejected(Integer shId, Long subjectId, String remark) {
    }

    /** 流程取消 */
    default void onCancelled(Long subjectId) {
    }

    /** 驳回重填（START 节点驳回时触发） */
    default void onRejectToApply(Long subjectId, String remark) {
    }
}
