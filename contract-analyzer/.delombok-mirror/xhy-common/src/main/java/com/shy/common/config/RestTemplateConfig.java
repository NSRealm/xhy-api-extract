package com.shy.common.config;

import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * @author jwb
 * @date 2022/1/13 5:49 下午
 */
@Configuration
public class RestTemplateConfig {
    /**
     * 连接池最大连接数
     */
    @Value("${rest.pool.maxTotal:3000}")
    private Integer restPoolMaxTotal;
    /**
     * 连接池，每个不同的远端主机，平均分配到的最大连接数
     */
    @Value("${rest.pool.defaultMaxPerRoute:2000}")
    private Integer restPoolDefaultMaxPerRoute;
    /**
     * 连接池，回收失效连接，检测周期
     */
    @Value("${rest.pool.ValidateAfterInactivity:2000}")
    private Integer restPoolValidateAfterInactivity;

    private final static String ID_P_HTTP = "http";

    private final static String ID_P_HTTPS = "https";

    private final static Integer SOCKET_TIMEOUT = 30_000;

    private final static Integer CONNECT_TIMEOUT = 30_000;

    private final static Integer REQUEST_TIMEOUT = 30_000;

    @Bean(name = "restTemplate")
    public RestTemplate restTemplate() {
        Registry<ConnectionSocketFactory> registry = RegistryBuilder.<ConnectionSocketFactory>create()
                .register(ID_P_HTTP, PlainConnectionSocketFactory.getSocketFactory())
                .register(ID_P_HTTPS, SSLConnectionSocketFactory.getSocketFactory()).build();
        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager(registry);
        //连接池最大连接数
        connectionManager.setMaxTotal(restPoolMaxTotal);
        //连接池，每个不同的远端主机，平均分配到的最大连接数
        connectionManager.setDefaultMaxPerRoute(restPoolDefaultMaxPerRoute);
        //连接池，回收失效连接，检测周期
        connectionManager.setValidateAfterInactivity(restPoolValidateAfterInactivity);

        //为所有请求增加reffer,避免对象存储资源不能访问
        List<ClientHttpRequestInterceptor> interceptorList = new ArrayList<>();

        RequestConfig requestConfig = RequestConfig.custom()
                //指客户端从服务器读取数据的timeout超出预期设定时间
                .setSocketTimeout(SOCKET_TIMEOUT)
                //指客户端和服务器建立连接的timeout
                .setConnectTimeout(CONNECT_TIMEOUT)
                //指从连接池获取连接的timeout超出预设时间
                .setConnectionRequestTimeout(REQUEST_TIMEOUT).build();

        HttpClient httpClient = HttpClientBuilder.create().setDefaultRequestConfig(requestConfig)
                .setConnectionManager(connectionManager).build();
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory(httpClient));
        restTemplate.setInterceptors(interceptorList);
        return restTemplate;
    }

}
