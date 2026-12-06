package com.shy.common.auth.entity;

import com.shy.common.exception.AuthorityExpiredException;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.RedisUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * @author lxl
 * @Description 存储token信息
 * @createTime 2022年12月27日 17:37:00
 */
@Component
public class RedisTokenStore {

    private static final String ACCESS = "access:";

    private static final String MINA_TOKEN = "mina_token:";

    @Autowired
    private RedisUtil redisUtil;

    public AccessToken readAccessToken(String accessTokenValue) {
        if (StringUtils.isBlank(accessTokenValue)) {
            return null;
        }
        Object obj = redisUtil.get(ACCESS + accessTokenValue);
        if (obj == null) {
            return null;
        }
        return JsonUtils.jsonToPojo(obj.toString(), AccessToken.class);
    }

    public Authentication readAuthentication(String token) {
        AccessToken accessToken = readAccessToken(token);
        if (accessToken == null) {
            return null;
        }
        return accessToken.getAuthentication();
    }

    public void removeAccessToken(String accessToken) {
        redisUtil.del(ACCESS + accessToken);
    }

    /**
     * 作废某个用户当前的小程序登录凭证。
     * <p>只有 LOGIN 主体（principalType=3）在登录时写入了 userId→token 索引，其它主体类型没有索引、无法精确定位。
     * 先取索引里的 token 再删 access 与索引键；索引不存在说明该用户没有在线凭证，直接返回。</p>
     */
    public void revokeByUserId(Long userId) {
        // userId<=0 是游客：索引键 mina_token:0 被所有游客共享，删掉会波及他人
        if (userId == null || userId <= 0) {
            return;
        }
        String tokenKey = MINA_TOKEN + userId;
        Object tokenValue = redisUtil.get(tokenKey);
        if (tokenValue == null) {
            return;
        }
        redisUtil.del(ACCESS + tokenValue, tokenKey);
    }


    public String getTokenValue(Long userId) {
        Object tokenValue = redisUtil.get(MINA_TOKEN + userId);
        if (tokenValue == null) {
            throw new AuthorityExpiredException();
        }
        return tokenValue.toString();
    }

    public void freshTokenExpireTime(String tokenValue, long tokenRenewTime) {
        String key = ACCESS + tokenValue;
        long expire = redisUtil.getExpire(key);
        if (expire < tokenRenewTime / 2) {
            redisUtil.expire(key, tokenRenewTime);
        }
    }

    public void storeAccessToken(AccessToken accessToken, long expireTime) {
        redisUtil.set(ACCESS + accessToken.getTokenValue(), JsonUtils.objectToJson(accessToken), expireTime);
        XhyPrincipal principal = (XhyPrincipal) accessToken.getAuthentication().getPrincipal();
        if (principal.getPrincipalType() == 3) {
            redisUtil.set(MINA_TOKEN + principal.getUserId(), accessToken.getTokenValue(), expireTime);
        }
    }
}
