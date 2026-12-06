package com.shy.db.eleInvoice.context;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.db.eleInvoice.annotation.EleInvoiceType;
import com.shy.db.eleInvoice.handler.EleInvoiceHandler;
import com.shy.db.entity.XhyEleInvoiceInfo;
import com.shy.db.service.EleInvoiceService;

import org.springframework.aop.support.AopUtils;


import org.springframework.context.ApplicationContext;
import javax.annotation.Resource;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.ApplicationListener;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @author lxl
 * @date 2024/9/9
 * @desc
 */
@Component
@Order()
public class EleInvoiceHandlerContext implements ApplicationListener<ContextRefreshedEvent> {

    private Map<Integer, EleInvoiceHandler> map;

    @Resource
    private ApplicationContext applicationContext;

    private EleInvoiceService eleInvoiceService;

    public XhyEleInvoiceInfo getEleInvoiceInfo(Integer shId) {
        return eleInvoiceService.getByShId(shId);
    }

    public EleInvoiceHandler getHandler(Integer shId) {
        XhyEleInvoiceInfo eleInvoiceInfo = eleInvoiceService.getByShId(shId);
        if (eleInvoiceInfo == null) {
            throw new ValidateException("请先开通自动开票功能！");
        }
        return map.get(eleInvoiceInfo.getThirdType());
    }

    public EleInvoiceHandler getHandlerByThirdType(Integer thirdType) {
        return map.get(thirdType);
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 只处理本 Bean 所在上下文的事件：子上下文（Feign 等）也会触发刷新，此时主上下文可能仍在初始化，
        // getBeansOfType 会拿到不全的 Bean 快照；刷新后收集可保证集合完整（xhy Bean 循环依赖治理 #4049）
        if (event.getApplicationContext() != applicationContext) {
            return;
        }
        eleInvoiceService = applicationContext.getBean(EleInvoiceService.class);
        map = new HashMap<>(2);
        Map<String, EleInvoiceHandler> beans = applicationContext.getBeansOfType(EleInvoiceHandler.class);
        for (Map.Entry<String, EleInvoiceHandler> entry : beans.entrySet()) {
            EleInvoiceHandler invoiceHandler = entry.getValue();
            EleInvoiceType annotation = AopUtils.getTargetClass(invoiceHandler).getAnnotation(EleInvoiceType.class);
            map.put(annotation.value().getType(), invoiceHandler);
        }
    }
}
