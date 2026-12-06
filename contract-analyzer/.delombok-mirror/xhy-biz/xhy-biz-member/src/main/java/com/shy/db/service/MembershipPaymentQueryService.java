package com.shy.db.service;

import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyMembershipPayment;

import java.util.List;
import java.util.Map;

/**
 * 会费缴纳记录只读查询（member 域）：按会员取缴费记录、筛"处理中"记录、取关联职务。
 *
 * <p>从 {@link MembershipPaymentService} 拆出的只读面：MemberFeeServiceImpl 只为读这三项，
 * 本不需要注入承担写路径（新增/导入/逻辑删除/联动订单）的 MembershipPaymentService，
 * 而 MembershipPaymentServiceImpl 反向注入 MemberFeeService，两边互注即成环
 * （xhy Bean 循环依赖治理 #4049 环3）。写路径与事务仍留在 MembershipPaymentServiceImpl。</p>
 */
public interface MembershipPaymentQueryService {

    /**
     * 按会员批量取未删除的缴费记录（effective 为 null 表示不限是否生效）
     */
    List<XhyMembershipPayment> findByMemberId(Integer shId, List<Long> memberIds, Boolean effective);

    /**
     * 从未生效缴费中筛出仍在处理中的记录，口径同 {@link MembershipPaymentService#getInFlightPaymentCoveringYear}
     */
    List<XhyMembershipPayment> findInFlightUneffectivePayments(List<XhyMembershipPayment> payments);

    /**
     * 取缴费记录关联的职务 Map（jobId → 职务），一次批量查询避免循环内查库
     */
    Map<Integer, TKJob> getJobMap(List<XhyMembershipPayment> payments);
}
