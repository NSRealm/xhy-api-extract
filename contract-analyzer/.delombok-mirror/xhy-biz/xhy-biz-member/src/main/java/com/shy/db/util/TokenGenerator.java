package com.shy.db.util;

import cn.hutool.core.util.RandomUtil;
import com.shy.common.auth.entity.*;
import com.shy.db.service.impl.XhyPrincipalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author jwb
 * @date 2022/1/11 10:38 上午
 */
@Component
public class TokenGenerator {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(TokenGenerator.class);
    @Autowired
    private RedisTokenStore redisTokenStore;
    @Autowired
    private XhyPrincipalService principalService;
    @Value("${shy.token.expireTime}")
    private Long tokenExpireTime;

    /**
     * 登录后换取token
     */
    public AccessToken getToken(Long id, PrincipalType type) {
        XhyPrincipal principal = principalService.getPrincipal(id, type);
        return genAccessToken(principal);
    }

    /**
     * 公司名称登录默认为负责人登录
     */
    public AccessToken getToken(Long id, PrincipalType type, Long userId) {
        XhyPrincipal principal = principalService.getPrincipal(id, type);
        if (userId != null) {
            principal.setUserId(userId);
        }
        return genAccessToken(principal);
    }

    public AccessToken getToken(XhyPrincipal principal) {
        return genAccessToken(principal);
    }

    private AccessToken genAccessToken(XhyPrincipal principal) {
        String tokenValue = RandomUtil.randomString(RandomUtil.BASE_CHAR_NUMBER + RandomUtil.BASE_CHAR.toUpperCase(), 27);
        AccessToken accessToken = new AccessToken();
        accessToken.setTokenValue(tokenValue);
        PrincipalAuthenticationToken authentication = new PrincipalAuthenticationToken(principal, tokenValue);
        accessToken.setAuthentication(authentication);
        redisTokenStore.storeAccessToken(accessToken, tokenExpireTime);
        return accessToken;
    }

    public RedisTokenStore getRedisTokenStore() {
        return this.redisTokenStore;
    }

    public XhyPrincipalService getPrincipalService() {
        return this.principalService;
    }

    public Long getTokenExpireTime() {
        return this.tokenExpireTime;
    }
}
