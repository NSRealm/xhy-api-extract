package com.shy.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote : 获取调用api的userId
 * @since : 2023/06/05
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface RequestUser {

    /**
     * @return 是否必须是登录态
     */
    boolean value() default true;

}
