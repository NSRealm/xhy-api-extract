package com.shy.admin.aop.operatelog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.interceptor.OperateLog.AbstractOperateLogContentExtractor;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhySignUpRequest;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.service.PayNotifyService;
import com.shy.db.service.SignUpRequestService;
import com.shy.db.service.SignUpUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 管理员代支付操作日志内容提取。
 * <p>
 * 提取发生在代支付之前：代支付会连带修复订单删除标记、报名取消状态与名额，
 * 只记录结果无法判断这次是不是异常修复，所以把操作前的关键状态一并落进日志。
 */
@Component
@Order(92)
public class SignUpPayByAdminOperateLogExtractor extends AbstractOperateLogContentExtractor<Long> {

    private static final Set<AdminOperateEnum> SUPPORTED = Collections.singleton(AdminOperateEnum.PAY_BY_ADMIN);

    @Autowired
    private SignUpRequestService signUpRequestService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private PayNotifyService payNotifyService;

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, Long param) {
        if (param == null) {
            return "报名ID:null";
        }
        StringBuilder content = new StringBuilder("报名ID:").append(param);
        XhySignUpRequest request = signUpRequestService.findById(param);
        if (request != null) {
            content.append("，取消状态:").append(request.getCancelStatus())
                    .append("，名额:").append(request.getBuyNum());
            if (request.getPyId() != null && request.getPyId() > 0) {
                TkPayNotify notify = payNotifyService.getById(request.getPyId());
                if (notify == null) {
                    content.append("，订单ID:").append(request.getPyId()).append("(不存在)");
                } else {
                    content.append("，订单号:").append(notify.getOutTradeNo())
                            .append("，支付状态:").append(notify.getPayStatus())
                            .append("，订单已删除:").append(Objects.equals(notify.getDeleted(), 1) ? 1 : 0);
                }
            } else {
                content.append("，无支付订单");
            }
        }
        // 报名人状态去重后展示：多人报名时不逐人展开，避免日志内容过长
        List<XhySignUpUser> users = signUpUserService.getListByRequestId(param);
        if (users != null && !users.isEmpty()) {
            String statuses = users.stream()
                    .map(XhySignUpUser::getRegistrationStatus)
                    .filter(Objects::nonNull)
                    .distinct()
                    .sorted()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
            content.append("，报名人数:").append(users.size()).append("，报名状态:[").append(statuses).append("]");
        }
        return content.toString();
    }
}
