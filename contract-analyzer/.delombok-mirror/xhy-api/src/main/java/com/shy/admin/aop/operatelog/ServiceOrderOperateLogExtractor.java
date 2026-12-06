package com.shy.admin.aop.operatelog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.interceptor.OperateLog.AbstractOperateLogContentExtractor;
import com.shy.db.dto.InvoiceSaveDto;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhySignUpRequest;
import com.shy.db.service.PayNotifyService;
import com.shy.db.service.SignUpRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 服务订单财务操作日志内容提取
 */
@Component
@Order(100)
public class ServiceOrderOperateLogExtractor extends AbstractOperateLogContentExtractor<Object> {

    private static final Set<AdminOperateEnum> SUPPORTED = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            AdminOperateEnum.SERVICE_ORDER_REFUND,
            AdminOperateEnum.SERVICE_ORDER_REFUSE_REFUND,
            AdminOperateEnum.SERVICE_ORDER_INVOICE,
            AdminOperateEnum.SERVICE_ORDER_UPDATE_INVOICE,
            AdminOperateEnum.SERVICE_ORDER_NO_INVOICE,
            AdminOperateEnum.SERVICE_ORDER_RED_PUNCH,
            AdminOperateEnum.SERVICE_ORDER_PART_REFUND)));

    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private SignUpRequestService signUpRequestService;

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, Object param) {
        List<Integer> notifyIds = resolveNotifyIds(operate, param);
        if (notifyIds.isEmpty()) {
            return "";
        }

        Map<Integer, String> orderNoById = new HashMap<>();
        for (TkPayNotify notify : payNotifyService.getByIds(notifyIds).values()) {
            orderNoById.put(notify.getId(), notify.getOutTradeNo());
        }
        return notifyIds.stream()
                .map(id -> orderNoById.get(id) == null ? "订单ID:" + id : "订单号:" + orderNoById.get(id))
                .collect(Collectors.joining(","));
    }

    private List<Integer> resolveNotifyIds(AdminOperateEnum operate, Object param) {
        if (param instanceof Integer) {
            return Collections.singletonList((Integer) param);
        }
        if (param instanceof InvoiceSaveDto) {
            Integer notifyId = ((InvoiceSaveDto) param).getNotifyId();
            return notifyId == null ? Collections.emptyList() : Collections.singletonList(notifyId);
        }
        if (operate == AdminOperateEnum.SERVICE_ORDER_PART_REFUND && param instanceof Long) {
            XhySignUpRequest request = signUpRequestService.getRequestById((Long) param);
            Integer notifyId = request == null ? null : request.getPyId();
            return notifyId == null || notifyId <= 0
                    ? Collections.emptyList()
                    : Collections.singletonList(notifyId);
        }
        if (param instanceof List) {
            List<Integer> notifyIds = new ArrayList<>();
            for (Object value : (List<?>) param) {
                if (value instanceof Number) {
                    notifyIds.add(((Number) value).intValue());
                }
            }
            return notifyIds;
        }
        return Collections.emptyList();
    }
}
