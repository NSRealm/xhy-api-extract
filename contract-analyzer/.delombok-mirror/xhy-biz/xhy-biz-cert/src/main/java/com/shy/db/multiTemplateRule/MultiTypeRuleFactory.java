package com.shy.db.multiTemplateRule;

import com.shy.db.enums.CertMultiTypeEnum;
import org.springframework.aop.support.AopUtils;


import org.springframework.context.ApplicationContext;
import javax.annotation.Resource;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.ApplicationListener;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@Order()
public class MultiTypeRuleFactory implements ApplicationListener<ContextRefreshedEvent> {

    private Map<Integer, MultiTypeRuleStrategy> map;

    @Resource
    private ApplicationContext applicationContext;

    public MultiTypeRuleStrategy getByType(CertMultiTypeEnum multiTypeEnum) {
        return map.get(multiTypeEnum.getType());
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 只处理本 Bean 所在上下文的事件：子上下文（Feign 等）也会触发刷新，此时主上下文可能仍在初始化，
        // getBeansOfType 会拿到不全的 Bean 快照；刷新后收集可保证集合完整（xhy Bean 循环依赖治理 #4049）
        if (event.getApplicationContext() != applicationContext) {
            return;
        }
        map = new HashMap<>(8);
        Map<String, MultiTypeRuleStrategy> beans = applicationContext.getBeansOfType(MultiTypeRuleStrategy.class);
        for (Map.Entry<String, MultiTypeRuleStrategy> entry : beans.entrySet()) {
            MultiTypeRuleStrategy typeRuleStrategy = entry.getValue();
            MultiTypeRuleHandler annotation = AopUtils.getTargetClass(typeRuleStrategy).getAnnotation(MultiTypeRuleHandler.class);
            map.put(annotation.type().getType(), typeRuleStrategy);
        }
    }

}
