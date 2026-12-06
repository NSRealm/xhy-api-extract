package com.shy.common.config;

import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.AuthContext;
import com.shy.common.exception.NeedLoginException;
import com.shy.common.exception.NoAuthorityException;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.annotation.RequestParamMethodArgumentResolver;
import javax.servlet.http.HttpServletRequest;

/**
 * 解析 {@link RequestUser} 标注的用户 id 参数。
 *
 * <p>身份统一从 {@link AuthContext} 取，三档语义保持不变：
 * <ul>
 *   <li>{@code value=true}：必须登录，未登录/会话失效抛 401；已登录但没有绑定用户抛 449；</li>
 *   <li>{@code value=false}：游客放行，未登录返回 0。</li>
 * </ul>
 *
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2023/06/05
 */
@Component
public class RequestUserResolver extends RequestParamMethodArgumentResolver {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(RequestUserResolver.class);

    public RequestUserResolver() {
        super(false);
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        //存在RequestUser注解
        return parameter.hasParameterAnnotation(RequestUser.class) && parameter.getParameterType().equals(Long.class);
    }

    @Override
    protected Object resolveName(String name, MethodParameter parameter, NativeWebRequest webRequest) {
        HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
        if (request == null) {
            throw new NoAuthorityException();
        }
        RequestUser anno = parameter.getParameterAnnotation(RequestUser.class);
        if (anno == null) {
            log.error("参数注解为空！");
            return 0L;
        }
        AuthContext context = AuthContext.current();
        if (anno.value()) {
            // 必须登录的接口严格校验 Redis 会话，避免会话丢失被误判为游客；
            // 未登录与令牌失效统一抛 401（errno 401，客户端静默重登 + 重放）
            context.requirePrincipal();
            // 已登录但没绑定用户（如小程序未授权手机号）抛 449，客户端据此引导授权登录
            if (context.getUserId() == 0L) {
                throw new NeedLoginException();
            }
        }
        //默认返回userId
        return context.getUserId();
    }
}
