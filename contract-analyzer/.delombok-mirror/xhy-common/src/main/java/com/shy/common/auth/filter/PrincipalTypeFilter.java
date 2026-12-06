package com.shy.common.auth.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.AdminTypeEnum;
import com.shy.common.util.ResponseUtil;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 管理端接口的主体类型校验：/admin/**、/minaAdmin/**、/superAdmin/** 只允许管理员身份。
 * <p>
 * 小程序管理员令牌的主体类型是 LOGIN，不能只按 principalType 判断；登录时已把 xhy_admin.is_admin
 * 写入 XhyPrincipal.isAdmin，所以这里同时兼容管理员令牌和登录令牌里的管理员身份。
 * <p>
 * 放在公共安全链里（{@code SecurityConfig}），所有服务自动生效，避免各服务分别注册拦截器。
 * 解决"认证通过 ≠ 有后台权限"：SecurityConfig 只做 {@code authenticated()}，
 * 会员/单位令牌（USER/COMPANY）同样能通过，进而直接调后台接口。
 * <p>
 * 未登录/匿名不在这里处理，继续交给 AuthorizationFilter 返回 401，
 * 避免把"没登录"误报成"无权限"。
 * 公开路径在 SecurityConfig.ignorePath() 内、不进安全链，本过滤器不会执行。
 */
public class PrincipalTypeFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper;

    public PrincipalTypeFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String requestUri = request.getRequestURI();
        boolean adminApi = isAdminApi(requestUri);
        boolean superAdminApi = isSuperAdminApi(requestUri);
        if (!adminApi && !superAdminApi) {
            filterChain.doFilter(request, response);
            return;
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // 匿名/未认证：放行到 AuthorizationFilter 统一返回 401
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            filterChain.doFilter(request, response);
            return;
        }
        Object principalObj = authentication.getPrincipal();
        // 非 Xhy 认证主体没有管理员语义，直接拒绝，避免强转 500
        if (!(principalObj instanceof XhyPrincipal)) {
            writeNoResource(response);
            return;
        }
        XhyPrincipal principal = (XhyPrincipal) principalObj;
        // 超管区域：销售(2)、超级管理员(3)、技术支持(4) 都可用；普通管理员(1) 不可进入
        if (superAdminApi && principal.getIsAdmin() >= AdminTypeEnum.SENIOR_ADMIN.getKey()) {
            filterChain.doFilter(request, response);
            return;
        }
        // 后台接口：管理员令牌（console）或登录令牌里的管理员身份（小程序管理员）都放行
        if (adminApi && (principal.getPrincipalType() == PrincipalType.ADMIN.getType()
                || principal.getIsAdmin() >= AdminTypeEnum.NORMAL_ADMIN.getKey())) {
            filterChain.doFilter(request, response);
            return;
        }
        writeNoResource(response);
    }

    private void writeNoResource(HttpServletResponse response) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(ResponseUtil.noResource()));
    }

    private boolean isAdminApi(String uri) {
        return uri.startsWith("/admin/") || "/admin".equals(uri)
                || uri.startsWith("/minaAdmin/") || "/minaAdmin".equals(uri);
    }

    private boolean isSuperAdminApi(String uri) {
        return uri.startsWith("/superAdmin/") || "/superAdmin".equals(uri);
    }
}
