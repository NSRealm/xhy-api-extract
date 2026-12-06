package com.shy.pcWeb.config;

import com.shy.common.interceptor.DesensitizationContextInterceptor;
import com.shy.common.interceptor.SignValidInterceptor;
import com.shy.common.interceptor.TenantShIdInterceptor;
import com.shy.common.util.TokenUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/11/2
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Resource
    private SignValidInterceptor signValidInterceptor;

    @Resource
    private TokenUtils tokenUtils;

    // ⚠️ 本类（WebMvcConfigurer）**不得注入 InfoClient（Feign）** —— #4049 实测的真环：
    // Spring Boot 的 EnableWebMvcConfiguration 创建时要 setConfigurers(List<WebMvcConfigurer>) 收齐所有
    // configurer，而 InfoClient 的创建链又要回到 EnableWebMvcConfiguration（全仓 26 处业务代码 eager 注入它，
    // 故它必然在普通服务创建途中被创建）⇒ configurer 构造期依赖 Feign 必然 BeanCurrentlyInCreationException。
    // 官网域名映射参数解析器（ShIdDomainMappingResolver，需要 InfoClient）改由 DomainMappingResolverRegistrar
    // 在上下文刷新完成后注册，那里不会再回到配置类的环。

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**").addResourceLocations("classpath:/static/");
        registry.addResourceHandler("/doc.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new DesensitizationContextInterceptor());
        registry.addInterceptor(signValidInterceptor);
        // 看板/数据空间按请求参数 shId 取数：已在认证链内，仍需校验 shId 与令牌租户一致，防跨租户改参
        registry.addInterceptor(new TenantShIdInterceptor(tokenUtils))
                .addPathPatterns("/admin/dashboard/**", "/admin/dataSpace/**");
    }

}
