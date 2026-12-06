package com.shy.db.service.impl;

import cn.hutool.core.date.DateUtil;
import com.shy.db.entity.XhyMembershipPayment;
import com.shy.db.dao.XhyMembershipPaymentMapper;
import com.shy.db.util.ZPExample;
import com.shy.db.spi.order.MemberFeeTitleResolver;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 会费订单标题回填实现（member 域）：
 * 原 PayNotifyServiceImpl#setTitle 的会费分支上提至此，按缴费年度/终身计算标题。
 */
@Service
public class MemberFeeTitleResolverImpl implements MemberFeeTitleResolver {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberFeeTitleResolverImpl.class);
    // 只读查询直查 mapper（原 MembershipPaymentService#getRecordByNotifyIds 整段搬入，避免依赖该服务成环，#4049 环3）
    @Resource
    private XhyMembershipPaymentMapper membershipPaymentMapper;

    @Override
    public Map<Integer, String> getTitlesByPayIds(List<Integer> payIds, Integer shId) {
        if (payIds == null || payIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Integer, XhyMembershipPayment> paymentMap = getRecordByNotifyIds(payIds);
        Map<Integer, String> titles = new HashMap<>();
        paymentMap.forEach((payId, payment) -> {
            // 结束时间缺失或 9999 年表示终身会费，否则按起止年度计算
            if (payment.getEndTime() == null || 9999 == DateUtil.year(payment.getEndTime())) {
                titles.put(payId, "终身会费");
                return;
            }
            try {
                int startYear = DateUtil.year(payment.getStartTime());
                int endYear = DateUtil.year(payment.getEndTime());
                Integer payYears = payment.getPayYears();
                // 历史记录可能没有 pay_years，缺失时沿用原日期判断
                boolean singleYearPayment = payYears == null ? (startYear + 1 == endYear || startYear == endYear) : payYears <= 1;
                titles.put(payId, singleYearPayment ? startYear + "年会费" : startYear + "年-" + endYear + "年会费");
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
        });
        return titles;
    }

    /**
     * 按支付单号批量取会费支付记录（原 MembershipPaymentService#getRecordByNotifyIds，条件逐字照搬）
     */
    private Map<Integer, XhyMembershipPayment> getRecordByNotifyIds(List<Integer> notifyIds) {
        if (notifyIds.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(XhyMembershipPayment.class);
        example.and().andEqualTo("deleted", 0).andIn("payId", notifyIds);
        return membershipPaymentMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyMembershipPayment::getPayId, e -> e, (a, b) -> b));
    }
}
