package com.shy.common.config;

import com.shy.common.util.CachedJsonRequestWrapper;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 将request请求中的body内容缓存下来，避免在拦截器中使用后controller中丢失参数
 */
@Component
public class RequestBodyFilter extends OncePerRequestFilter {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(RequestBodyFilter.class);
    // 需要缓存的Content-Type
    private static final String[] CACHEABLE_CONTENT_TYPES = {"application/json", "application/x-www-form-urlencoded"};
    // 缓存请求体最大大小 1MB
    private static final int MAX_CONTENT_LENGTH = 1024 * 1024;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // 只对POST、PUT、PATCH请求进行请求体缓存
        String method = request.getMethod();
        if ("POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method)) {
            // 检查请求体大小
            int contentLength = request.getContentLength();
            if (contentLength > MAX_CONTENT_LENGTH) {
                filterChain.doFilter(request, response);
                return;
            }
            // 检查Content-Type是否适合缓存
            String contentType = request.getContentType();
            if (contentType != null && !isCacheableContentType(contentType)) {
                filterChain.doFilter(request, response);
                return;
            }
            try {
                // 使用ContentCachingRequestWrapper包装请求
                ContentCachingRequestWrapper wrappedRequest = new CachedJsonRequestWrapper(request);
                filterChain.doFilter(wrappedRequest, response);
            } catch (Exception e) {
                log.error("请求体缓存处理异常，URI: {}", request.getRequestURI(), e);
                // 发生异常时回退到原始请求
                filterChain.doFilter(request, response);
            }
        } else {
            filterChain.doFilter(request, response);
        }
    }

    /**
     * 检查Content-Type是否适合缓存
     * @param contentType 请求的Content-Type
     * @return 是否适合缓存
     */
    private boolean isCacheableContentType(String contentType) {
        for (String cacheableType : CACHEABLE_CONTENT_TYPES) {
            if (contentType.toLowerCase().contains(cacheableType)) {
                return true;
            }
        }
        return false;
    }
}
