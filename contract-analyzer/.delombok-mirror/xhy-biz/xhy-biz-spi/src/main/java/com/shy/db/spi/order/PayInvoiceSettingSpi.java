package com.shy.db.spi.order;

/**
 * 支付发票设置只读 SPI —— 供 signup 域读取发票折扣设置，解除 signup -> order 的编译期依赖。
 */
public interface PayInvoiceSettingSpi {

    /**
     * 查询支付发票设置（含公司折扣信息）。
     */
    PayInvoiceSettingBo getPayInvoiceSetting(Integer shId, Long subjectId, Integer type);
}
