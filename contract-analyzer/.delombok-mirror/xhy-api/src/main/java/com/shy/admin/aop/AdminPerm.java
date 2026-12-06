package com.shy.admin.aop;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 管理端添加、编辑表单的权限校验，按钮码见 PermissionEnum（如 memberList.edit），页面授权可声明既有路由。
 * 同一接口被多个页面共用时可声明多个码，满足任一即放行。
 * 只用于 Admin 控制器；共用的 Service 不能挂，MMS、小程序自助编辑走自己的认证边界。
 * 校验同时把请求中的 shId 与登录主体所属协会绑定，见 {@link AdminPermAspect}。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AdminPerm {
    String[] value() default {};

    /** 没有独立按钮码的页面操作按既有菜单路由授权；留空保持原按钮权限校验。 */
    String route() default "";
}
