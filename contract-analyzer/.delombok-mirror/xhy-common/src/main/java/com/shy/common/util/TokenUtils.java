package com.shy.common.util;

import com.shy.common.auth.entity.AccessToken;
import com.shy.common.auth.entity.RedisTokenStore;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.exception.AuthorityExpiredException;
import com.shy.common.exception.BizException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import javax.servlet.http.HttpServletRequest;

/**
 * @author lxl
 * @Description
 * @createTime 2024年03月06日 15:12:00
 */
@Component
public class TokenUtils {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(TokenUtils.class);
    public static final String ADMIN = "/admin";
    @Autowired
    private RedisTokenStore redisTokenStore;
    @Value("${shy.token.expireTime}")
    private Long tokenExpireTime;
    @Value("${shy.token.renewTime}")
    private Long tokenRenewTime;

    public XhyPrincipal getPrincipal() {
        HttpServletRequest request = RequestContextUtil.getRequest();
        if (request == null) {
            throw new BizException("系统异常，未获取到请求");
        }
        String tokenKey = getTokenKey(request, true);
        //redis获取认证信息
        Authentication authentication = redisTokenStore.readAuthentication(tokenKey);
        if (authentication == null) {
            throw new AuthorityExpiredException();
        }
        return ((XhyPrincipal) authentication.getPrincipal());
    }

    public String getMinaTokenValue(Long userId) {
        return redisTokenStore.getTokenValue(userId);
    }

    public XhyPrincipal getPrincipal(HttpServletRequest request) {
        String tokenKey = getTokenKey(request, true);
        //redis获取认证信息
        Authentication authentication = redisTokenStore.readAuthentication(tokenKey);
        if (authentication == null) {
            throw new AuthorityExpiredException();
        }
        return ((XhyPrincipal) authentication.getPrincipal());
    }

    public XhyPrincipal getPrincipalWithOutCheck(HttpServletRequest request) {
        String tokenKey = getTokenKey(request, false);
        //redis获取认证信息
        Authentication authentication = redisTokenStore.readAuthentication(tokenKey);
        if (authentication == null) {
            return anonymous();
        }
        return ((XhyPrincipal) authentication.getPrincipal());
    }

    private XhyPrincipal anonymous() {
        XhyPrincipal principal = new XhyPrincipal();
        principal.setUserId(0L);
        principal.setMemberId(0L);
        return principal;
    }

    /**
     * 更新令牌中存储的登录信息
     *
     * @param userId
     * @param memberId
     * @param companyId
     */
    public void updatePrincipal(Long userId, Long memberId, Long companyId) {
        HttpServletRequest request = RequestContextUtil.getRequest();
        AssertUtils.error(request == null, "未获取到请求信息！");
        String tokenKey = getTokenKey(request, true);
        log.info("======更新token关联的userId：{},token:{},uri:{}", userId, tokenKey, request.getRequestURI());
        //redis获取认证信息
        Authentication authentication = redisTokenStore.readAuthentication(tokenKey);
        if (authentication == null) {
            throw new AuthorityExpiredException();
        }
        AccessToken accessToken = redisTokenStore.readAccessToken(tokenKey);
        XhyPrincipal principal = (XhyPrincipal) accessToken.getAuthentication().getPrincipal();
        log.info("======更新token关联的userId：{},原userId:{},token:{},uri:{}", userId, principal.getUserId(), tokenKey, request.getRequestURI());
        principal.setUserId(userId);
        principal.setMemberId(memberId);
        principal.setCompanyId(companyId);
        redisTokenStore.storeAccessToken(accessToken, tokenExpireTime);
    }

    /**
     * 从请求头解析 Bearer token（统一入口，各处取签名密钥/token 复用）：
     * 无请求上下文、未携带 Authorization、格式异常均返回 null
     */
    public static String resolveBearerToken(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String authorization = request.getHeader("Authorization");
        if (StringUtils.isBlank(authorization)) {
            return null;
        }
        String[] arr = authorization.split(" ");
        return arr.length > 1 ? arr[1] : null;
    }

    /**
     * 取 token（mustExist=true 时无 token 视为"凭证缺失"）：
     * 抛 {@link AuthorityExpiredException} → errno 401「登录过期！」，由客户端静默重登 + 重放自愈。
     * <p>
     * 历史说明：早期设计曾计划在此抛 NeedWxLoginException（errno 448），但该分支最终收敛为 401
     * （未携带 token 与 token 失效用同一个码，客户端动作一致：重登 + 重放），448 目前没有任何抛出点，
     * 客户端也不应再对 448 做特殊处理。码表见 mina/utils/errno.js。
     */
    private String getTokenKey(HttpServletRequest request, boolean mustExist) {
        String token = resolveBearerToken(request);
        if (mustExist && StringUtils.isBlank(token)) {
            throw new AuthorityExpiredException();
        }
        return token;
    }

    public void freshTokenExpireTime(HttpServletRequest request) {
        if (!request.getRequestURI().startsWith(ADMIN)) {
            return;
        }
        String token = resolveBearerToken(request);
        if (StringUtils.isNotBlank(token)) {
            redisTokenStore.freshTokenExpireTime(token, tokenRenewTime);
        }
    }

    public void removeToken(HttpServletRequest request) {
        String tokenKey = getTokenKey(request, true);
        redisTokenStore.removeAccessToken(tokenKey);
    }
}
