package com.shy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfigurationExcludeFilter;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.shy.common.boot.JaxpFactoryPinner;
import com.shy.superAdmin.SuperAdminBizJarExcludeFilter;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.context.TypeExcludeFilter;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.FilterType;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import tk.mybatis.spring.annotation.MapperScan;

/**
 * 超管后台独立应用
 *
 * @author jwb
 * @date 2022/1/10 4:18 下午
 */
@EnableAsync
// 5.10.0 数据迁移回填在培训模块，SuperAdminBizJarExcludeFilter 只放行回填服务，用户删除学员监听一并放行。
// excludeFilters 在 @ComponentScan 上。这里再声明一次会盖住 @SpringBootApplication 自带的扫描，所以原来的两个排除过滤器要一起保留。
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class,
        DataSourceTransactionManagerAutoConfiguration.class})
@ComponentScan(basePackages = {"com.shy"},
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.CUSTOM, classes = TypeExcludeFilter.class),
                @ComponentScan.Filter(type = FilterType.CUSTOM, classes = AutoConfigurationExcludeFilter.class),
                @ComponentScan.Filter(type = FilterType.CUSTOM, classes = SuperAdminBizJarExcludeFilter.class)
        })
@MapperScan({"com.shy.db.dao", "com.shy.admin.dao",
        "com.shy.wx.dao", "com.shy.open.dao"})
@EnableTransactionManagement
@EnableScheduling
@EnableAspectJAutoProxy
@ServletComponentScan
@EnableConfigurationProperties
@EnableDiscoveryClient
@EnableFeignClients({"com.shy.common.client"})
public class XhySuperAdminApp {
    private static final Logger logger = LoggerFactory.getLogger(XhySuperAdminApp.class);

    public static void main(String[] args) {
        JaxpFactoryPinner.pinIfUnset();
        try {
            // 已消除全部 Bean 循环依赖（#4049）：不再开启 allowCircularReferences，保持 Spring Boot 默认值（禁止循环依赖）
            new SpringApplicationBuilder(XhySuperAdminApp.class).run(args);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }
}
