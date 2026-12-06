package com.shy.common.annotation;

import com.shy.common.enums.DesensitizationTypeEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.List;

/**
 * @author lxl
 * @Description 标识接口数据需脱敏
 * @createTime 2023年05月26日 14:51:00
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD,ElementType.TYPE})
public @interface DesensitizationData {

    /**
     * 跳过的数据加敏类型
     */
    DesensitizationTypeEnum[] skipDesensitizationType() default {};

}
