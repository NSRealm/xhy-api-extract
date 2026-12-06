package com.shy.db.spi.order;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 支付主体展示 SPI：各业务域（报名/会费/捐赠…）按支付单 id 提供展示主体（报名人/会员/单位名），
 * 供支付核心按 orderType 自动发现后批量回填，避免支付模块反向 JOIN 业务表。
 *
 * @author lxl
 */
public interface PaySubjectResolver {

    /**
     * 按支付单 id（zp_pay_notify.id）批量返回展示主体信息（paySubject + 报名 requestId）。
     * 列表/导出口径：报名类会给已退款、退款中的人加后缀，便于对账。
     */
    Map<Integer, PaySubjectInfo> getPaySubjectInfoByIds(List<Integer> ids, Integer shId);

    /**
     * 开票备注用的支付主体。报名类实现会排除已退款/退款中的参会人，避免把退款姓名带进发票；
     * 其它域默认与 {@link #getPaySubjectInfoByIds(List, Integer)} 一致。
     */
    default Map<Integer, PaySubjectInfo> getInvoicePaySubjectInfoByIds(List<Integer> ids, Integer shId) {
        return getPaySubjectInfoByIds(ids, shId);
    }

    /**
     * 按名称反查匹配的支付单 id（用于 memberName 搜索，保持 SQL 分页语义）。
     */
    default List<Integer> getPayIdsByMemberName(Integer shId, String memberName) {
        return Collections.emptyList();
    }

    /**
     * 按「被支付对象」展示名称反查支付单 id（服务订单列表的被支付对象筛选）。
     * 与 {@link #getPayIdsByMemberName} 的区别：语义固定为展示列 paySubject，且支持按事项（subjectId）收窄。
     *
     * @param subjectId 事项 id（可空；报名类实现可据此走事项级反查，其余实现忽略）
     * @return null 表示本实现不承接该条件（不产生限制）；空集合表示无匹配（调用方短路空页）
     */
    default List<Integer> getPayIdsByPaySubjectName(Integer shId, String paySubjectName, Long subjectId) {
        return null;
    }

    /**
     * 按业务过滤条件（分会/签到状态/参会人/票种/名称搜索）反查匹配的支付单 id，
     * 核心查询以 pn.id in (...) 收口，保持 SQL 分页语义且避免支付核心 JOIN 业务表。
     * 返回 null 表示本实现无适用的过滤条件（不产生限制）；
     * 返回空集合表示过滤后无匹配，调用方直接短路空页。
     */
    default List<Integer> getPayIdsBySearch(Integer shId, PaySearchFilter filter) {
        return null;
    }

    /**
     * 按支付单 id 批量反查报名请求 id（报名类订单 requestId 回显用）。
     */
    default Map<Integer, Long> getRequestIdsByPayIds(List<Integer> payIds, Integer shId) {
        return Collections.emptyMap();
    }

    /**
     * 按支付单 id 批量反查票种名称（订单列表费用名回填用）。
     */
    default Map<Integer, String> getFeeNamesByPayIds(List<Integer> payIds, Integer shId) {
        return Collections.emptyMap();
    }

    /**
     * 按报名请求 id 批量反查是否团购优惠订单（订单列表团购标记回填用）。
     */
    default Map<Long, Boolean> getGroupDiscountOrderMap(List<Long> requestIds) {
        return Collections.emptyMap();
    }

    /**
     * 报名开票拆行所需的费用明细投影（票种价/数量/名称）。
     */
    default List<SignUserFeeInfo> getSignUserFees(Integer shId, Integer payId, String goodsName) {
        return Collections.emptyList();
    }

    /**
     * 返回本实现支持的 orderType 列表。
     */
    default List<Integer> getSupportedOrderTypes() {
        return Collections.emptyList();
    }
}
