package com.shy.common.event;

import org.springframework.context.ApplicationEvent;

/**
 * 产品详情浏览事件。
 * 详情接口只读，浏览量由监听器异步写主库。
 */
public class ProductViewEvent extends ApplicationEvent {

    private final Integer shId;

    private final Long productId;

    public ProductViewEvent(Integer shId, Long productId) {
        super(productId);
        this.shId = shId;
        this.productId = productId;
    }

    public Integer getShId() {
        return shId;
    }

    public Long getProductId() {
        return productId;
    }
}