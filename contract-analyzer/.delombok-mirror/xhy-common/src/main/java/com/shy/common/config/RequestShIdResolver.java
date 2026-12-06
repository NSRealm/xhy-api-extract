package com.shy.common.config;

import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.AuthContext;
import org.springframework.core.MethodParameter;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.annotation.RequestParamMethodArgumentResolver;

/**
 * 解析 {@link RequestShId} 标注的租户 id 参数。
 *
 * <p>取值统一走 {@link AuthContext}：已认证请求直接复用安全链写入的主体，白名单路径回退 Redis 会话，
 * 同一请求内只解析一次。默认 required=true，取不到租户即抛 426，避免接口静默退化成无租户查询。
 *
 * <p>只接「注解 + Integer」，不按参数名/类型自动识别，避免误伤 B 类接口的普通 {@code shId} 参数。
 */
public class RequestShIdResolver extends RequestParamMethodArgumentResolver {

    public RequestShIdResolver() {
        // false：不使用默认解析，只处理显式标注 @RequestShId 的参数
        super(false);
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(RequestShId.class)
                && Integer.class.equals(parameter.getParameterType());
    }

    @Override
    protected Object resolveName(String name, MethodParameter parameter, NativeWebRequest webRequest) {
        RequestShId annotation = parameter.getParameterAnnotation(RequestShId.class);
        // 默认严格：写接口必须有租户；required=false 只用于确实允许平台上下文的读接口
        if (annotation == null || annotation.required()) {
            return AuthContext.current().requireShId();
        }
        return AuthContext.current().getShId();
    }
}
