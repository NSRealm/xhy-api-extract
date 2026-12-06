package com.shy.common.annotation;

import com.shy.common.enums.AuditSubjectOperateEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记审核操作
 *
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/1/9
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface AuditOperate {
    AuditSubjectOperateEnum value();
}
