package com.shy.admin.aop.operatelog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.interceptor.OperateLog.AbstractOperateLogContentExtractor;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.enums.PayTypeEnum;
import com.shy.db.service.PayNotifyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;

/**
 * 删除订单操作日志内容提取。
 * <p>
 * 提取发生在删除动作之前，把删除前的订单号、金额、支付方式、支付状态写进日志：
 * 订单被逻辑删除后，财务列表与对账都查不到这条记录，日志是唯一的追溯入口。
 */
@Component
@Order(90)
public class PayNotifyOperateLogExtractor extends AbstractOperateLogContentExtractor<Integer> {

    private static final Set<AdminOperateEnum> SUPPORTED = Collections.singleton(AdminOperateEnum.DELETE_PAY_NOTIFY);

    @Autowired
    private PayNotifyService payNotifyService;

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, Integer param) {
        TkPayNotify notify = payNotifyService.getById(param);
        if (notify == null) {
            return "订单ID:" + param;
        }
        return "订单号:" + notify.getOutTradeNo() + "，金额:" + notify.getTotalFee()
                + "，支付方式:" + PayTypeEnum.getInstance(notify.getPayType()).getDesc()
                + "，支付状态:" + notify.getPayStatus();
    }
}
