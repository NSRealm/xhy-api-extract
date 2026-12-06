package com.shy.db.scoreRuleStrategy;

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
public class ScoreRuleFactory implements ApplicationListener<ContextRefreshedEvent> {

    private Map<Integer, ScoreRuleStrategy> map;

    @Resource
    private ApplicationContext applicationContext;

    public ScoreRuleStrategy getByType(ScoreRuleTypeEnum typeEnum) {
        return map.get(typeEnum.getType());
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 只处理本 Bean 所在上下文的事件：子上下文（Feign 等）也会触发刷新，此时主上下文可能仍在初始化，
        // getBeansOfType 会拿到不全的 Bean 快照；刷新后收集可保证集合完整（xhy Bean 循环依赖治理 #4049）
        if (event.getApplicationContext() != applicationContext) {
            return;
        }
        map = new HashMap<>(8);
        Map<String, ScoreRuleStrategy> beans = applicationContext.getBeansOfType(ScoreRuleStrategy.class);
        for (Map.Entry<String, ScoreRuleStrategy> entry : beans.entrySet()) {
            ScoreRuleStrategy scoreRuleStrategy = entry.getValue();
            ScoreRuleHandler annotation = AopUtils.getTargetClass(scoreRuleStrategy).getAnnotation(ScoreRuleHandler.class);
            map.put(annotation.type().getType(), scoreRuleStrategy);
        }
    }

}
