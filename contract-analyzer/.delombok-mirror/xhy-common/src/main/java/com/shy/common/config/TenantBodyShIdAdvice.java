package com.shy.common.config;

import com.shy.common.annotation.KeepBodyShId;
import com.shy.common.auth.AuthContext;
import com.shy.common.dto.TenantShIdBody;
import org.springframework.core.MethodParameter;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdvice;

import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;

/**
 * 请求体租户字段统一覆盖。
 *
 * <p>只处理实现了 {@link TenantShIdBody} 的请求体，在 Jackson 反序列化之后、
 * Spring 参数校验之前执行，因此 body 上的 shId 即使不传也不会触发校验失败。
 * 跨租户代操作接口通过 {@link KeepBodyShId} 跳过。</p>
 */
@RestControllerAdvice(basePackages = {
        "com.shy.admin.controller",
        "com.shy.minaAdmin.controller"
})
public class TenantBodyShIdAdvice implements RequestBodyAdvice {

    /**
     * 只接管管理端的登录态接口，避免误伤 wx/mms/pcWeb/superAdmin 的同类 DTO。
     * RequestBodyAdvice 是全局生效的，@RestControllerAdvice 的 basePackages 不参与筛选，
     * 因此这里必须显式按控制器包名判断。
     */
    private static final List<String> SUPPORTED_PACKAGES = Arrays.asList(
            "com.shy.admin.controller",
            "com.shy.minaAdmin.controller"
    );

    @Override
    public boolean supports(MethodParameter methodParameter, Type targetType,
                            Class<? extends HttpMessageConverter<?>> converterType) {
        if (!TenantShIdBody.class.isAssignableFrom(methodParameter.getParameterType())) {
            return false;
        }
        Class<?> containingClass = methodParameter.getContainingClass();
        String packageName = containingClass.getPackage().getName();
        // 用“包名相等或带 . 子包”匹配，避免 controllerX 这类前缀误命中
        return SUPPORTED_PACKAGES.stream()
                .anyMatch(p -> packageName.equals(p) || packageName.startsWith(p + "."));
    }

    @Override
    public HttpInputMessage beforeBodyRead(HttpInputMessage inputMessage, MethodParameter parameter,
                                           Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {
        return inputMessage;
    }

    @Override
    public Object afterBodyRead(Object body, HttpInputMessage inputMessage, MethodParameter parameter,
                                Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {
        if (!(body instanceof TenantShIdBody)) {
            return body;
        }
        if (keepBodyShId(parameter)) {
            return body;
        }
        // 标记接口代表租户内接口；没有登录上下文时直接失败，不能退回信任 body 里的 shId
        ((TenantShIdBody) body).setShId(AuthContext.current().requireShId());
        return body;
    }

    @Override
    public Object handleEmptyBody(Object body, HttpInputMessage inputMessage, MethodParameter parameter,
                                  Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {
        return body;
    }

    private boolean keepBodyShId(MethodParameter parameter) {
        boolean methodKeep = parameter.getMethod() != null
                && AnnotatedElementUtils.hasAnnotation(parameter.getMethod(), KeepBodyShId.class);
        parameter.getContainingClass();
        boolean classKeep = AnnotatedElementUtils.hasAnnotation(parameter.getContainingClass(), KeepBodyShId.class);
        return methodKeep || classKeep;
    }
}
