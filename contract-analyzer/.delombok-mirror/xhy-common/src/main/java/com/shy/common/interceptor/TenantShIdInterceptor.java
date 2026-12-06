package com.shy.common.interceptor;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.TokenUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 租户绑定校验：请求参数里的 shId 必须与登录令牌中的租户一致。
 * <p>
 * 用于看板、数据空间这类"按 shId 直接取数"的只读接口：这些接口的 shId 来自请求参数，
 * 只靠"已登录"并不够——登录态属于 A 租户的用户带上自己的 token、把 shId 改成 B，
 * 仍会读出 B 的数据。此处把请求参数与令牌租户对齐，避免跨租户读取。
 * <p>
 * 约定：令牌租户为 0/空表示超管或内部调用（沿用 {@code TokenAuthenticationManager} 的口径），
 * 允许跨租户查看；普通账号只允许本租户。
 */
public class TenantShIdInterceptor implements HandlerInterceptor {

    private final TokenUtils tokenUtils;

    public TenantShIdInterceptor(TokenUtils tokenUtils) {
        this.tokenUtils = tokenUtils;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String shIdParam = request.getParameter("shId");
        // 未传 shId 时交给 Controller 的必填校验处理，不在这里抢答
        if (StringUtils.isBlank(shIdParam)) {
            return true;
        }
        int requestShId;
        try {
            requestShId = Integer.parseInt(shIdParam);
        } catch (NumberFormatException e) {
            // 非法 shId 直接拒绝，避免带病进入查询层
            throw new NoAuthorityException();
        }
        // 令牌缺失/过期由 TokenUtils 抛 401（AuthorityExpiredException），与全站登录态口径一致
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        Integer tokenShId = principal == null ? null : principal.getShId();
        // 超管/内部调用（shId 为 0 或空）不做租户绑定限制
        if (tokenShId == null || tokenShId <= 0) {
            return true;
        }
        if (!tokenShId.equals(requestShId)) {
            throw new NoAuthorityException();
        }
        return true;
    }
}
