package com.shy.db.spi.company;

/**
 * 单位工商/发票抬头校验（由 xhy-db-order 实现，member 域通过 SPI 调用，避免 member 依赖 order）。
 */
public interface CompanyBusinessSpi {

    void checkInvoiceHeader(Integer shId, String companyName, String taxNo, boolean skipConfig);
}
