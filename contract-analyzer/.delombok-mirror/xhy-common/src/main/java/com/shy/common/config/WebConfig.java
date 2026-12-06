package com.shy.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * @author lxl
 * @Description 配置自定义参数处理器
 * @createTime 2023年06月05日 14:00:00
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
        // 三个解析器内部统一走 AuthContext，不再各自注入 TokenUtils
        argumentResolvers.add(new RequestUserResolver());
        argumentResolvers.add(new LoginInfoResolver());
        // 管理端租户 id：由登录令牌解析，替代前端传参的 @RequestParam Integer shId
        argumentResolvers.add(new RequestShIdResolver());
    }
}
