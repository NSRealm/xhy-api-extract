package com.shy.admin.aop.operatelog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.interceptor.OperateLog.AbstractOperateLogContentExtractor;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhySignUpRequest;
import com.shy.db.service.PayNotifyService;
import com.shy.db.service.SignUpRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;

/**
 * 取消报名操作日志内容提取。
 * <p>
 * 取消报名会连带逻辑删除未到账的支付单，删除动作本身没有独立入口，
 * 所以在取消动作上把报名与订单号一并记下来，避免出现「订单被删却查不到是谁做的」。
 */
@Component
@Order(91)
public class SignUpCancelOperateLogExtractor extends AbstractOperateLogContentExtractor<Long> {

    private static final Set<AdminOperateEnum> SUPPORTED = Collections.singleton(AdminOperateEnum.CANCEL_SIGN_UP);

    @Autowired
    private SignUpRequestService signUpRequestService;
    @Autowired
    private PayNotifyService payNotifyService;

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, Long param) {
        XhySignUpRequest request = param == null ? null : signUpRequestService.findById(param);
        if (request == null) {
            return "报名ID:" + param;
        }
        if (request.getPyId() == null || request.getPyId() <= 0) {
            return "报名ID:" + param + "，无支付订单";
        }
        TkPayNotify notify = payNotifyService.getById(request.getPyId());
        if (notify == null) {
            return "报名ID:" + param + "，订单ID:" + request.getPyId();
        }
        return "报名ID:" + param + "，订单号:" + notify.getOutTradeNo()
                + "，支付状态:" + notify.getPayStatus() + "，已删除:" + notify.getDeleted();
    }
}
