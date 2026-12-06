package com.shy.db.spi.order;

/**
 * 对公转账审核通知 SPI：支付核心在收到线下支付凭证时触发「通知管理员审核」，
 * 通知编排逻辑上提至 member 域实现（依赖会员/管理员/消息数据），order 只经 SPI 触发。
 *
 * @author lxl
 */
public interface OfflinePayAuditNotifySpi {

    /**
     * 通知商会（或会员所属分会）管理员审核对公转账。
     */
    default void notifyOfflinePayAudit(Integer shId, Long memberId) {
    }
}
