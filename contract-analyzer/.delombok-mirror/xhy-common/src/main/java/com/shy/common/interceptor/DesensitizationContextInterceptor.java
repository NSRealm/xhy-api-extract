package com.shy.common.interceptor;

import com.shy.common.annotation.DesensitizationData;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.common.util.DesensitizationContextHolder;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @author lxl
 * @Description 设置是否需要数据脱敏
 * @createTime 2023年05月26日 14:49:00
 */
public class DesensitizationContextInterceptor implements HandlerInterceptor {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DesensitizationContextInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            //如果接口数据需要脱敏加密，设置脱敏上下文为true
            if (handlerMethod.hasMethodAnnotation(DesensitizationData.class) || handlerMethod.getBeanType().getAnnotation(DesensitizationData.class) != null) {
                DesensitizationContextHolder.set(true);
                DesensitizationData methodAnnotation = handlerMethod.getMethodAnnotation(DesensitizationData.class);
                if (methodAnnotation != null) {
                    for (DesensitizationTypeEnum typeEnum : methodAnnotation.skipDesensitizationType()) {
                        DesensitizationContextHolder.addSkipType(typeEnum);
                    }
                }
            }
        }
        return HandlerInterceptor.super.preHandle(request, response, handler);
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
        //请求处理完毕，数据已渲染，移除加敏上下文变量
        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            if (handlerMethod.hasMethodAnnotation(DesensitizationData.class) || handlerMethod.getBeanType().getAnnotation(DesensitizationData.class) != null) {
                DesensitizationContextHolder.remove();
            }
        }
    }
}
