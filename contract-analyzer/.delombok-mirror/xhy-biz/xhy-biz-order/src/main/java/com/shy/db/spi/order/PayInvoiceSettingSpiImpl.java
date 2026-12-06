package com.shy.db.spi.order;

import com.shy.db.entity.ZpPayInvoiceSetting;
import com.shy.db.service.PayInvoiceSettingService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * PayInvoiceSettingSpi 适配器 —— 委托 PayInvoiceSettingService。
 * 临时放在 xhy-db 装配层，随 order 域拆分迁入 xhy-biz-order。
 */
@Component
public class PayInvoiceSettingSpiImpl implements PayInvoiceSettingSpi {

    @Resource
    private PayInvoiceSettingService payInvoiceSettingService;

    @Override
    public PayInvoiceSettingBo getPayInvoiceSetting(Integer shId, Long subjectId, Integer type) {
        ZpPayInvoiceSetting setting = payInvoiceSettingService.getPayInvoiceSetting(shId, subjectId, type);
        if (setting == null) {
            return null;
        }
        PayInvoiceSettingBo bo = new PayInvoiceSettingBo();
        bo.setCompanyDiscount(setting.getCompanyDiscount());
        bo.setCompanyDiscountCompanies(setting.getCompanyDiscountCompanies());
        return bo;
    }
}
