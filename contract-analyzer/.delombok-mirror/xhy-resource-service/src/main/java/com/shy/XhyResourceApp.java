package com.shy;

import com.shy.common.boot.JaxpFactoryPinner;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author jwb
 * @date 2022/1/10 4:18 下午
 */
@EnableAsync
@SpringBootApplication(scanBasePackages = {"com.shy"})
@EnableScheduling
@EnableAspectJAutoProxy
@EnableConfigurationProperties
@EnableDiscoveryClient
@EnableFeignClients
public class XhyResourceApp {

    public static void main(String[] args) {
        JaxpFactoryPinner.pinIfUnset();
        new SpringApplicationBuilder(XhyResourceApp.class).run(args);
    }
}
