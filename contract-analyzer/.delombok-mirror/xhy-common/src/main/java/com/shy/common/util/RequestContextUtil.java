package com.shy.common.util;

import com.google.common.collect.Maps;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.util.ContentCachingRequestWrapper;

import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @author lxl
 * @Description 获取上下文请求
 * @createTime 2024年06月28日 09:33:00
 */
public class RequestContextUtil {

    public static HttpServletRequest getRequest() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (requestAttributes != null) {
            return requestAttributes.getRequest();
        }
        return null;
    }

    public static String getRequestUri() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (requestAttributes != null) {
            HttpServletRequest request = requestAttributes.getRequest();
            return request.getRequestURI();
        }
        return null;
    }

    public static HashMap<String, String> getRequestParams() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (requestAttributes != null) {
            HttpServletRequest request = requestAttributes.getRequest();
            return getRequestParams(request);
        }
        return null;
    }

    public static HashMap<String, String> getRequestParams(HttpServletRequest request) {
        Map<String, String[]> parameterMap = request.getParameterMap();
        HashMap<String, String> params = Maps.newHashMap();
        if (parameterMap != null) {
            for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
                params.put(entry.getKey(), Arrays.toString(entry.getValue()));
            }
        }
        return params;
    }


    /**
     * 安全获取请求体内容
     * 优先从ContentCachingRequestWrapper获取，如果失败则尝试直接读取
     * @param request HttpServletRequest
     * @return 请求体内容或null
     */
    public static String getRequestBodySafely(HttpServletRequest request) {
        try {
            // 只对POST、PUT、PATCH请求尝试获取请求体
            String method = request.getMethod();
            if (!"POST".equals(method) && !"PUT".equals(method) && !"PATCH".equals(method)) {
                return null;
            }
            // 从ContentCachingRequestWrapper获取
            if (request instanceof ContentCachingRequestWrapper) {
                ContentCachingRequestWrapper wrapper = (ContentCachingRequestWrapper) request;
                byte[] content = wrapper.getContentAsByteArray();
                if (content.length > 0) {
                    return new String(content, StandardCharsets.UTF_8);
                }
            }
            return null;
        } catch (Exception e) {
            // 如果获取失败，返回null，不影响异常处理
            return null;
        }
    }

}
