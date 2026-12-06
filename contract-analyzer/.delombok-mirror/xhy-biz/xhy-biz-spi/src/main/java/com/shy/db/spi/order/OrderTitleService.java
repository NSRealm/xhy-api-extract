package com.shy.db.spi.order;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 订单标题服务 SPI。
 * 各实现通过 {@link #getSupportedOrderTypes()} 声明自己支持的订单类型，
 * 框架层通过自动发现即可查到对应策略，无需枚举依赖具体 Service 类。
 *
 * @author lxl
 * @date 2022/1/7
 */
public interface OrderTitleService {

    Map<String, String> getTitleMapByIds(List<? extends Number> ids, Integer shId);

    /**
     * 返回本实现支持的 OrderTypeEnum.orderType 列表。
     * 默认返回空列表（旧实现无需改动即可兼容）。
     */
    default List<Integer> getSupportedOrderTypes() {
        return Collections.emptyList();
    }
}
