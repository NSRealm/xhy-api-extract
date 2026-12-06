package com.shy.pcWeb.config;

import com.shy.common.client.InfoClient;
import com.shy.common.util.RedisUtil;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 上下文刷新完成后，把官网域名映射参数解析器 {@link ShIdDomainMappingResolver} 注册进 MVC。
 * <p>
 * 为什么不写在 {@link WebMvcConfig#addArgumentResolvers}（#4049 实测的真环，别再挪回去）：
 * WebMvcConfig 是 WebMvcConfigurer，而 Spring Boot 的 EnableWebMvcConfiguration 创建时要通过
 * setConfigurers 收齐【所有】WebMvcConfigurer；InfoClient（Feign）的创建链又要回到
 * EnableWebMvcConfiguration —— 于是 configurer 一旦在构造期需要 InfoClient 就必然形成
 * 「EnableWebMvcConfiguration → webMvcConfig → InfoClient → EnableWebMvcConfiguration」的环。
 * 注册挪到刷新之后，此时所有 configurer 与 MVC 基础设施都已就绪，再取 InfoClient 不会回到那一步
 * （与 {@code PayHandlerContext} 用 ContextRefreshedEvent 收集 handler 是同一种做法）。
 *
 * @author : lxl
 * @since : 2026/9/28
 */
@Component
public class DomainMappingResolverRegistrar implements ApplicationListener<ContextRefreshedEvent> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DomainMappingResolverRegistrar.class);
    @Resource
    private ApplicationContext applicationContext;
    /**
     * 防重复注册：上下文被多次刷新时只注册一次
     */
    private boolean registered;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 只处理本 Bean 所在上下文：Feign 子上下文（FeignContext）刷新时也会发事件，此时主上下文可能仍在初始化
        if (event.getApplicationContext() != applicationContext || registered) {
            return;
        }
        // 此刻 configurer 已全部就绪，取 InfoClient 不会再触发配置类的环
        RequestMappingHandlerAdapter adapter;
        try {
            adapter = applicationContext.getBean(RequestMappingHandlerAdapter.class);
        } catch (BeansException e) {
            // 拿不到（缺失或存在多个）时不注册也不抛：宁可少一个参数解析器，也不让启动失败；日志留痕便于排查
            log.error("官网域名映射参数解析器注册失败：未找到唯一的 RequestMappingHandlerAdapter", e);
            return;
        }
        List<HandlerMethodArgumentResolver> resolvers = adapter.getArgumentResolvers();
        if (resolvers == null) {
            // 适配器未完成初始化时该列表为 null，直接 set 会把默认解析器全冲掉，故不注册
            log.error("官网域名映射参数解析器注册失败：RequestMappingHandlerAdapter 尚未初始化");
            return;
        }
        // 插到最前：解析器自身只在参数带 @DomainMapping 时 supportsParameter 为真，不会抢占其它参数的解析
        List<HandlerMethodArgumentResolver> merged = new ArrayList<>(resolvers);
        merged.add(0, new ShIdDomainMappingResolver(true, applicationContext.getBean(RedisUtil.class), applicationContext.getBean(InfoClient.class)));
        adapter.setArgumentResolvers(merged);
        registered = true;
        log.info("已注册官网域名映射参数解析器 ShIdDomainMappingResolver（#4049 去 @Lazy 方案）");
    }
}
