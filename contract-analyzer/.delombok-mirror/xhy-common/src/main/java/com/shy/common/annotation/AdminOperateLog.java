package com.shy.common.annotation;

import com.shy.common.enums.AdminOperateEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 管理员操作记录，作用于需记录的接口
 *
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/1/9
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface AdminOperateLog {
    AdminOperateEnum value();
}
