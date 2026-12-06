package com.shy.common.config;

import cn.hutool.bloomfilter.BitMapBloomFilter;
import cn.hutool.bloomfilter.BloomFilter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.MethodParameter;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.method.annotation.RequestParamMethodArgumentResolver;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartRequest;
import org.springframework.web.multipart.support.MultipartResolutionDelegate;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/6/19
 */
@Component
public class CustomerBeanPostProcessor implements BeanPostProcessor {

    public static BloomFilter uriFilter = new BitMapBloomFilter(5);


    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof RequestMappingHandlerAdapter) {
            //替换掉spring内置的@RequestParam解析器
            RequestMappingHandlerAdapter adapter = (RequestMappingHandlerAdapter) bean;
            List<HandlerMethodArgumentResolver> argumentResolvers = adapter.getArgumentResolvers();
            List<HandlerMethodArgumentResolver> customer = new ArrayList<>();
            customer.add(new CustomerRequestParamMethodArgumentResolver(false));
            if (argumentResolvers != null) {
                customer.addAll(argumentResolvers);
            }
            adapter.setArgumentResolvers(customer);
        }

        if (bean instanceof RequestMappingHandlerMapping) {
            RequestMappingHandlerMapping mapping = (RequestMappingHandlerMapping) bean;
            for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : mapping.getHandlerMethods().entrySet()) {
                for (String directPath : entry.getKey().getDirectPaths()) {
                    uriFilter.add(directPath);
                }
            }
        }

        return bean;
    }

    /**
     * 自定义解析器
     * 解决 @RequestParam 注解中，非string类型参数为null的问题
     */
    static class CustomerRequestParamMethodArgumentResolver extends RequestParamMethodArgumentResolver {

        public CustomerRequestParamMethodArgumentResolver(boolean useDefaultResolution) {
            super(useDefaultResolution);
        }

        @Override
        @Nullable
        protected Object resolveName(String name, MethodParameter parameter, NativeWebRequest request) throws Exception {
            HttpServletRequest servletRequest = request.getNativeRequest(HttpServletRequest.class);

            if (servletRequest != null) {
                Object mpArg = MultipartResolutionDelegate.resolveMultipartArgument(name, parameter, servletRequest);
                if (mpArg != MultipartResolutionDelegate.UNRESOLVABLE) {
                    return mpArg;
                }
            }

            Object arg = null;
            MultipartRequest multipartRequest = request.getNativeRequest(MultipartRequest.class);
            if (multipartRequest != null) {
                List<MultipartFile> files = multipartRequest.getFiles(name);
                if (!files.isEmpty()) {
                    arg = (files.size() == 1 ? files.get(0) : files);
                }
            }
            if (arg == null) {
                String[] paramValues = request.getParameterValues(name);
                if (paramValues != null) {
                    arg = (paramValues.length == 1 ? paramValues[0] : paramValues);
                }
            }
            if (arg == null) {
                return null;
            }
            if (!parameter.getParameterType().equals(String.class) && StringUtils.isBlank(arg.toString())) {
                return null;
            }
            return arg;
        }
    }

}
