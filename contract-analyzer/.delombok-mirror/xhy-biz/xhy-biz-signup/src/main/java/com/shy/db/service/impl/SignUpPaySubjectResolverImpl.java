package com.shy.db.service.impl;

import com.shy.db.bo.PaySubjectUserBo;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.entity.XhySignUserFee;
import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.enums.RegistrationStatusEnum;
import com.shy.db.service.support.SignUpPayQuerySupport;
import com.shy.db.spi.order.PaySearchFilter;
import com.shy.db.spi.order.PaySubjectInfo;
import com.shy.db.spi.order.PaySubjectResolver;
import com.shy.db.spi.order.SignUserFeeInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 报名支付主体展示 SPI 实现：按支付单回填「报名人用户名」及「报名请求 id」，覆盖报名类订单（活动/培训/考试/展会报名）与继续教育。
 * <p>
 * 只依赖 mapper 与 mapper-only 的 {@link SignUpPayQuerySupport}，不注入 SignUpRequestService/SignUpFeeService：
 * 本类是 order 域 PayNotifyServiceImpl 注入的 {@code List<PaySubjectResolver>} 之一，若此处再依赖 signup 侧服务，
 * 就会形成「order → 本实现 → signup 服务 → order」装配环，只能靠 order 侧 @Lazy 遮蔽（#4049 环1）。
 * 查询实现已下沉到支撑类，本类不再产生 service 依赖边。
 */
@Service
public class SignUpPaySubjectResolverImpl implements PaySubjectResolver {

    /**
     * 签到/参会人过滤仅活动/培训/考试三类生效（与老 SQL 的 JOIN 分支一致）；
     * 展会(9)只支持名称搜索，继续教育(13)不在本实现范围。
     */
    private static final List<Integer> CHECK_FILTER_ORDER_TYPES = Arrays.asList(
            OrderTypeEnum.ACTIVITY_FEE.getOrderType(),
            OrderTypeEnum.TRAINING_FEE.getOrderType(),
            OrderTypeEnum.EXAMINATION_FEE.getOrderType());

    @Resource
    private XhySignUpUserMapper signUpUserMapper;
    @Resource
    private SignUpPayQuerySupport signUpPayQuerySupport;

    @Override
    public Map<Integer, PaySubjectInfo> getPaySubjectInfoByIds(List<Integer> ids, Integer shId) {
        // 列表/导出仍带「已退款」「退款中」后缀，方便对账
        return buildPaySubjectInfoMap(ids, shId, false);
    }

    @Override
    public Map<Integer, PaySubjectInfo> getInvoicePaySubjectInfoByIds(List<Integer> ids, Integer shId) {
        // 开票备注不带入已退款/退款中的参会人姓名
        return buildPaySubjectInfoMap(ids, shId, true);
    }

