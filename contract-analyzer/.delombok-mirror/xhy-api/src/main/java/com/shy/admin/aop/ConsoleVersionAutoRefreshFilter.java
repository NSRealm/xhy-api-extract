package com.shy.admin.aop;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author lxl
 * @Description console升级后判断版本号触发自动刷新页面
 * @createTime 2023年03月02日 11:26:00
 */
@Component
public class ConsoleVersionAutoRefreshFilter extends OncePerRequestFilter implements Ordered {

    public static final String ADMIN = "/admin";
    @Value("${console.version}")
    private String consoleVersion;
    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public int getOrder() {
        return -102;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String uri = request.getRequestURI();
        //拦截脚本请求
        if (uri.contains("com.opensymphony.webwork.ServletActionContext") && uri.contains("javax.script.ScriptEngineManager")) {
            return;
        }
        if (uri.startsWith(ADMIN)) {
            String header = request.getHeader("X-CONSOLE-VERSION");
            if (StringUtils.isNotBlank(header)) {
                int val = StrUtil.compareVersion(header, consoleVersion);
                if (val < 0) {
                    response.setStatus(200);
                    // CORS 头已由全局 CorsFilter（SecurityConfig.corsFilterRegistration，最高优先级）统一处理，
                    // 此处不再硬编码（旧写法 ACAO:* + ACAC:true 是规范禁止组合，会导致跨域前端报 CORS error）
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);

                    Map<String, Object> message = new HashMap<>(2);
                    message.put("errno", 496);
                    byte[] dataBytes = {};
                    try {
                        dataBytes = objectMapper.writeValueAsBytes(message);
                    } catch (Exception ignored) {
                    }
                    response.getOutputStream().write(dataBytes);
                    response.flushBuffer();
                    return;
                }
            }
        }
        filterChain.doFilter(request, response);
    }
}
