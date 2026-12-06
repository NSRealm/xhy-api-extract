package com.shy.db.service.support;

import cn.hutool.core.collection.CollUtil;
import com.shy.db.dao.XhySignRequestFeeMapper;
import com.shy.db.dao.XhySignUpRequestMapper;
import com.shy.db.dao.XhySignUserFeeMapper;
import com.shy.db.dto.OrderFeeNameDto;
import com.shy.db.entity.XhySignRequestFee;
import com.shy.db.entity.XhySignUpRequest;
import com.shy.db.entity.XhySignUserFee;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 报名支付主体展示所需的只读查询支撑（signup 域，只依赖 3 个 mapper）：
 * 支付单 → 报名请求/票种/费用明细的反查，供 order 域的 {@code PaySubjectResolver} SPI 实现使用。
 * <p>
 * 方法体整段搬自 {@code SignUpRequestServiceImpl} / {@code SignUpFeeServiceImpl}（条件与语句逐字照搬），
 * 两个服务的同名方法改为转发本支撑，不留重复实现。
 * <p>
 * 目的（xhy Bean 循环依赖治理 #4049 环1）：{@code SignUpPaySubjectResolverImpl} 原先注入
 * {@link com.shy.db.service.SignUpRequestService}/{@link com.shy.db.service.SignUpFeeService}，
 * 而 order 域 {@code PayNotifyServiceImpl} 又以 {@code @Lazy List<PaySubjectResolver>} 注入各域实现，
 * 形成「order → signup SPI 实现 → signup 服务 → order」装配环；改走本支撑后 SPI 实现只剩 mapper 叶子边，
 * 该环断开，order 侧与 signup 侧被遮蔽的 @Lazy 才能删除（与 r41522 改薄 MemberReadSpiImpl 同款做法）。
 * <p>
 * 约束：本类只允许注入 Mapper / 公共工具，不得注入任何业务 Service；只读查询不做写库路由声明
 * （由调用方 Service 的路由决定，与原先经 Service 查询的行为一致）。
 */
@Component
public class SignUpPayQuerySupport {

    /** 团体折扣来源标记（与 SignUpRequestServiceImpl 中的同名常量保持一致） */
    private static final String DISCOUNT_SOURCE_GROUP = "group";

    @Resource
    private XhySignUpRequestMapper requestMapper;
    @Resource
    private XhySignRequestFeeMapper requestFeeMapper;
    @Resource
    private XhySignUserFeeMapper signUserFeeMapper;

    /**
     * 票种(feeId) → 支付单 id 列表反查
     * （搬自 SignUpRequestServiceImpl#getPyIdsByFeeId）
     */
    public List<Integer> getPyIdsByFeeId(Long feeId) {
        if (feeId == null) {
            return null;
        }
        ZPExample example = new ZPExample(XhySignRequestFee.class);
        example.or().andEqualTo("feeId", feeId);
        List<Long> requestIds = requestFeeMapper.selectByExample(example).stream()
                .map(XhySignRequestFee::getRequestId)
                .collect(Collectors.toList());
        if (requestIds.isEmpty()) {
            return null;
        }
        Map<Long, XhySignUpRequest> requestMap = getRequestMapByIds(requestIds);
        return requestMap.values().stream()
                .filter(e -> e.getPyId() != null && e.getPyId() > 0)
                .map(XhySignUpRequest::getPyId)
                .collect(Collectors.toList());
    }

