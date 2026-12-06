package com.shy.db.noRuleStrategy;

import com.shy.common.enums.NoTypeEnum;
import com.shy.common.enums.XhyNoEnum;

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
public class NoRuleFactory implements ApplicationListener<ContextRefreshedEvent> {

    private Map<String, NoRuleStrategy> map;

    @Resource
    private ApplicationContext applicationContext;

    public NoRuleStrategy getByType(XhyNoEnum noEnum, NoTypeEnum noTypeEnum){
        if(map.containsKey(String.valueOf(noEnum.getType()))){
            return map.get(String.valueOf(noEnum.getType()));
        }
        return map.get(noEnum.getType() + "_" + noTypeEnum.getType());
    }

    public NoRuleStrategy getByType(Integer noEnum, Integer noTypeEnum){
        if(map.containsKey(String.valueOf(noEnum))){
            return map.get(String.valueOf(noEnum));
        }
        return map.get(noEnum + "_" + noTypeEnum);
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 只处理本 Bean 所在上下文的事件：子上下文（Feign 等）也会触发刷新，此时主上下文可能仍在初始化，
        // getBeansOfType 会拿到不全的 Bean 快照；刷新后收集可保证集合完整（xhy Bean 循环依赖治理 #4049）
        if (event.getApplicationContext() != applicationContext) {
            return;
        }
        map = new HashMap<>(8);
        Map<String, NoRuleStrategy> beans = applicationContext.getBeansOfType(NoRuleStrategy.class);
        for (Map.Entry<String, NoRuleStrategy> entry : beans.entrySet()) {
            NoRuleStrategy noRuleStrategy = entry.getValue();
            NoRuleHandler annotation = AopUtils.getTargetClass(noRuleStrategy).getAnnotation(NoRuleHandler.class);
            if (annotation == null) {
                continue;
            }
            NoTypeEnum[] noTypeEnums = annotation.noType();
            for (NoTypeEnum noTypeEnum : noTypeEnums) {
                if (noTypeEnum.getType() == NoTypeEnum.COMMON_NO.getType()) {
                    map.put(String.valueOf(annotation.type().getType()), noRuleStrategy);
                } else {
                    map.put(annotation.type().getType() + "_" + noTypeEnum.getType(), noRuleStrategy);
                }
            }
        }
    }

}
