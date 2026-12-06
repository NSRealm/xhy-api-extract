package com.shy.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 按 token 限速：免登录/敏感接口的防批量滥用（签名门之后的第二道防线）。
 * 以请求 Authorization 头的 token 为限速维度（真实会话标识，比 IP 更难绕过），
 * Redis 计数超限抛「操作过于频繁」。
 * 无 token 的请求放行（高版本租户由签名门拦截匿名，低版本租户保持旧行为兼容）
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface TokenRateLimit {

    /**
     * 窗口内最大调用次数
     */
    int limit() default 5;

    /**
     * 限速窗口（秒）
     */
    int window() default 60;

    /**
     * 业务标识（默认取方法名，用于区分不同业务的计数 key）
     */
    String key() default "";
}
