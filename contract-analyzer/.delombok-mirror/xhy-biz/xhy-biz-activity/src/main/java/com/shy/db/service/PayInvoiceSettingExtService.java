package com.shy.db.service;

import com.shy.db.entity.XhyActivity;

/**
 * 装配层扩展接口：活动支付设置回写编排。依赖 activity 域实体 XhyActivity，
 * 无法随支付核心接口迁入 order，故自 PayInvoiceSettingService 剥离后留在装配层。
 *
 * @author lxl
 */
public interface PayInvoiceSettingExtService {

    /**
     * 把活动的支付设置（支付账户/专票开关/支付说明/线下支付/开票/现场支付）回写到活动实体。
     */
    void setActivitySetting(XhyActivity activity);
}
