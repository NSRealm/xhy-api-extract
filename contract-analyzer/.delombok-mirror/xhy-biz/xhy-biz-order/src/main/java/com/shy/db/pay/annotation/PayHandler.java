package com.shy.db.pay.annotation;

import com.shy.db.enums.OrderTypeEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author lxl
 * @date 2022/2/15
 * @desc
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface PayHandler {

    OrderTypeEnum type();

}
