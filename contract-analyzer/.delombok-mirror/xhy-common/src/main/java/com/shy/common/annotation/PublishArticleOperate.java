package com.shy.common.annotation;

import com.shy.common.enums.PublishArticleEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 文章发布 修改的增强 用于 设置普通管理员发布的栏目文章是否需要审核
 *
 * @author : ljh
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface PublishArticleOperate {
    PublishArticleEnum value();
}
