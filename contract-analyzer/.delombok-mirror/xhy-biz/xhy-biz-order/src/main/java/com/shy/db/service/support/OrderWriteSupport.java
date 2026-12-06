package com.shy.db.service.support;

import com.shy.db.dao.XhyChamberOrderMapper;
import com.shy.db.entity.XhyChamberOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 订单写操作支撑（order 域，只依赖 XhyChamberOrderMapper）。
 * <p>
 * 由 {@code OrderServiceImpl#updateOrder} 原样下沉而来（逻辑逐行一致）：原先 InvoiceServiceImpl 直接注入
 * OrderService 调用该方法，形成 {@code OrderServiceImpl ⇄ InvoiceServiceImpl} 的循环依赖。
 * 下沉为支撑类后双方都只依赖本类，依赖方向回到无环（xhy Bean 循环依赖治理 #4049 环4）。
 * <p>
 * 注意：原 updateOrder 未标 {@code @Transactional}（事务由调用方决定），本支撑类同样不加事务注解，
 * 以保持事务边界不变。
 */
@Component
public class OrderWriteSupport {

    @Autowired
    private XhyChamberOrderMapper orderMapper;

    /**
     * 更新订单：已支付时补支付状态与支付时间，并刷新更新时间（与原 OrderServiceImpl#updateOrder 等价）
     */
    public void updateOrder(XhyChamberOrder order, boolean isPaid) {
        if (isPaid) {
            order.setPayStatus(1);
            order.setPayTime(new Date());
        }
        order.setUpdateTime(new Date());
        orderMapper.updateByPrimaryKeySelective(order);
    }
}
