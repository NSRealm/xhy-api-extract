package com.shy.common.config;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.AuthContext;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.exception.BizException;
import com.shy.common.exception.NoAuthorityException;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.annotation.RequestParamMethodArgumentResolver;
import javax.servlet.http.HttpServletRequest;

/**
 * 解析 {@link LoginInfo} 标注的登录主体参数。
 *
 * <p>身份统一从 {@link AuthContext} 取：安全链已解析过时直接复用（零 IO），
 * 白名单路径（如 /pcWeb/**）不经过安全链时回退到 Redis 会话。
 * 未登录或会话失效仍抛 401，与改造前 {@code tokenUtils.getPrincipal(request)} 的口径一致。
 *
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2023/06/05
 */
@Component
public class LoginInfoResolver extends RequestParamMethodArgumentResolver {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(LoginInfoResolver.class);

    public LoginInfoResolver() {
        super(false);
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        //存在LoginInfo注解
        return parameter.hasParameterAnnotation(LoginInfo.class) && parameter.getParameterType().equals(XhyPrincipal.class);
    }

    @Override
    protected Object resolveName(String name, MethodParameter parameter, NativeWebRequest webRequest) {
        HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
        if (request == null) {
            throw new NoAuthorityException();
        }
        LoginInfo anno = parameter.getParameterAnnotation(LoginInfo.class);
        if (anno == null) {
            throw new BizException("系统错误");
        }
        return AuthContext.current().requirePrincipal();
    }
}
