package com.shy.common.interceptor;

import com.shy.common.util.TokenUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/7/20
 */
@Aspect
@Component
public class ApiTimingInterceptor {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final static Map<Integer, Long> LAST_LOG_TIMES = new ConcurrentHashMap<>(128);

    private final static long ONE_MINUTE = 60_000L;

    private final static String PATH_ERROR = "/error";

    private final static String METHOD_GET = "GET";

    @Autowired
    private TokenUtils tokenUtils;

    @Pointcut("bean(*Controller)")
    public void pointcut() {
    }

    @Around("pointcut()")
    public Object recordingTiming(ProceedingJoinPoint jp) throws Throwable {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (requestAttributes != null) {
            HttpServletRequest request = requestAttributes.getRequest();
            String uri = request.getRequestURI();
            String requestMethod = requestAttributes.getRequest().getMethod();
            if (PATH_ERROR.equals(uri)) {
                return jp.proceed();
            }
            tokenUtils.freshTokenExpireTime(requestAttributes.getRequest());

            long startTime = System.currentTimeMillis();
            Object o = jp.proceed();
            long endTime = System.currentTimeMillis();
            boolean logFlg = false;
            Integer uriKey = uri.hashCode();
            //不包含则会短路
            //同一接口一分钟仅打印一次日志,防止打印日志太频繁
            if (!LAST_LOG_TIMES.containsKey(uriKey) || System.currentTimeMillis() - LAST_LOG_TIMES.get(uriKey) >= ONE_MINUTE) {
                LAST_LOG_TIMES.put(uriKey, System.currentTimeMillis());
                logFlg = true;
            }
            if (logFlg) {
                logger.info("===============请求：{},接口执行耗时：{}ms,logTimesSize：{}", uri, endTime - startTime, LAST_LOG_TIMES.size());
                if (METHOD_GET.equals(requestMethod)) {
                    logger.info("========GET请求参数:{}", requestAttributes.getRequest().getQueryString());
                }
            }
            return o;
        }
        return jp.proceed();
    }

}
