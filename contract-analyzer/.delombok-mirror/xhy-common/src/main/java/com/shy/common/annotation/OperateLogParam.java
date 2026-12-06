package com.shy.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记参与操作日志内容提取的方法参数
 * <p>
 * 每个方法仅支持一个 @OperateLogParam，提取器通过 params.getValue() 获取参数值。
 * </p>
 *
 * @author : lxl
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface OperateLogParam {
}
