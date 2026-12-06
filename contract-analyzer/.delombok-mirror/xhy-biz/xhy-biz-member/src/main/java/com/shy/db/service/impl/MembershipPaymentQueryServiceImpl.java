package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.db.dao.XhyMembershipPaymentMapper;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyMembershipPayment;
import com.shy.db.service.JobService;
import com.shy.db.service.MembershipPaymentQueryService;
import com.shy.db.service.PayNotifyService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 会费缴纳记录只读查询实现（member 域）。
 *
 * <p>方法体自 MembershipPaymentServiceImpl 整段搬入（原处改为转发，不在两边各留一份实现），
 * 使 MemberFeeServiceImpl 不必再注入承担写路径的 MembershipPaymentService
 * （xhy Bean 循环依赖治理 #4049 环3）。方法名与拆分前完全一致，数据源读写库路由不变（find/get 前缀 → 读库）。</p>
 */
@Service
public class MembershipPaymentQueryServiceImpl implements MembershipPaymentQueryService {

    /** 对公待审、未到账、已支付尚未落生效。微信预下单/取消均为 -2，不计入以免取消后无法再缴。 */
    private static final Set<Integer> IN_FLIGHT_PAY_STATUS =
            Collections.unmodifiableSet(new HashSet<>(Arrays.asList(0, -3, 1)));

    @Autowired
    private XhyMembershipPaymentMapper membershipPaymentMapper;
    /** 只读支付单直调（order 是基础包，业务域直调其 Service，不为只读再包 SPI） */
    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private JobService jobService;

    @Override
    public List<XhyMembershipPayment> findByMemberId(Integer shId, List<Long> memberIds, Boolean effective) {
        ZPExample example = new ZPExample(XhyMembershipPayment.class);
        Example.Criteria criteria = example.and()
                .andEqualTo("deleted", 0)
                .andEqualTo("shId", shId);

        if(CollUtil.isNotEmpty(memberIds)){
            criteria.andIn("memberId", memberIds);
        }
        if(effective != null){
            criteria.andEqualTo("effective", effective);
        }
        return membershipPaymentMapper.selectByExample(example);
    }

    @Override
    public List<XhyMembershipPayment> findInFlightUneffectivePayments(List<XhyMembershipPayment> payments) {
        if (CollUtil.isEmpty(payments)) {
            return Collections.emptyList();
        }
        List<Integer> payIds = payments.stream()
                .map(XhyMembershipPayment::getPayId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, TkPayNotify> notifyMap = CollUtil.isEmpty(payIds)
                ? Collections.emptyMap()
                : payNotifyService.getByIds(payIds);
        return payments.stream()
                .filter(payment -> isInFlightUneffective(payment, notifyMap.get(payment.getPayId())))
                .collect(Collectors.toList());
    }

    private boolean isInFlightUneffective(XhyMembershipPayment payment, TkPayNotify notify) {
        if (payment == null || Boolean.TRUE.equals(payment.getEffective())) {
            return false;
        }
        if (payment.getPayId() == null) {
            return true;
        }
        // getByIds 已排除已删订单，查不到即可再缴
        if (notify == null) {
            return false;
        }
        Integer payStatus = notify.getPayStatus();
        return payStatus == null || IN_FLIGHT_PAY_STATUS.contains(payStatus);
    }

    @Override
    public Map<Integer, TKJob> getJobMap(List<XhyMembershipPayment> payments) {
        if (CollUtil.isEmpty(payments)) {
            return Collections.emptyMap();
        }
        List<Integer> jobIds = payments.stream().map(XhyMembershipPayment::getJobId).distinct().collect(Collectors.toList());

        List<TKJob> jobList = jobService.findByIds(jobIds);
        return jobList.stream().collect(Collectors.toMap(TKJob::getId, e -> e));
    }
}
