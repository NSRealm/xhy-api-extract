package com.shy.db.service.impl;

import com.shy.common.util.FunctionUtils;
import com.shy.db.dao.XhyMembershipPaymentMapper;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.spi.order.PaySearchFilter;
import com.shy.db.spi.order.PaySubjectInfo;
import com.shy.db.spi.order.PaySubjectResolver;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 会员支付主体展示 SPI 实现：按支付单回填「会员用户名或单位名」，覆盖会费缴纳/入会申请订单。
 */
@Service
public class MemberPaySubjectResolverImpl implements PaySubjectResolver {

    @Resource
    private XhyMembershipPaymentMapper membershipPaymentMapper;

    @Override
    public Map<Integer, PaySubjectInfo> getPaySubjectInfoByIds(List<Integer> ids, Integer shId) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return membershipPaymentMapper.getPaySubjectInfoByPayIds(ids, shId).stream()
                .collect(Collectors.toMap(PaySubjectInfo::getPayId, e -> e, FunctionUtils.mapMerge()));
    }

    @Override
    public List<Integer> getPayIdsByMemberName(Integer shId, String memberName) {
        return membershipPaymentMapper.getPayIdsByMemberName(shId, memberName);
    }

    @Override
    public List<Integer> getPayIdsByPaySubjectName(Integer shId, String paySubjectName, Long subjectId) {
        // 会费/入会没有「事项」维度，subjectId 忽略；展示口径与 getPayIdsByMemberName 保持一致（会员姓名或单位名）
        return membershipPaymentMapper.getPayIdsByMemberName(shId, paySubjectName);
    }

    @Override
    public List<Integer> getPayIdsBySearch(Integer shId, PaySearchFilter filter) {
        Integer orderType = filter.getOrderType();
        // 仅会费(1)/入会申请(7)列表由本域承接过滤，其余类型不产生限制
        if (orderType == null
                || (!Objects.equals(orderType, OrderTypeEnum.MEMBER_FEE.getOrderType())
                && !Objects.equals(orderType, OrderTypeEnum.MEMBER_APPLY.getOrderType()))) {
            return null;
        }
        List<Integer> payIds = null;
        // 分会过滤：老 SQL 仅会费列表走 xm.branch_id；入会列表走 pn.branch_id 本表列（由核心查询处理）
        if (Objects.equals(orderType, OrderTypeEnum.MEMBER_FEE.getOrderType()) && filter.getBranchId() != null) {
            payIds = membershipPaymentMapper.getPayIdsByBranch(shId, filter.getBranchId());
            if (payIds.isEmpty()) {
                return payIds;
            }
        }
        // 名称搜索：缴费主体(mp)与入会主体(ma)都可能命中，与列表范围 in(1,7) 一致
        if (filter.getMemberName() != null) {
            List<Integer> namePayIds = membershipPaymentMapper.getPayIdsByMemberName(shId, filter.getMemberName());
            if (namePayIds.isEmpty()) {
                return namePayIds;
            }
            payIds = payIds == null ? namePayIds : intersect(payIds, namePayIds);
        }
        return payIds;
    }

    /**
     * 多个过滤条件反查结果取交集（AND 语义，与老 SQL 多条件叠加一致）。
     */
    private List<Integer> intersect(List<Integer> a, List<Integer> b) {
        Set<Integer> set = new HashSet<>(b);
        return a.stream().filter(set::contains).distinct().collect(Collectors.toList());
    }

    @Override
    public List<Integer> getSupportedOrderTypes() {
        return Arrays.asList(OrderTypeEnum.MEMBER_FEE.getOrderType(), OrderTypeEnum.MEMBER_APPLY.getOrderType());
    }
}
