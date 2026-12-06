package com.shy.db.service;

import com.shy.db.entity.XhyChamberOrderItem;

import java.util.List;

/**
 * 订单明细 Service
 *
 * @author system
 */
public interface OrderItemService {

    /**
     * 根据订单ID查询明细列表
     */
    List<XhyChamberOrderItem> listByOrderId(Integer orderId);

    /**
     * 根据订单ID列表批量查询明细
     */
    List<XhyChamberOrderItem> listByOrderIds(List<Integer> orderIds);

    /**
     * 批量插入订单明细
     */
    void insertBatch(List<XhyChamberOrderItem> items);
}
