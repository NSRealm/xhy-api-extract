package com.shy.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author lxl
 * @Description
 * @createTime 2025年09月29日 15:23:00
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.PARAMETER, ElementType.FIELD})
public @interface SecCheck {

    ContentType value() default ContentType.TEXT;

    enum ContentType{
        TEXT,IMG;
    }
}
