package com.shy.common.annotation;

import com.shy.common.enums.WxMpTemplateMsgEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/12/21
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface WxMpMsg {

    WxMpTemplateMsgEnum value();
}
