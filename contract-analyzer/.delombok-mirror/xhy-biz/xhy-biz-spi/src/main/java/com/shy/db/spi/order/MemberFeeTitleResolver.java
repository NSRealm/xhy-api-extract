package com.shy.db.spi.order;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 会费订单标题回填 SPI：会费/入会订单标题按缴费年度或终身计算，依赖会费缴费记录（member 域），
 * 由 member 域实现，支付核心按 payId 批量回填，避免核心反向依赖会员数据。
 *
 * @author lxl
 */
public interface MemberFeeTitleResolver {

    /**
     * 按支付单 id 批量返回会费标题（如 "2026年会费"、"2026年-2028年会费"、"终身会费"）；
     * 无缴费记录或计算失败的支付单不出现在结果中。
     */
    default Map<Integer, String> getTitlesByPayIds(List<Integer> payIds, Integer shId) {
        return Collections.emptyMap();
    }
}
