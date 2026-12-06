package com.shy.common.config;

import org.apache.http.client.config.RequestConfig;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Feign 统一使用 Apache HttpClient 连接池。
 *
 * <p>Feign 默认的 {@code Client.Default} 基于 HttpURLConnection，没有连接池，每次调用都可能新建 TCP；
 * 服务内部存在大量 Feign 自调用，高并发时会形成短连接风暴（大量 TIME_WAIT / RST）。</p>
 *
 * <p>{@code connectionRequestTimeout} 必须显式设置：Apache HttpClient 的默认值是 -1，
 * 连接池被占满时会无限等待，等于把"无限等"从 socket 挪到了连接池。</p>
 */
@Configuration
@ConditionalOnClass(CloseableHttpClient.class)
@ConditionalOnProperty(value = "feign.httpclient.enabled", havingValue = "true", matchIfMissing = true)
public class FeignHttpClientConfig {

    /** 连接池最大连接数 */
    @Value("${feign.pool.maxTotal:200}")
    private int maxTotal;

    /** 连接池中单个目标主机的最大连接数 */
    @Value("${feign.pool.maxPerRoute:50}")
    private int maxPerRoute;

    /** 借出连接前校验失效连接的间隔，避免使用被网络中断的旧连接 */
    @Value("${feign.pool.validateAfterInactivity:2000}")
    private int validateAfterInactivity;

    /** 建立 TCP 连接的等待时间 */
    @Value("${feign.pool.connectTimeout:2000}")
    private int connectTimeout;

    /** 从连接池获取连接的等待时间，池满时快速失败 */
    @Value("${feign.pool.connectionRequestTimeout:2000}")
    private int connectionRequestTimeout;

    /** 读取响应的等待时间；具体接口的 readTimeout 仍由 feign.client.config.* 覆盖 */
    @Value("${feign.pool.socketTimeout:10000}")
    private int socketTimeout;

    /** 空闲连接回收周期（秒） */
    @Value("${feign.pool.idleEvictSeconds:30}")
    private int idleEvictSeconds;

    @Bean(destroyMethod = "close")
    public CloseableHttpClient feignHttpClient() {
        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
        connectionManager.setMaxTotal(maxTotal);
        connectionManager.setDefaultMaxPerRoute(maxPerRoute);
        // 连接在池中闲置超过该时长后，借出前会先校验，避免把死连接交给业务
        connectionManager.setValidateAfterInactivity(validateAfterInactivity);

        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(connectTimeout)
                .setConnectionRequestTimeout(connectionRequestTimeout)
                .setSocketTimeout(socketTimeout)
                .build();

        return HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(requestConfig)
                .evictExpiredConnections()
                .evictIdleConnections(idleEvictSeconds, TimeUnit.SECONDS)
                .build();
    }
}
