package com.shy.db.service.impl;

import com.shy.common.util.BatchExecutor;
import com.shy.db.dao.XhyChamberOrderItemMapper;
import com.shy.db.entity.XhyChamberOrderItem;
import com.shy.db.service.OrderItemService;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 订单明细 Service 实现，使用 tkMyBatis Example
 *
 * @author system
 */
@Service
public class OrderItemServiceImpl implements OrderItemService {

    @Resource
    private XhyChamberOrderItemMapper orderItemMapper;

    @Override
    public List<XhyChamberOrderItem> listByOrderId(Integer orderId) {
        if (orderId == null) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyChamberOrderItem.class);
        example.or().andEqualTo("orderId", orderId);
        example.setOrderByClause("id ASC");
        return orderItemMapper.selectByExample(example);
    }

    @Override
    public List<XhyChamberOrderItem> listByOrderIds(List<Integer> orderIds) {
        if (orderIds == null || orderIds.isEmpty()) {
            return Collections.emptyList();
        }
        // 导出等调用可能超过千单，沿用统一批量工具，避免超长 IN。
        return BatchExecutor.batch(orderIds, batch -> {
            ZPExample example = new ZPExample(XhyChamberOrderItem.class);
            example.or().andIn("orderId", batch);
            example.setOrderByClause("order_id ASC, id ASC");
            return orderItemMapper.selectByExample(example);
        });
    }

    @Override
    public void insertBatch(List<XhyChamberOrderItem> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        Date now = new Date();
        for (XhyChamberOrderItem item : items) {
            item.setCreateTime(now);
            item.setUpdateTime(now);
            orderItemMapper.insertSelective(item);
        }
    }
}
