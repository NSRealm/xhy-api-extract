package com.shy.common.auth.filter;

import com.shy.common.auth.entity.AccessToken;
import com.shy.common.auth.entity.PrincipalAuthenticationToken;
import com.shy.common.auth.entity.RedisTokenStore;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * @author lxl
 * @date 2022/4/22
 * @Description  自定义鉴权管理器
 */
public class TokenAuthenticationManager implements AuthenticationManager {

    private final RedisTokenStore tokenStore;

    public TokenAuthenticationManager(RedisTokenStore tokenStore) {
        this.tokenStore = tokenStore;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        Authentication exist = SecurityContextHolder.getContext().getAuthentication();
        if (exist instanceof PrincipalAuthenticationToken) {
            AccessToken accessToken = tokenStore.readAccessToken(((PrincipalAuthenticationToken) exist).getTokenValue());
            if (accessToken != null) {
                return exist;
            }
            SecurityContextHolder.clearContext();
        }
        if (authentication instanceof BearAuthentication) {
            BearAuthentication bearAuthentication = (BearAuthentication) authentication;
            String accessTokenValue = bearAuthentication.getToken();
            if (accessTokenValue == null) {
                throw new BadCredentialsException("accessToken not present!");
            }
            AccessToken accessToken = tokenStore.readAccessToken(accessTokenValue);
            if (accessToken == null) {
                throw new BadCredentialsException("登录过期");
            }

            Authentication result = accessToken.getAuthentication();
            if (result == null) {
                throw new BadCredentialsException("令牌错误！");
            }
            // 租户归属只认 Redis 会话里的 shId；历史上按 Z-TOKEN 头比对租户的校验已移除，
            // 该头的密钥硬编码在客户端可解，不构成安全边界
            return result;
        }
        return authentication;
    }
}
