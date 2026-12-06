package com.shy.admin.aop.operatelog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.interceptor.OperateLog.AbstractOperateLogContentExtractor;
import com.shy.db.dto.SignUpModifyFeeDto;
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
 * 改价操作日志内容提取。
 * <p>
 * 日志在改价执行前写入，这里取订单修改前的金额，与新金额一起落库，
 * 便于事后核对「谁把哪个订单从多少改成了多少」。
 */
@Component
@Order(93)
public class SignUpModifyFeeOperateLogExtractor extends AbstractOperateLogContentExtractor<SignUpModifyFeeDto> {

    private static final Set<AdminOperateEnum> SUPPORTED = Collections.singleton(AdminOperateEnum.MODIFY_ORDER_FEE);

    @Autowired
    private SignUpRequestService signUpRequestService;
    @Autowired
    private PayNotifyService payNotifyService;

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, SignUpModifyFeeDto param) {
        if (param == null) {
            return "报名ID:null";
        }
        StringBuilder content = new StringBuilder("报名ID:").append(param.getRequestId());
        XhySignUpRequest request = signUpRequestService.findById(param.getRequestId());
        if (request == null) {
            return content.append("，报名不存在，新金额:").append(param.getTotalFee()).toString();
        }
        // 报名尚未生成订单时，改价会现场创建订单，原金额记为「无支付订单」
        if (request.getPyId() == null || request.getPyId() <= 0) {
            content.append("，无支付订单");
        } else {
            TkPayNotify notify = payNotifyService.getById(request.getPyId());
            if (notify == null) {
                content.append("，订单ID:").append(request.getPyId()).append("(不存在)");
            } else {
                content.append("，订单号:").append(notify.getOutTradeNo())
                        .append("，原金额:").append(notify.getTotalFee());
            }
        }
        return content.append("，新金额:").append(param.getTotalFee()).toString();
    }
}
