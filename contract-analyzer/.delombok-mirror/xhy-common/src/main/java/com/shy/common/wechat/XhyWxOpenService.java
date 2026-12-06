package com.shy.common.wechat;

import com.shy.common.prop.WechatOpenProperties;
import com.shy.common.util.WxMpUtils;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.impl.WxOpenInRedisConfigStorage;
import me.chanjar.weixin.open.api.impl.WxOpenServiceImpl;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;
import javax.annotation.PostConstruct;
import javax.annotation.Resource;

/**
 * @author jwb
 */
@Component
public class XhyWxOpenService extends WxOpenServiceImpl {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(XhyWxOpenService.class);
    private static volatile JedisPool pool;
    @Resource
    private WechatOpenProperties wechatOpenProperties;
    @Resource
    private JedisPoolConfig jedisPoolConfig;
    @Qualifier("jedisConnectionFactory")
    @Resource
    private JedisConnectionFactory jedisConnectionFactory;

    @Override
    public WxOpenComponentService getWxOpenComponentService() {
        return new XhyWechatOpenComponentService(this);
    }

    @PostConstruct
    public void init() {
        WxOpenInRedisConfigStorage inRedisConfigStorage = new WxOpenInRedisConfigStorage(getJedisPool());
        inRedisConfigStorage.setComponentAppId(wechatOpenProperties.getComponentAppId());
        inRedisConfigStorage.setComponentAppSecret(wechatOpenProperties.getComponentSecret());
        inRedisConfigStorage.setComponentToken(wechatOpenProperties.getComponentToken());
        inRedisConfigStorage.setComponentAesKey(wechatOpenProperties.getComponentAesKey());
        inRedisConfigStorage.setApacheHttpClientBuilder(WxMpUtils.getApacheHttpClientBuilder());
        setWxOpenConfigStorage(inRedisConfigStorage);
    }

    private JedisPool getJedisPool() {
        if (pool == null) {
            synchronized (XhyWxOpenService.class) {
                if (pool == null) {
                    log.info("======redis host: {}", jedisConnectionFactory.getHostName());
                    pool = new JedisPool(jedisPoolConfig, jedisConnectionFactory.getHostName(), jedisConnectionFactory.getPort(), jedisConnectionFactory.getTimeout(), jedisConnectionFactory.getPassword(), jedisConnectionFactory.getDatabase());
                }
            }
        }
        return pool;
    }
}
