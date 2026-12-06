package com.shy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.shy.common.boot.JaxpFactoryPinner;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import tk.mybatis.spring.annotation.MapperScan;

/**
 * 开放接口独立应用（第三方对接，与 xhy-api 分开部署）。
 */
@EnableAsync
@SpringBootApplication(scanBasePackages = {"com.shy"},
        exclude = {DataSourceAutoConfiguration.class,
                DataSourceTransactionManagerAutoConfiguration.class})
@MapperScan({"com.shy.db.dao", "com.shy.open.dao"})
@EnableTransactionManagement
@EnableScheduling
@EnableAspectJAutoProxy
@ServletComponentScan
@EnableConfigurationProperties
@EnableDiscoveryClient
@EnableFeignClients({"com.shy.common.client"})
public class XhyOpenApiApp {
    private static final Logger logger = LoggerFactory.getLogger(XhyOpenApiApp.class);

    public static void main(String[] args) {
        JaxpFactoryPinner.pinIfUnset();
        try {
            // 已消除全部 Bean 循环依赖（#4049）：不再开启 allowCircularReferences，保持 Spring Boot 默认值（禁止循环依赖）
            new SpringApplicationBuilder(XhyOpenApiApp.class).run(args);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }
}