    /**
     * 按支付单分组后再按人拼装；excludeRefunded 仅开票备注为 true，列表/导出为 false。
     */
    private Map<Integer, PaySubjectInfo> buildPaySubjectInfoMap(List<Integer> ids, Integer shId, boolean excludeRefunded) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        List<PaySubjectUserBo> rows = signUpUserMapper.getPaySubjectInfoByPayIds(ids, shId);
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Integer, List<PaySubjectUserBo>> grouped = new LinkedHashMap<>();
        for (PaySubjectUserBo row : rows) {
            if (row.getPayId() == null) {
                continue;
            }
            grouped.computeIfAbsent(row.getPayId(), k -> new ArrayList<>()).add(row);
        }
        Map<Integer, PaySubjectInfo> result = new LinkedHashMap<>();
        for (Map.Entry<Integer, List<PaySubjectUserBo>> entry : grouped.entrySet()) {
            result.put(entry.getKey(), buildPaySubjectInfo(entry.getKey(), entry.getValue(), excludeRefunded));
        }
        return result;
    }

    /**
     * 同一支付单下按参会者 id 去重并拼接展示名，顺序与 SQL 的 uu.id 一致。
     */
    private PaySubjectInfo buildPaySubjectInfo(Integer payId, List<PaySubjectUserBo> people, boolean excludeRefunded) {
        PaySubjectInfo info = new PaySubjectInfo();
        info.setPayId(payId);
        Set<Long> seenSignUserIds = new LinkedHashSet<>();
        List<String> names = new ArrayList<>();
        for (PaySubjectUserBo person : people) {
            // 按人 id 去重：同名两人仍会各自出现，避免旧 SQL DISTINCT username 把后一人吃掉
            if (person.getSignUserId() != null && !seenSignUserIds.add(person.getSignUserId())) {
                continue;
            }
            if (info.getRequestId() == null) {
                info.setRequestId(person.getRequestId());
            }
            // 开票备注跳过已退款/退款中的人，发票上只留仍有效的参会人
            if (excludeRefunded && isRefundedRegistration(person.getRegistrationStatus())) {
                continue;
            }
            String name = formatPaySubjectName(person.getUsername(), person.getRegistrationStatus());
            if (StringUtils.isNotBlank(name)) {
                names.add(name);
            }
        }
        info.setPaySubject(String.join(",", names));
        return info;
    }

    /**
     * 报名取消标「已退款」、退款过程中标「退款中」，列表/导出对账仍能看见。
     */
    private String formatPaySubjectName(String username, Integer registrationStatus) {
        if (StringUtils.isBlank(username)) {
            return username;
        }
        if (registrationStatus != null && registrationStatus == RegistrationStatusEnum.CANCEL.getStatus()) {
            return username + "(已退款)";
        }
        if (registrationStatus != null && registrationStatus == RegistrationStatusEnum.REFUNDING.getStatus()) {
            return username + "(退款中)";
        }
        return username;
    }

    /**
     * 报名取消(0)即业务上的已退款，退款中(-4)同样不应带进开票备注。
     */
    private boolean isRefundedRegistration(Integer registrationStatus) {
        if (registrationStatus == null) {
            return false;
        }
        return registrationStatus == RegistrationStatusEnum.CANCEL.getStatus()
                || registrationStatus == RegistrationStatusEnum.REFUNDING.getStatus();
    }

    @Override
    public List<Integer> getPayIdsByMemberName(Integer shId, String memberName) {
        return signUpUserMapper.getPayIdsByMemberName(shId, memberName);
    }

    @Override
    public List<Integer> getPayIdsByPaySubjectName(Integer shId, String paySubjectName, Long subjectId) {
        if (subjectId != null) {
            // 已选事项：subject_id → su_id → request_id 三跳反查，全部命中既有索引，
            // 把反查范围从「整租户/全平台报名人」收到「单个事项的报名人」
            return signUpUserMapper.getPayIdsBySubjectAndPaySubjectName(shId, subjectId, paySubjectName);
        }
        // 未选事项（全部/仅类别）：沿用既有名称反查 SQL，口径与列表展示的报名人姓名一致
        return signUpUserMapper.getPayIdsByMemberName(shId, paySubjectName);
    }

    @Override
    public List<Integer> getPayIdsBySearch(Integer shId, PaySearchFilter filter) {
        Integer orderType = filter.getOrderType();
        if (orderType == null) {
            // 「全部」视图：前端选了事项后就会展示「签到状态」「支付选项」，这两个条件必须照常反查，
            // 否则用户选了也不生效（表现为筛选失灵、列表原样返回）；其余业务条件维持老口径：
            // 分会/支付人由核心查询用 pn 本表列承接，主体名搜索在「全部」视图不生效。
            List<Integer> payIds = getPayIdsByFeeIdOrEmpty(filter.getFeeId());
            // 票种已命中为空：再查签到也不会有交集，直接返回空集合（与下方 orderType≠null 分支一致）
            if (payIds != null && payIds.isEmpty()) {
                return payIds;
            }
            if (filter.getCheckStatus() == null) {
                return payIds;
            }
            // 签到反查 SQL 自身限定 order_type in (3,5,6)，与「全部」视图叠加后只会命中报名类订单
            List<Integer> checkPayIds = signUpUserMapper.getPayIdsByCheckStatusAndUsers(shId, filter.getCheckStatus(), null);
            if (checkPayIds.isEmpty()) {
                return checkPayIds;
            }
            return payIds == null ? checkPayIds : intersect(payIds, checkPayIds);
        }
        if (!getSupportedOrderTypes().contains(orderType)) {
            return null;
        }
        // 票种过滤：feeId → payIds 反查（原装配层 signUpRequestService.getPyIdsByFeeId 并入本 SPI）
        List<Integer> payIds = getPayIdsByFeeIdOrEmpty(filter.getFeeId());
        // 传了票种却反查不到报名单 = 命中为空：必须返回空集合，当成「没填条件」会让筛选静默失效
        if (payIds != null && payIds.isEmpty()) {
            return Collections.emptyList();
        }
        // 签到/参会人过滤仅 3/5/6 生效；userIds 为空列表时不作为条件（防御，业务侧已提前短路）
        boolean applyCheckUserFilter = CHECK_FILTER_ORDER_TYPES.contains(orderType)
                && (filter.getCheckStatus() != null
                    || (filter.getUserIds() != null && !filter.getUserIds().isEmpty()));
        if (applyCheckUserFilter) {
            List<Long> userIds = (filter.getUserIds() != null && !filter.getUserIds().isEmpty()) ? filter.getUserIds() : null;
            List<Integer> checkPayIds = signUpUserMapper.getPayIdsByCheckStatusAndUsers(shId, filter.getCheckStatus(), userIds);
            if (checkPayIds.isEmpty()) {
                return checkPayIds;
            }
            // 必须与票种结果取交集：原来直接赋值会覆盖 payIds，「支付选项」+「签到状态/参会人」同选时票种条件被丢掉
            payIds = payIds == null ? checkPayIds : intersect(payIds, checkPayIds);
        }
        // 名称搜索：报名人用户名模糊匹配（会费类由 member 域承接，本域只处理报名类）
        if (filter.getMemberName() != null) {
            List<Integer> namePayIds = signUpUserMapper.getPayIdsByMemberName(shId, filter.getMemberName());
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

    /**
     * 票种(feeId) → 支付单 id 列表：未传票种返回 null（= 不产生限制）；
     * 传了票种但反查不到任何报名单时返回空集合（= 命中为空）。
     * 支撑层查不到时给的是 null，若直接透传，上层会把它当成「没有过滤条件」而丢掉这个筛选。
     */
    private List<Integer> getPayIdsByFeeIdOrEmpty(Long feeId) {
        if (feeId == null) {
            return null;
        }
        List<Integer> feePayIds = signUpPayQuerySupport.getPyIdsByFeeId(feeId);
        return feePayIds == null ? Collections.emptyList() : feePayIds;
    }

    @Override
    public Map<Integer, Long> getRequestIdsByPayIds(List<Integer> payIds, Integer shId) {
        return signUpPayQuerySupport.getRequestIdByPyIds(payIds);
    }

    @Override
    public Map<Integer, String> getFeeNamesByPayIds(List<Integer> payIds, Integer shId) {
        return signUpPayQuerySupport.getFeeNamesByPyIds(payIds);
    }

    @Override
    public Map<Long, Boolean> getGroupDiscountOrderMap(List<Long> requestIds) {
        return signUpPayQuerySupport.getGroupDiscountOrderMap(requestIds);
    }

    @Override
    public List<SignUserFeeInfo> getSignUserFees(Integer shId, Integer payId, String goodsName) {
        List<XhySignUserFee> fees = signUpPayQuerySupport.getSignUserFees(shId, payId, goodsName);
        if (fees == null || fees.isEmpty()) {
            return Collections.emptyList();
        }
        // 实体转 spi 投影（开票拆行只需单价/数量/名称）
        return fees.stream().map(f -> {
            SignUserFeeInfo info = new SignUserFeeInfo();
            info.setChangeFee(f.getChangeFee());
            info.setBuyNum(f.getBuyNum());
            info.setFeeName(f.getFeeName());
            return info;
        }).collect(Collectors.toList());
    }

    @Override
    public List<Integer> getSupportedOrderTypes() {
        // 覆盖报名类 + 继续教育(13)：老 fillSignUpPaySubject 同样按 sign_up_request.py_id 反查，数据源一致
        List<Integer> types = new ArrayList<>(OrderTypeEnum.signUpOrderTypes());
        types.add(OrderTypeEnum.CONTINUE_EDUCATION.getOrderType());
        return types;
    }
}
