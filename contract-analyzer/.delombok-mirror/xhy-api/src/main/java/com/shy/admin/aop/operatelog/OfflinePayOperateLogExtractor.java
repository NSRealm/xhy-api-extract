package com.shy.admin.aop.operatelog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.service.MemberService;
import com.shy.db.service.PayNotifyService;
import com.shy.common.interceptor.OperateLog.AbstractOperateLogContentExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Collection;
import java.util.Set;

/**
 * 对公转账审核操作日志内容提取
 */
@Component
@Order(100)
public class OfflinePayOperateLogExtractor extends AbstractOperateLogContentExtractor<Object> {

    private static final Set<AdminOperateEnum> SUPPORTED = Collections.singleton(AdminOperateEnum.OFFLINE_PAY_AUDIT);

    @Autowired
    private PayNotifyService payNotifyService;

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, Object param) {
        if (param instanceof Collection) {
            return "订单ID:" + param;
        }
        TkPayNotify notify = payNotifyService.getById((Integer) param);
        return notify == null ? "订单ID:" + param : "订单号:" + notify.getOutTradeNo();
    }
}
