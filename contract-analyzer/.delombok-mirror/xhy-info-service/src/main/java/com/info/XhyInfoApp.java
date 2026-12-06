package com.info;

import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceAutoConfigure;

import com.shy.common.boot.JaxpFactoryPinner;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.SpringBootApplication;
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
@SpringBootApplication(scanBasePackages = {"com.info","com.shy.common"},
        exclude = {DataSourceAutoConfiguration.class,
                DataSourceTransactionManagerAutoConfiguration.class,
                DruidDataSourceAutoConfigure.class})
@EnableTransactionManagement
@EnableScheduling
@EnableAspectJAutoProxy
@MapperScan("com.info.mapper")
@EnableDiscoveryClient
@EnableFeignClients({"com.shy.common.client"})
public class XhyInfoApp {

    public static void main(String[] args) {
        JaxpFactoryPinner.pinIfUnset();
        new SpringApplicationBuilder(XhyInfoApp.class).run(args);
    }
}