    /**
     * 支付单 id → 报名请求 id 映射
     * （搬自 SignUpRequestServiceImpl#getRequestIdByPyIds）
     */
    public Map<Integer, Long> getRequestIdByPyIds(List<Integer> pyIds) {
        if (CollUtil.isEmpty(pyIds)) {
            return new HashMap<>(0);
        }
        return getRequestByPyIds(pyIds).entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey, (a, b) -> a));
    }

    /**
     * 支付单 id → 票种名称拼接（多票种去重后按请求 id 归并）
     * （搬自 SignUpRequestServiceImpl#getFeeNamesByPyIds）
     */
    public Map<Integer, String> getFeeNamesByPyIds(List<Integer> pyIds) {
        if (pyIds.isEmpty()) {
            return new HashMap<>(0);
        }
        Map<Long, Integer> reqPayMap = getRequestByPyIds(pyIds);
        Map<Long, String> map = getFeeNamesByRequestIds(new ArrayList<>(reqPayMap.keySet()));
        return map.entrySet().stream().collect(Collectors.toMap(e -> reqPayMap.getOrDefault(e.getKey(), 0),
                Map.Entry::getValue, (a, b) -> a));
    }

    /**
     * 报名请求是否属于团体折扣单（用于支付/开票展示分组信息）
     * （搬自 SignUpRequestServiceImpl#getGroupDiscountOrderMap）
     */
    public Map<Long, Boolean> getGroupDiscountOrderMap(List<Long> requestIds) {
        if (CollUtil.isEmpty(requestIds)) {
            return new HashMap<>(0);
        }
        List<Long> distinctRequestIds = requestIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (distinctRequestIds.isEmpty()) {
            return new HashMap<>(0);
        }

        ZPExample example = new ZPExample(XhySignRequestFee.class);
        example.or().andIn("requestId", distinctRequestIds)
                .andEqualTo("deleted", 0)
                .andEqualTo("discountSource", DISCOUNT_SOURCE_GROUP);
        Set<Long> groupRequestIds = requestFeeMapper.selectByExample(example).stream()
                .map(XhySignRequestFee::getRequestId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        return distinctRequestIds.stream().collect(Collectors.toMap(e -> e, groupRequestIds::contains, (a, b) -> a));
    }

    /**
     * 按支付单取报名费用明细行（开票拆行用）
     * （搬自 SignUpFeeServiceImpl#getSignUserFees）
     */
    public List<XhySignUserFee> getSignUserFees(Integer shId, Integer notifyId, String goodsName) {
        return signUserFeeMapper.getSignUserFees(shId, notifyId, goodsName);
    }

    /**
     * 按报名请求 id 取请求信息（未删除）
     * （搬自 SignUpRequestServiceImpl#getRequestByIds）
     */
    public List<XhySignUpRequest> getRequestByIds(List<Long> requestIds) {
        if (requestIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhySignUpRequest.class);
        example.and().andIn("id", requestIds).andEqualTo("deleted", false);
        return requestMapper.selectByExample(example);
    }

    /**
     * 按报名请求 id 取 id→请求 映射
     * （搬自 SignUpRequestServiceImpl#getRequestMapByIds）
     */
    public Map<Long, XhySignUpRequest> getRequestMapByIds(List<Long> requestIds) {
        return getRequestByIds(requestIds).stream().collect(Collectors.toMap(XhySignUpRequest::getId, e -> e));
    }

    /**
     * 按支付单 id 取 请求 id→支付单 id 映射（未删除）
     * （搬自 SignUpRequestServiceImpl#getRequestByPyIds）
     */
    public Map<Long, Integer> getRequestByPyIds(List<Integer> pyIds) {
        ZPExample example = new ZPExample(XhySignUpRequest.class);
        example.and().andEqualTo("deleted", 0)
                .andIn("pyId", pyIds);
        List<XhySignUpRequest> requests = requestMapper.selectByExample(example);
        return requests.stream().collect(Collectors.toMap(XhySignUpRequest::getId, XhySignUpRequest::getPyId));
    }

    /**
     * 按报名请求 id 取 请求 id→票种名称 映射
     * （搬自 SignUpRequestServiceImpl#getFeeNamesByRequestIds）
     */
    public Map<Long, String> getFeeNamesByRequestIds(List<Long> requestIds) {
        if (requestIds.isEmpty()) {
            return new HashMap<>(0);
        }
        List<OrderFeeNameDto> list = requestFeeMapper.getFeeNamesByRequestIds(requestIds);
        return list.stream().collect(Collectors.toMap(OrderFeeNameDto::getRequestId, OrderFeeNameDto::getFeeNames));
    }
}
