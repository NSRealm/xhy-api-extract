package com.shy.db.service.impl;

import com.shy.db.entity.XhyActivity;
import com.shy.db.entity.ZpPayInvoiceSetting;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.service.PayInvoiceSettingExtService;
import com.shy.db.service.PayInvoiceSettingService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 活动支付设置回写编排（留在装配层）：
 * 原 PayInvoiceSettingServiceImpl#setActivitySetting 剥离至此，使该核心实现可迁入 order 域。
 */
@Service
public class PayInvoiceSettingExtServiceImpl implements PayInvoiceSettingExtService {

    @Resource
    private PayInvoiceSettingService payInvoiceSettingService;

    @Override
    public void setActivitySetting(XhyActivity activity) {
        // 按活动 id + 活动报名类型取支付设置，命中则回写活动实体字段
        ZpPayInvoiceSetting payInvoiceSetting = payInvoiceSettingService.getPayInvoiceSetting(
                activity.getShId(), activity.getId().longValue(), OrderTypeEnum.ACTIVITY_FEE.getOrderType());
        if (payInvoiceSetting != null) {
            activity.setPayAccountId(payInvoiceSetting.getPayAccountId());
            activity.setEnableSpecialTicket(payInvoiceSetting.getEnableSpecialTicket());
            activity.setPayInstruction(payInvoiceSetting.getPayInstruction());
            activity.setOfflinePay(payInvoiceSetting.getOfflinePay());
            // 1=可开票 2=不可开票，其余置 0（与历史逻辑一致）
            activity.setCanInvoice(payInvoiceSetting.getCanInvoice() == 1 ? 2 : payInvoiceSetting.getCanInvoice() == 2 ? 1 : 0);
            activity.setLivePay(payInvoiceSetting.getLivePay());
        }
    }
}
