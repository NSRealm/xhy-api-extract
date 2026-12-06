package com.declare;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.shy.common.boot.JaxpFactoryPinner;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * @author jwb
 * @date 2022/1/10 4:18 下午
 */
@EnableAsync
@SpringBootApplication(scanBasePackages = {"com.declare", "com.shy.common"},
        exclude = {DataSourceAutoConfiguration.class,
                DataSourceTransactionManagerAutoConfiguration.class})
@EnableTransactionManagement
@EnableScheduling
@EnableAspectJAutoProxy
@ServletComponentScan
@MapperScan("com.declare.mapper")
@EnableDiscoveryClient
@EnableFeignClients(value = {"com.shy.common.client"})
public class XhyDeclareApp {

    public static void main(String[] args) {
        JaxpFactoryPinner.pinIfUnset();
        // 已消除全部 Bean 循环依赖（#4049）：不再开启 allowCircularReferences，保持 Spring Boot 默认值（禁止循环依赖）
        new SpringApplicationBuilder(XhyDeclareApp.class).run(args);
    }
}
