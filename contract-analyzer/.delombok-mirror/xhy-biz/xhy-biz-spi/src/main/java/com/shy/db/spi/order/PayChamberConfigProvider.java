package com.shy.db.spi.order;

/**
 * 支付核心所需的商会级配置 SPI：由 chamber 域实现，供 order 域（支付商户配置、发票抬头校验）调用，
 * 避免支付核心反向依赖商会配置域。依赖方向：order → spi ← chamber。
 *
 * @author lxl
 */
public interface PayChamberConfigProvider {

    /**
     * 商会的微信 appid（支付商户配置新增/更新时默认回填）。
     */
    default String getAppId(Integer shId) {
        return null;
    }

    /**
     * 是否开启发票抬头税号一致性校验（关闭时跳过校验）。
     */
    default boolean isInvoiceHeaderCheckEnabled(Integer shId) {
        return false;
    }
}
