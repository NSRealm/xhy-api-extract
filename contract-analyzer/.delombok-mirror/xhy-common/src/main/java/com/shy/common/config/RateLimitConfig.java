package com.shy.common.config;

import cn.hutool.core.net.Ipv4Util;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Sets;
import com.shy.common.enums.Constants;
import com.shy.common.util.IpUtil;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.Set;

/**
 * @author lxl
 */
@Configuration
public class RateLimitConfig {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(RateLimitConfig.class);
    public static final String AUTHORIZATION = "Authorization";
    public static final String HTTP = "http";
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ObjectMapper objectMapper;

    @Bean
    public Filter rateLimitFilter() {
        return new RateLimitFilter(redisUtil, objectMapper);
    }


    private static class RateLimitFilter extends OncePerRequestFilter implements Ordered {
        public static final String PC_OFF_KEY = "PC_OFF_KEY";
        private final RedisUtil redisUtil;
        private final Long time;
        private final Long total;
        private final ObjectMapper objectMapper;
        private final Set<String> whiteUri = Sets.newHashSet();
        private final Set<Long> whiteIp = Sets.newHashSet();
        private static final AntPathMatcher ANT_PATH_MATCHER = new AntPathMatcher();

        public RateLimitFilter(RedisUtil redisUtil, ObjectMapper objectMapper) {
            this.redisUtil = redisUtil;
            this.objectMapper = objectMapper;
            this.time = 1L;
            this.total = 20L;
            whiteUri.add("/qr/**");
            whiteUri.add("/resource/**");
            whiteUri.add("/admin/**");
            whiteUri.add("/**/wx/**");
            whiteUri.add("/**/server/**");
            whiteUri.add("/mms/**");
            //官网首页只读内容接口（多栏目可重复请求同一接口，放宽防误伤；栏目内容/子栏目/config 读接口）
            whiteUri.add("/pcWeb/**/article/list");
            whiteUri.add("/pcWeb/**/article/getListByIds");
            whiteUri.add("/pcWeb/**/article/categoryArticle");
            whiteUri.add("/pcWeb/**/setting/childList");
            //内部127.0.0.1
            whiteIp.add(Ipv4Util.ipv4ToLong("127.0.0.1"));
            //阿里云ip-47.98.102.17
            whiteIp.add(Ipv4Util.ipv4ToLong("47.98.102.17"));
            whiteIp.add(Ipv4Util.ipv4ToLong("112.124.32.69"));
            //prod2公网ip-122.51.199.9
            whiteIp.add(Ipv4Util.ipv4ToLong("122.51.199.9"));
            //prod1公网ip-122.51.196.167
            whiteIp.add(Ipv4Util.ipv4ToLong("122.51.196.167"));
            //腾讯云公网ip
            whiteIp.add(Ipv4Util.ipv4ToLong("49.235.29.175"));
            //西部数码 211.149.140.51
            whiteIp.add(Ipv4Util.ipv4ToLong("211.149.140.51"));
            //香港
            whiteIp.add(Ipv4Util.ipv4ToLong("43.135.5.224"));
            //dep 124.221.86.110
            whiteIp.add(Ipv4Util.ipv4ToLong("101.43.68.39"));
        }

        public boolean permitAll(String requestPath) {
            Optional<String> optional = whiteUri.stream().filter(r -> ANT_PATH_MATCHER.match(r, requestPath)).findFirst();
            return optional.isPresent();
        }

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
            String uri = request.getRequestURI();
            String path = uri;
            String queryString = request.getQueryString();
            if (StringUtils.isNotBlank(queryString)) {
                uri += "?" + queryString;
            }
            long ip = IpUtil.getClientIpNum();
            //过滤ip和请求路径白名单（whiteUri 用不含 query 的 path 匹配，否则叶子接口带 query 时匹配不上白名单）
            if (whiteIp.contains(ip) || permitAll(path)) {
                filterChain.doFilter(request, response);
                return;
            }
            //拦截不存在的请求路径
            if (request.getProtocol().startsWith(HTTP) && !CustomerBeanPostProcessor.uriFilter.contains(uri)) {
                sendResponse(response, HttpStatus.NOT_FOUND.value(), "not found!");
                return;
            }
            //关闭官网访问
            if (redisUtil.get(PC_OFF_KEY) != null) {
                sendResponse(response, HttpStatus.BAD_REQUEST.value(), "");
                return;
            }
            String key = Constants.RATE_LIMIT_KEY + ip + ":" + uri.hashCode();
            if (StringUtils.isNotBlank(request.getHeader(AUTHORIZATION))) {
                key = key + ":" + request.getHeader(AUTHORIZATION).hashCode();
            }
            if (redisUtil.hasKey(key)) {
                //key有可能在一瞬间失效，此时自增会将过期时间设置为-1，即永久有效
                Long count = redisUtil.incr(key, 1);
                //删除脏key
                if (redisUtil.getExpire(key) == -1) {
                    redisUtil.del(key);
                }
                if (count > 50) {
                    log.error("=======请求:{},ip:{},1s内请求次数:{}", uri, Ipv4Util.longToIpv4(ip), count);
                }
                if (count > total) {
                    sendResponse(response, HttpStatus.OK.value(), "系统处理中，请稍后再试！");
                    return;
                }
            } else {
                redisUtil.set(key, 1, time);
            }
            filterChain.doFilter(request, response);
        }

        private void sendResponse(HttpServletResponse response, int status, String msg) throws IOException {
            response.setStatus(status);
            // CORS 头已由全局 CorsFilter（SecurityConfig.corsFilterRegistration，最高优先级）统一处理，
            // 此处不再硬编码（旧写法 ACAO:* + ACAC:true 是规范禁止组合，会导致跨域前端报 CORS error）
            response.setContentType(MediaType.APPLICATION_JSON_UTF8_VALUE);
            //设置body
            byte[] dataBytes = {};
            try {
                dataBytes = objectMapper.writeValueAsBytes(ResponseUtil.fail(status, msg));
            } catch (Exception ignored) {
            }
            response.getOutputStream().write(dataBytes);
            response.flushBuffer();
        }

        @Override
        public int getOrder() {
            return -101;
        }
    }
}
