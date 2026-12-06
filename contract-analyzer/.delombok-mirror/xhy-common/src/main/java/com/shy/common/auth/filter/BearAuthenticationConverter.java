package com.shy.common.auth.filter;

import cn.hutool.core.util.StrUtil;
import com.shy.common.util.MinaReleaseVersionUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationConverter;

import javax.servlet.http.HttpServletRequest;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author lxl
 * @date 2022/4/22
 * @Description 从 Authorization: Bearer 头构造认证对象。
 * <p>租户不在这里解析：历史上用 Z-TOKEN 头比对租户的写法已移除，租户只认 Redis 会话里的 shId。
 */
public class BearAuthenticationConverter implements AuthenticationConverter {

    private static final Pattern AUTHORIZATION_PATTERN = Pattern.compile("^Bearer (?<token>[a-zA-Z0-9-._~+/]+)=*$");
    public static final String BEARER = "Bearer";

    /**
     * 匿名兼容阈值：租户线上发布版本低于该值时小程序请求按匿名处理（历史兼容逻辑）
     */
    private static final String ANONYMOUS_COMPAT_MIN_VERSION = "5.4";

    private final MinaReleaseVersionUtil minaReleaseVersionUtil;

    public BearAuthenticationConverter(MinaReleaseVersionUtil minaReleaseVersionUtil) {
        this.minaReleaseVersionUtil = minaReleaseVersionUtil;
    }

    @Override
    public Authentication convert(HttpServletRequest request) {
        String authorizationHeaderToken = resolveFromAuthorizationHeader(request);
        // 无 Bearer 时不构造 BearAuthentication，AuthenticationFilter 跳过交由后续匿名链路（如小程序首屏未拿到 token 的场景）
        if (authorizationHeaderToken == null) {
            return null;
        }
        String requestURI = request.getRequestURI();
        //小程序发布版本低于阈值的租户以匿名访问，兼容处理，避免静默登录超出10次弹窗。
        // 版本依据为后端线上发布版本（Redis 快照，与签名/loginInfo/COS 同口径），不信任前端自报 minaVersion；
        // 快照缺失（未发布过/键丢失）视为新版本，正常解析 token
        if (requestURI.contains("/wx/")) {
            if (isLegacyMinaVersion(request)) {
                return null;
            }
        }

        // Z-TOKEN 头不再参与认证：租户以 Redis 会话中的 shId 为准，客户端传入的租户标识不可信
        return new BearAuthentication(authorizationHeaderToken);
    }

    /**
     * 判断租户线上发布版本是否低于匿名兼容阈值（读 Redis 发布版本快照）。
     * 快照缺失（未发布过/键丢失）或租户参数缺失视为新版本，不降级为匿名。
     */
    private boolean isLegacyMinaVersion(HttpServletRequest request) {
        String releaseVersion = minaReleaseVersionUtil.getReleaseVersion(request);
        return releaseVersion != null
                && StrUtil.compareVersion(releaseVersion, ANONYMOUS_COMPAT_MIN_VERSION) < 0;
    }

    private String resolveFromAuthorizationHeader(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.isNotBlank(authorization) && authorization.startsWith(BEARER)) {
            Matcher matcher = AUTHORIZATION_PATTERN.matcher(authorization);

            if (!matcher.matches()) {
                throw new BadCredentialsException("Bearer token is malformed");
            }

            return matcher.group("token");
        }
        return null;
    }

}
