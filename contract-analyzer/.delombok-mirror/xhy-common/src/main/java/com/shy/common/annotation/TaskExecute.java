package com.shy.common.annotation;

import com.shy.common.enums.SystemMessageTypeEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author lxl
 * @Description 标识会员任务执行
 * @createTime 2025年01月08日 11:02:00
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
public @interface TaskExecute {

    SystemMessageTypeEnum taskType();

}
