package com.shy.common.mybatis.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.*;

/**
 * @author lxl
 * @Description 用于标注弃用的api接口
 * @createTime 2023年02月23日 19:16:00
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(value = {METHOD, TYPE, FIELD})
public @interface ApiDeprecated {

    /**
     * @return 弃用接口的小程序版本号
     */
    String version();
}
