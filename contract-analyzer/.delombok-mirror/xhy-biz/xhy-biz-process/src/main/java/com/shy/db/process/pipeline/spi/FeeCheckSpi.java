package com.shy.db.process.pipeline.spi;

import com.shy.db.entity.XhyProcess;

/**
 * 缴费判断 SPI：各业务类型覆写以决定 MEMBER_PAY 节点是否需要缴费。
 *
 * @author lxl
 * @since 2026-06-16
 */
public interface FeeCheckSpi {

    /** 本 SPI 适用的 ProcessType */
    int processType();

    /**
     * 返回 true 表示该流程在当前节点需要缴费。
     * <p>
     * 默认调用 {@code ProcessInstanceService.getFeeAmount(nodeId)}，
     * 对应旧 ProjectDeclareProcess.checkNeedPay。
     */
    default boolean isPayNeeded(XhyProcess process) {
        // 子类覆写
        return false;
    }
}
