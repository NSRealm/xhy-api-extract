package com.shy.db.pay.context;

import com.shy.db.enums.OrderTypeEnum;
import com.shy.db.pay.annotation.PayHandler;
import com.shy.db.pay.handler.AbstractPayHandler;
import org.springframework.aop.support.AopUtils;


import org.springframework.context.ApplicationContext;
import javax.annotation.Resource;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.ApplicationListener;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author lxl
 * @date 2022/2/15
 * @desc
 */
@Component
@Order()
public class PayHandlerContext implements ApplicationListener<ContextRefreshedEvent> {

    private Map<Integer, AbstractPayHandler> map;

    private final Map<Integer, Integer> signMap;

    public PayHandlerContext() {
        signMap = new HashMap<>();
        signMap.put(OrderTypeEnum.ACTIVITY_FEE.getOrderType(), OrderTypeEnum.SIGN_FEE.getOrderType());
        signMap.put(OrderTypeEnum.TRAINING_FEE.getOrderType(), OrderTypeEnum.SIGN_FEE.getOrderType());
        signMap.put(OrderTypeEnum.EXAMINATION_FEE.getOrderType(), OrderTypeEnum.SIGN_FEE.getOrderType());
        signMap.put(OrderTypeEnum.EXHIBITION_FEE.getOrderType(), OrderTypeEnum.SIGN_FEE.getOrderType());
        signMap.put(OrderTypeEnum.CONTINUE_EDUCATION.getOrderType(), OrderTypeEnum.SIGN_FEE.getOrderType());
    }

    @Resource
    private ApplicationContext applicationContext;

    public AbstractPayHandler getPayHandler(int orderType) {
        //报名相关的处理器统一使用signUpPayHandler处理
        return map.get(signMap.getOrDefault(orderType, orderType));
    }

    /**
     * 订单类型是否最终由 SignUpPayHandler 处理。报名统一订单 10 与历史别名 3/5/6/9/13 都返回 true，
     * 调用方据此执行报名身份覆盖，不能只判断 10，否则别名可绕过 Principal 绑定。
     */
    public boolean isSignUpOrderType(Integer orderType) {
        if (orderType == null) {
            return false;
        }
        return Objects.equals(signMap.getOrDefault(orderType, orderType), OrderTypeEnum.SIGN_FEE.getOrderType());
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 只处理本 Bean 所在上下文的事件：子上下文（Feign 等）也会触发刷新，此时主上下文可能仍在初始化，
        // getBeansOfType 会拿到不全的 Bean 快照；刷新后收集可保证集合完整（xhy Bean 循环依赖治理 #4049）
        if (event.getApplicationContext() != applicationContext) {
            return;
        }
        map = new HashMap<>(8);
        Map<String, AbstractPayHandler> beans = applicationContext.getBeansOfType(AbstractPayHandler.class);
        for (Map.Entry<String, AbstractPayHandler> entry : beans.entrySet()) {
            AbstractPayHandler payHandler = entry.getValue();
            PayHandler annotation = AopUtils.getTargetClass(payHandler).getAnnotation(PayHandler.class);
            map.put(annotation.type().getOrderType(), payHandler);
        }
    }
}
