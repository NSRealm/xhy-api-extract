package com.info.config.web;

import com.info.config.anno.ShIdDomainMappingResolver;
import com.info.dao.XhyWebDomainSiteDao;
import com.shy.common.interceptor.DesensitizationContextInterceptor;
import com.shy.common.interceptor.SignValidInterceptor;
import com.shy.common.util.RedisUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;
import java.util.List;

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
    private RedisUtil redisUtil;
    @Resource
    private XhyWebDomainSiteDao webDomainSiteDao;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // registry.addResourceHandler("/shy/**").addResourceLocations("file:C:/TempData/SHY/");
        registry.addResourceHandler("/**").addResourceLocations("classpath:/static/");
        registry.addResourceHandler("/doc.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
        argumentResolvers.add(new ShIdDomainMappingResolver(true, redisUtil, webDomainSiteDao));
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new DesensitizationContextInterceptor());
        registry.addInterceptor(signValidInterceptor);
    }

}
