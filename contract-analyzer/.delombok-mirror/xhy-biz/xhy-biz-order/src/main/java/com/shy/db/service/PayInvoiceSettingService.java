package com.shy.db.service;

import com.shy.db.entity.ZpPayInvoiceSetting;

import java.util.List;
import java.util.Map;

public interface PayInvoiceSettingService {

    ZpPayInvoiceSetting getDetail(Integer shId, Long subjectId, Integer type);

    /**
     * C 端支付设置：invoiceName 仅返回第一项，invoiceNameList 返回全部选项
     */
    ZpPayInvoiceSetting getClientDetail(Integer shId, Long subjectId, Integer type);

    ZpPayInvoiceSetting getPayInvoiceSetting(Integer shId, Long subjectId, Integer type);

    void saveSetting(ZpPayInvoiceSetting setting);

    Map<Long,ZpPayInvoiceSetting> getPayInvoiceSettingBySubjectIds(Integer shId, List<Long> subjectIds, Integer orderType);
}
