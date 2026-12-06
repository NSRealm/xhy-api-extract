package com.shy.common.config;

import cn.hutool.extra.spring.SpringUtil;
import com.shy.common.enums.Constants;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author lxl
 * @Description dev环境feignClient直接使用url请求
 * @createTime 2025年05月29日 12:13:00
 */
@Component
public class DevFeignInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        if (!Constants.isDev()) {
            return;
        }
        // 动态设置目标URL
        String serviceName = template.feignTarget().name();
        //负载均衡请求的url
        String url = template.feignTarget().url();
        //替换成对应的端口
        switch (serviceName) {
            case "xhy-info-service":
                template.target(url.replace(serviceName, "localhost:8096"));
                break;
            case "xhy-es":
                template.target(url.replace(serviceName, "localhost:8094"));
                break;
            case "xhy-declare":
                template.target(url.replace(serviceName, "localhost:8093"));
                break;
            case "xhy-resource":
                template.target(url.replace(serviceName, "localhost:8095"));
                break;
            default:
                template.target(url.replace(serviceName, "localhost:8090"));
                break;
        }
    }
}
