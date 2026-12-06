package com.shy.common.auth.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shy.common.util.ResponseUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author lxl
 * @date 2022/4/22
 * @desc
 */
public class BearAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private final ObjectMapper objectMapper;

    public BearAuthenticationFailureHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException {
        // CORS 头已由全局 CorsFilter（SecurityConfig.corsFilterRegistration，最高优先级）统一处理：
        // 预检在认证前短路、实际请求的响应头由 CorsFilter 写合法值，此处不再硬编码
        //（旧写法 ACAO:* + ACAC:true 是规范禁止组合，会导致跨域前端报 CORS error）
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        //设置body
        byte[] dataBytes = {};
        try {
            dataBytes = objectMapper.writeValueAsBytes(ResponseUtil.unauthorized(exception.getMessage()));
        } catch (Exception ignored) {
        }
        response.getOutputStream().write(dataBytes);
        response.flushBuffer();
    }
}
