package com.shy.common.auth.filter;

import com.shy.common.auth.entity.PrincipalAuthenticationToken;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.AdminTypeEnum;
import com.shy.common.enums.Constants;
import com.shy.common.util.IpUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 内部调用方认证过滤器。
 *
 * <p>只处理本地开发场景：dev 环境内网直连、且未携带 Authorization 时，按请求参数 shId 写入内部身份，
 * 方便调试时切换租户。证书截图链路已迁到 {@code /server/**}，不再经过本过滤器。</p>
 *
 * <p>该分支不经过用户登录，租户只能取请求参数 {@code shId}；缺失时退回“未认证”而不是平台身份。</p>
 */
public class InnerAccessAuthFilter extends OncePerRequestFilter {

    /** 内部调用方以请求参数声明目标租户 */
    private static final String SH_ID_PARAM = "shId";

    private static final String INNER_TOKEN_VALUE = "xhy_inner";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // 本地开发：dev 环境内网直连且没有用户令牌时放行，租户取请求参数，方便调试时切换数据
        if (isDevInnerRequest(request)) {
            setInnerAuth(request);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 本地开发免登录：只认 dev profile + 内网 IP + 没有 Authorization，生产环境不会进入该分支。
     */
    private boolean isDevInnerRequest(HttpServletRequest request) {
        if (!Constants.isDev()) {
            return false;
        }
        if (StringUtils.isNotBlank(request.getHeader(HttpHeaders.AUTHORIZATION))) {
            return false;
        }
        String clientIp = IpUtil.getClientIp();
        return IpUtil.isInnerIp(clientIp);
    }

    /**
     * 以内部调用方身份写入当前请求的认证信息。
     */
    private void setInnerAuth(HttpServletRequest request) {
        int shId = parseShId(request.getParameter(SH_ID_PARAM));
        if (shId <= 0) {
            // 内部调用没有用户令牌可兜底，拿不到租户就不能猜；放行会变成跨租户的平台身份
            return;
        }
        XhyPrincipal principal = new XhyPrincipal();
        principal.setShId(shId);
        principal.setUsername("admin");
        // 内部调用方不是具体用户，按管理员主体处理，否则会被管理端主体校验拦截
        principal.setPrincipalType(PrincipalType.ADMIN.getType());
        // 主体校验按 isAdmin 判断超管接口，内部令牌补齐为超管级别
        principal.setIsAdmin(AdminTypeEnum.SUPER_ADMIN.getKey());
        PrincipalAuthenticationToken authentication = new PrincipalAuthenticationToken();
        authentication.setTokenValue(INNER_TOKEN_VALUE);
        authentication.setAuthenticated(true);
        authentication.setPrincipal(principal);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    /**
     * 解析请求参数中的租户 ID，非法值统一返回 0（平台身份），由调用方决定是否放行。
     */
    private int parseShId(String value) {
        if (StringUtils.isBlank(value)) {
            return 0;
        }
        try {
            int shId = Integer.parseInt(value.trim());
            return Math.max(shId, 0);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

}
