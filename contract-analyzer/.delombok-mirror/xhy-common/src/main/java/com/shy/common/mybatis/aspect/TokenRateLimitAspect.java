package com.shy.common.mybatis.aspect;

import com.shy.common.annotation.TokenRateLimit;
import com.shy.common.exception.BizException;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.RequestContextUtil;
import com.shy.common.util.TokenUtils;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 按 token 限速切面：Redis 计数（incr + 首次 expire），超限抛 456「操作过于频繁」。
 * 限速维度为请求 Authorization 头的 token——真实会话标识，攻击者换 IP 无效。
 * 使用约定：<b>打了该注解的接口都必须携带 token</b>（登录类接口也在静默登录之后调用），
 * 无 token 视为调用方流程异常直接拒绝，否则匿名请求会绕过整个限速维度。
 */
@Component
@Aspect
public class TokenRateLimitAspect {

    /**
     * 限速计数 Redis key 前缀：token_rate:{业务}:{token}
     */
    private static final String TOKEN_RATE_PREFIX = "token_rate:";

    @Autowired
    private RedisUtil redisUtil;

    @Pointcut("@annotation(com.shy.common.annotation.TokenRateLimit)")
    public void tokenRateLimit() {
    }

    @Around("tokenRateLimit()")
    public Object around(ProceedingJoinPoint jp) throws Throwable {
        MethodSignature signature = (MethodSignature) jp.getSignature();
        TokenRateLimit annotation = signature.getMethod().getAnnotation(TokenRateLimit.class);

        // 统一从请求头解析 Bearer token（TokenUtils.resolveBearerToken）
        String token = TokenUtils.resolveBearerToken(RequestContextUtil.getRequest());
        // 无 token：打了该注解的接口都要求携带 token，缺失说明调用方流程异常，直接拒绝
        if (StringUtils.isBlank(token)) {
            throw new NoAuthorityException();
        }

        String biz = StringUtils.isNotBlank(annotation.key()) ? annotation.key() : signature.getMethod().getName();
        String rateKey = TOKEN_RATE_PREFIX + biz + ":" + token;
        Long count = redisUtil.incr(rateKey, 1);
        // 首次计数时设置窗口过期时间
        if (count != null && count == 1) {
            redisUtil.expire(rateKey, annotation.window());
        }
        if (count != null && count > annotation.limit()) {
            throw new BizException("操作过于频繁，请稍后再试！");
        }
        return jp.proceed();
    }
}
