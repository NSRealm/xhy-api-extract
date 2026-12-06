package com.shy.listener;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Properties;

/**
 * @author lxl
 * @Description redis过期监听配置
 * @createTime 2025年12月17日 11:21:00
 */
@Configuration
public class RedisListenerConfig {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(RedisListenerConfig.class);
    @Resource
    private RedisConnectionFactory connectionFactory;

    /**
     * 配置 Redis 消息监听容器
     * 用于监听 Redis 键过期事件
     *
     * @param connectionFactory Redis 连接工厂
     * @param expirationListener 键过期监听器
     * @return RedisMessageListenerContainer
     */
    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(RedisConnectionFactory connectionFactory, RedisKeyExpirationListener expirationListener) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        // 监听所有数据库的键过期事件
        // __keyevent@*__:expired 表示监听所有数据库的过期事件
        // __keyevent@0__:expired 表示只监听数据库 0 的过期事件
        container.addMessageListener(expirationListener, new PatternTopic("__keyevent@*__:expired"));
        return container;
    }

    /**
     * 应用启动时自动配置 Redis 键空间通知
     * 确保 notify-keyspace-events 配置为 Ex（过期事件）
     */
    @PostConstruct
    public void initRedisKeyspaceNotifications() {
        try (RedisConnection connection = connectionFactory.getConnection()) {
            // 获取当前配置
            Properties config = connection.getConfig("notify-keyspace-events");
            String currentConfig = config != null ? config.getProperty("notify-keyspace-events") : "";
            log.info("当前 Redis notify-keyspace-events 配置: {}", currentConfig);
            // 如果配置为空或者是默认值，则设置为 Ex
            // Ex 表示：E = 键空间事件，x = 过期事件
            if (currentConfig == null || currentConfig.isEmpty() || currentConfig.trim().isEmpty()) {
                connection.setConfig("notify-keyspace-events", "Ex");
                log.info("已自动配置 Redis notify-keyspace-events = Ex");
            } else {
                // 检查是否包含 E 和 x
                String configValue = currentConfig.trim();
                if (!configValue.contains("E") || !configValue.contains("x")) {
                    // 如果已有配置但不包含 E 或 x，则追加
                    StringBuilder newConfig = new StringBuilder(configValue);
                    if (!newConfig.toString().contains("E")) {
                        newConfig.append("E");
                    }
                    if (!newConfig.toString().contains("x")) {
                        newConfig.append("x");
                    }
                    connection.setConfig("notify-keyspace-events", newConfig.toString());
                    log.info("已更新 Redis notify-keyspace-events 配置: {} -> {}", configValue, newConfig);
                } else {
                    log.info("Redis notify-keyspace-events 配置已正确，无需修改: {}", configValue);
                }
            }
        } catch (Exception e) {
            log.error("配置 Redis 键空间通知失败，请手动执行: CONFIG SET notify-keyspace-events Ex", e);
            log.warn("如果 Redis 键过期监听器未生效，请检查 Redis 配置或手动执行以下命令：");
            log.warn("redis-cli CONFIG SET notify-keyspace-events Ex");
        }
    }
}
