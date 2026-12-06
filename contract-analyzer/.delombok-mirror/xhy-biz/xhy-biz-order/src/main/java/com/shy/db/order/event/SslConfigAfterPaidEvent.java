package com.shy.db.order.event;

/**
 * SSL 证书订单支付成功事件（order 域内部事件）—— 由 SslConfigAfterPaidListener 在事务提交后触发一键配置。
 * <p>
 * 必须是"提交后"触发：配置流程会另起线程按 orderId 回查订单，提交前回查读不到已支付状态、会被静默跳过。
 */
public class SslConfigAfterPaidEvent {
    /**
     * 订单 id
     */
    private final Integer orderId;

    public SslConfigAfterPaidEvent(Integer orderId) {
        this.orderId = orderId;
    }

    /**
     * 订单 id
     */
    public Integer getOrderId() {
        return this.orderId;
    }
}
