package com.shy.db.service.impl;

import com.shy.common.event.ProductViewEvent;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.db.dao.XhyProductLibMapper;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;

/**
 * 产品浏览量事件监听：异步写主库，失败只记录日志。
 */
@Component
public class ProductViewListener {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProductViewListener.class);
    @Resource
    private XhyProductLibMapper productLibMapper;

    @Async
    @EventListener
    @DataSource(DataSourceType.WRITE)
    public void onProductView(ProductViewEvent event) {
        try {
            productLibMapper.incrViewCount(event.getShId(), event.getProductId());
        } catch (Exception e) {
            // 浏览量不是核心数据，写失败不能反向影响详情页
            log.warn("产品浏览量更新失败，shId={}, id={}", event.getShId(), event.getProductId(), e);
        }
    }
}
