package com.shy.common.annotation;

import com.shy.common.enums.ResourceEnum;
import com.shy.common.enums.ResourceOperationEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author lxl
 * @date 2022/10/21
 * @desc 标识接口是否有角色权限控制
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface RoleLimit {

    /**
     * @return 资源类型
     */
    ResourceEnum resourceType();
    /**
     * @return 请求操作类型
     */
    ResourceOperationEnum operation();

}
