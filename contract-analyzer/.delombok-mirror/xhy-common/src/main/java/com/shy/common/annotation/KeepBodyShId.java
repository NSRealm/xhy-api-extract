package com.shy.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 保留请求体中的 shId，不做登录租户覆盖。
 *
 * <p>仅用于跨租户代操作接口：这类接口的 body.shId 是操作目标租户，
 * 不能用当前登录租户覆盖。可标注在方法或控制器上。</p>
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface KeepBodyShId {
}
