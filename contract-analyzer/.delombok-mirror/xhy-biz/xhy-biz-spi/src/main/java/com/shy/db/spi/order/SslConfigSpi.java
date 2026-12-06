package com.shy.db.spi.order;

/**
 * SSL 证书一键配置 SPI：order 域支付成功（dealBusiness）后触发提交信查查订单，
 * 实现由 super-admin 提供。依赖方向：order → spi ← super-admin。
 */
public interface SslConfigSpi {

    /**
     * 协会 SSL 订单已支付后自动一键配置。无实现或非 SSL 订单时为空操作。
     */
    default void configSslAfterPaid(Integer orderId) {
    }
}
