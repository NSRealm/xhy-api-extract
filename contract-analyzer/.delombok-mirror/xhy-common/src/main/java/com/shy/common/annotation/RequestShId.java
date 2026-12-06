package com.shy.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记 Controller 的租户 id 参数，由 {@link com.shy.common.config.RequestShIdResolver} 从登录令牌解析。
 *
 * <p>管理端接口的租户必须来自服务端身份，不能信任前端传入的 shId；标注该注解后，
 * 请求参数里的 shId 不再参与绑定，旧客户端继续传也不会生效。
 *
 * <p>只用于登录后的租户内接口。免鉴权/登录前接口（登录、回调、公开查询）与跨租户代操作接口
 * 不要使用：前者没有 principal，后者需要显式接收目标租户并做权限校验。
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequestShId {

    /**
     * 是否强制要求租户上下文。
     *
     * <p>true（默认）：没有租户归属（未登录、平台身份 shId 为空/0）时抛 NoAuthorityException，
     * 由全局异常处理转 426；false：允许为空，返回 AuthContext.getShId()。
     */
    boolean required() default true;
}
