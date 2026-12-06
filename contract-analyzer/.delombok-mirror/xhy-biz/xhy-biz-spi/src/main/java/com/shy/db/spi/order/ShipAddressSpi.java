package com.shy.db.spi.order;

/**
 * 收货地址 SPI，避免 cert 域依赖 xhy-db 地址实现。
 */
public interface ShipAddressSpi {

    void addOrUpdate(ShipAddressCmd address, Long userId, Integer shId);
}
