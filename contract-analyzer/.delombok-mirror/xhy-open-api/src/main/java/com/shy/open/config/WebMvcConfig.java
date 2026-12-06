package com.shy.open.config;

import com.shy.common.interceptor.DesensitizationContextInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/11/2
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new DesensitizationContextInterceptor());
    }

}
