package com.shy.db.spi.chamber;

import com.shy.common.bo.GlobalConfigBo;

/**
 * 商会配置只读 SPI。
 */
public interface ChamberConfigReadSpi {

    GlobalConfigBo getGlobalConfig(Integer shId);
}
