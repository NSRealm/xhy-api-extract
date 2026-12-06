package com.shy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.shy.common.boot.JaxpFactoryPinner;
import com.shy.common.boot.StartupTimelineReporter;

import tk.mybatis.spring.annotation.MapperScan;

/**
 * @author jwb
 * @date 2022/1/10 4:18 下午
 */
@EnableAsync
@SpringBootApplication(scanBasePackages = {"com.shy"},
        exclude = {DataSourceAutoConfiguration.class,
                DataSourceTransactionManagerAutoConfiguration.class})
@MapperScan({"com.shy.db.dao", "com.shy.admin.dao",
        "com.shy.wx.dao"})
@EnableTransactionManagement
@EnableScheduling
@EnableAspectJAutoProxy
@ServletComponentScan
@EnableConfigurationProperties
@EnableDiscoveryClient
@EnableFeignClients({"com.shy.common.client"})
public class XhyApp {
    private static final Logger logger = LoggerFactory.getLogger(XhyApp.class);

    public static void main(String[] args) {
        JaxpFactoryPinner.pinIfUnset();
        // 启动耗时诊断采集器：默认关（返回 null）→ 不改变原生启动行为；开启方式见 StartupTimelineReporter 类注释
        BufferingApplicationStartup startup = StartupTimelineReporter.createIfEnabled();
        try{
            SpringApplicationBuilder builder = new SpringApplicationBuilder(XhyApp.class);
            if (startup != null) {
                builder.applicationStartup(startup);
            }
            builder.run(args);
            // 启动完成后打印最慢的启动步骤（仅在开关打开时有输出，关闭时为空操作）
            StartupTimelineReporter.report(startup);
        }catch (Exception e){
            logger.error(e.getMessage(), e);
        }
    }
}
